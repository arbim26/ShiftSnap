package com.example.shiftsnap.model

import android.content.Context
import android.content.SharedPreferences
import android.net.Uri
import com.example.shiftsnap.api.AbsensiDto
import com.example.shiftsnap.api.ApiClient
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// ═══════════════════════════════════════════════════════════════════════════════
// AttendanceRepository.kt
//
// PERUBAHAN (sinkronisasi GSM ↔ ShiftSnap):
//   • submitAbsensi()  → POST /api/absensi (multipart) ke backend GSM.
//   • fetchAbsensi()   → GET  /api/absensi dari backend GSM.
//   • Cache lokal (SharedPreferences) tetap dipertahankan sebagai fallback
//     dan untuk cek status hari ini tanpa perlu network call.
//   • todayMasuk() / todayPulang() / statusText() tetap berbasis cache lokal
//     agar AttendanceActivity bisa berjalan offline setelah pertama kali sync.
// ═══════════════════════════════════════════════════════════════════════════════

sealed class AttendanceResult {
    data class Success(val record: AbsensiDto) : AttendanceResult()
    data class Error(val message: String)       : AttendanceResult()
}

sealed class FetchResult {
    data class Success(val records: List<AbsensiDto>) : FetchResult()
    data class Error(val message: String)              : FetchResult()
}

class AttendanceRepository(context: Context? = null) {

    private val prefs: SharedPreferences? = context?.applicationContext?.getSharedPreferences(
        PREF_NAME, Context.MODE_PRIVATE
    )
    private val gson = Gson()

    init {
        if (recordsInMemory.isEmpty() && prefs != null) loadFromPrefs()
    }

    // ── Operasi lokal (tetap sama seperti sebelumnya) ─────────────────────────

    fun add(record: AttendanceRecord) {
        recordsInMemory.add(0, record)
        saveToPrefs()
    }

    fun getAll(): List<AttendanceRecord> = recordsInMemory.toList()

    fun todayMasuk(operatorId: String): AttendanceRecord? =
        recordsInMemory.firstOrNull {
            it.operatorId == operatorId
                    && it.jenis == AttendanceRecord.MASUK
                    && isToday(it.timestamp)
        }

    fun todayPulang(operatorId: String): AttendanceRecord? =
        recordsInMemory.firstOrNull {
            it.operatorId == operatorId
                    && it.jenis == AttendanceRecord.PULANG
                    && isToday(it.timestamp)
        }

    fun statusText(operatorId: String): String {
        val masuk  = todayMasuk(operatorId)
        val pulang = todayPulang(operatorId)
        return when {
            pulang != null -> "Sudah Absen Pulang"
            masuk  != null -> "Sudah Absen Masuk"
            else           -> "Belum Absen"
        }
    }

    // ── Operasi API (baru) ────────────────────────────────────────────────────

    /**
     * Kirim absensi ke backend GSM.
     * Harus dipanggil dari coroutine (lifecycleScope / viewModelScope).
     *
     * @param tipe       "masuk" atau "pulang" (lowercase sesuai enum backend)
     * @param latitude   Koordinat GPS
     * @param longitude  Koordinat GPS
     * @param keterangan Catatan opsional (maks 500 karakter)
     * @param fotoFile   File foto dari kamera (opsional, maks 5 MB)
     */
    suspend fun submitAbsensi(
        tipe:        String,
        latitude:    Double,
        longitude:   Double,
        keterangan:  String? = null,
        fotoFile:    File?   = null
    ): AttendanceResult = withContext(Dispatchers.IO) {
        try {
            val tipePart      = tipe.toRequestBody("text/plain".toMediaType())
            val latPart       = latitude.toString().toRequestBody("text/plain".toMediaType())
            val lngPart       = longitude.toString().toRequestBody("text/plain".toMediaType())
            val keteranganPart = keterangan
                ?.takeIf { it.isNotBlank() }
                ?.toRequestBody("text/plain".toMediaType())

            val fotoPart: MultipartBody.Part? = fotoFile?.let { f ->
                val body = f.asRequestBody("image/jpeg".toMediaType())
                MultipartBody.Part.createFormData("foto", f.name, body)
            }

            val response = ApiClient.apiService.postAbsensi(
                tipe       = tipePart,
                latitude   = latPart,
                longitude  = lngPart,
                keterangan = keteranganPart,
                foto       = fotoPart
            )

            if (response.isSuccessful) {
                val body = response.body()
                if (body?.status == "success" && body.data != null) {
                    AttendanceResult.Success(body.data)
                } else {
                    AttendanceResult.Error(body?.message ?: "Respons tidak valid")
                }
            } else {
                AttendanceResult.Error("Server error (${response.code()})")
            }
        } catch (e: Exception) {
            AttendanceResult.Error(e.localizedMessage ?: "Koneksi gagal")
        }
    }

    /**
     * Ambil riwayat absensi dari backend GSM.
     * Harus dipanggil dari coroutine.
     *
     * @param tipe    Filter opsional: "masuk" atau "pulang"
     * @param perPage Jumlah item per halaman
     */
    suspend fun fetchAbsensi(
        tipe:    String? = null,
        perPage: Int     = 15
    ): FetchResult = withContext(Dispatchers.IO) {
        try {
            val response = ApiClient.apiService.getAbsensi(tipe, perPage)
            if (response.isSuccessful) {
                val items = response.body()?.data?.items ?: emptyList()
                FetchResult.Success(items)
            } else {
                FetchResult.Error("Server error (${response.code()})")
            }
        } catch (e: Exception) {
            FetchResult.Error(e.localizedMessage ?: "Koneksi gagal")
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    /**
     * Konversi URI foto (content:// atau file://) ke File temporary
     * yang bisa diupload via OkHttp.
     * Panggil ini dari Activity sebelum memanggil submitAbsensi().
     */
    fun uriToFile(context: Context, uri: Uri, prefix: String = "foto"): File? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri) ?: return null
            val tempFile    = File.createTempFile(prefix, ".jpg", context.cacheDir)
            tempFile.outputStream().use { out -> inputStream.copyTo(out) }
            tempFile
        } catch (e: Exception) {
            null
        }
    }

    private fun isToday(timestamp: Long): Boolean {
        val fmt = SimpleDateFormat("yyyyMMdd", Locale.getDefault())
        return fmt.format(Date(timestamp)) == fmt.format(Date())
    }

    private fun saveToPrefs() {
        prefs?.edit()?.putString(KEY_RECORDS, gson.toJson(recordsInMemory))?.apply()
    }

    private fun loadFromPrefs() {
        val json = prefs?.getString(KEY_RECORDS, null) ?: return
        try {
            val type   = object : TypeToken<MutableList<AttendanceRecord>>() {}.type
            val loaded = gson.fromJson<MutableList<AttendanceRecord>>(json, type)
            if (loaded != null) { recordsInMemory.clear(); recordsInMemory.addAll(loaded) }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    companion object {
        private const val PREF_NAME   = "ShiftSnapAttendance"
        private const val KEY_RECORDS = "attendance_records"
        private val recordsInMemory   = mutableListOf<AttendanceRecord>()
    }
}
