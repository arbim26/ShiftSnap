package com.example.shiftsnap.model

import android.content.Context
import android.content.SharedPreferences
import android.graphics.Bitmap
import android.graphics.BitmapFactory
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

    suspend fun submitAbsensi(
        tipe:        String,
        latitude:    Double,
        longitude:   Double,
        keterangan:  String? = null,
        fotoFile:    File?   = null
    ): AttendanceResult = withContext(Dispatchers.IO) {
        try {
            val tipePart       = tipe.toRequestBody("text/plain".toMediaType())
            val latPart        = latitude.toString().toRequestBody("text/plain".toMediaType())
            val lngPart        = longitude.toString().toRequestBody("text/plain".toMediaType())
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
                val errorMsg = try {
                    val errJson = response.errorBody()?.string()
                    val map = errJson?.let { gson.fromJson(it, Map::class.java) }
                    (map?.get("message") as? String) ?: "Server error (${response.code()})"
                } catch (e: Exception) {
                    "Server error (${response.code()})"
                }
                AttendanceResult.Error(errorMsg)
            }
        } catch (e: Exception) {
            AttendanceResult.Error(e.localizedMessage ?: "Koneksi gagal")
        }
    }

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

    /**
     * Konversi URI foto (content:// atau file://) ke File temporary
     * dengan kompresi ukuran dan kualitas gambar agar di bawah limit backend (5MB).
     */
    fun uriToFile(context: Context, uri: Uri, prefix: String = "foto"): File? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri) ?: return null
            val bitmap = BitmapFactory.decodeStream(inputStream)
            inputStream.close()
            if (bitmap == null) return null

            val tempFile = File.createTempFile(prefix, ".jpg", context.cacheDir)

            // Scale down jika ukuran gambar > 1280px agar hemat memory & file size
            val maxDim = 1280
            val scaledBitmap = if (bitmap.width > maxDim || bitmap.height > maxDim) {
                val ratio = Math.min(maxDim.toFloat() / bitmap.width, maxDim.toFloat() / bitmap.height)
                val newW = (bitmap.width * ratio).toInt()
                val newH = (bitmap.height * ratio).toInt()
                Bitmap.createScaledBitmap(bitmap, newW, newH, true)
            } else {
                bitmap
            }

            tempFile.outputStream().use { out ->
                scaledBitmap.compress(Bitmap.CompressFormat.JPEG, 80, out)
            }

            if (scaledBitmap != bitmap) {
                scaledBitmap.recycle()
            }
            bitmap.recycle()

            tempFile
        } catch (e: Exception) {
            e.printStackTrace()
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
