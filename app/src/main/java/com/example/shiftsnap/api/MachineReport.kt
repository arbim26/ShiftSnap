package com.example.shiftsnap.api

import com.example.shiftsnap.model.AttendanceRecord
import com.example.shiftsnap.model.ReportHistory
import com.google.gson.annotations.SerializedName
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.UUID

/**
 * Request body – dikirim ke endpoint POST /reports.
 */
data class MachineReportRequest(

    @SerializedName("operator_id")
    val operatorId: String,

    @SerializedName("Id_Pegawai")
    val idPegawai: String? = null,

    @SerializedName("machine_name")
    val machineName: String,

    @SerializedName("nama_mesin")
    val namaMesin: String? = null,

    @SerializedName("shift")
    val shift: String,

    @SerializedName("machine_status")
    val machineStatus: String,

    @SerializedName("status_mesin")
    val statusMesin: String? = null,

    @SerializedName("cek_pelumas")
    val cekPelumas: Boolean = false,

    @SerializedName("cek_suhu")
    val cekSuhu: Boolean = false,

    @SerializedName("cek_listrik")
    val cekListrik: Boolean = false,

    @SerializedName("cek_bersih")
    val cekBersih: Boolean = false,

    @SerializedName("notes")
    val notes: String,

    @SerializedName("catatan")
    val catatan: String? = null,

    @SerializedName("has_photo")
    val hasPhoto: Boolean,

    @SerializedName("foto_uri")
    val fotoUri: String? = null,

    /** Epoch millis – waktu laporan dibuat di device. */
    @SerializedName("reported_at")
    val reportedAt: Long
)

/**
 * Response body – diterima dari backend setelah laporan berhasil disimpan.
 */
data class MachineReportResponse(

    @SerializedName("success")
    val success: Boolean? = null,

    @SerializedName("status")
    val status: String? = null,

    @SerializedName("message")
    val message: String? = null,

    /** ID unik laporan yang ditetapkan oleh server. */
    @SerializedName("report_id")
    val reportId: String? = null,

    @SerializedName("id")
    val id: String? = null,

    /** Timestamp server (ISO 8601). */
    @SerializedName("server_timestamp")
    val serverTimestamp: String? = null
) {
    val isSuccess: Boolean
        get() = success == true || status.equals("success", ignoreCase = true) || status == "200" || status == "OK"

    val displayReportId: String
        get() = reportId ?: id ?: ""
}

/**
 * Model item laporan yang diterima dari API GET /reports.
 */
data class ApiReportItem(
    @SerializedName("id")
    val id: String? = null,

    @SerializedName("report_id")
    val reportId: String? = null,

    @SerializedName("operator_id")
    val operatorId: String? = null,

    @SerializedName("Id_Pegawai")
    val idPegawai: String? = null,

    @SerializedName("machine_name")
    val machineName: String? = null,

    @SerializedName("nama_mesin")
    val namaMesin: String? = null,

    @SerializedName("shift")
    val shift: String? = null,

    @SerializedName("machine_status")
    val machineStatus: String? = null,

    @SerializedName("status_mesin")
    val statusMesin: String? = null,

    @SerializedName("cek_pelumas")
    val cekPelumas: Boolean? = null,

    @SerializedName("cek_suhu")
    val cekSuhu: Boolean? = null,

    @SerializedName("cek_listrik")
    val cekListrik: Boolean? = null,

    @SerializedName("cek_bersih")
    val cekBersih: Boolean? = null,

    @SerializedName("notes")
    val notes: String? = null,

    @SerializedName("catatan")
    val catatan: String? = null,

    @SerializedName("has_photo")
    val hasPhoto: Boolean? = null,

    @SerializedName("foto_uri")
    val fotoUri: String? = null,

    @SerializedName("foto_url")
    val fotoUrl: String? = null,

    @SerializedName("reported_at")
    val reportedAt: Long? = null,

    @SerializedName("timestamp")
    val timestamp: Long? = null,

    @SerializedName("created_at")
    val createdAt: String? = null
) {
    fun toReportHistory(): ReportHistory {
        val finalId = reportId ?: id ?: UUID.randomUUID().toString()
        val finalOperator = operatorId ?: idPegawai ?: ""
        val finalMesin = machineName ?: namaMesin ?: "Mesin"
        val finalShift = shift ?: ""
        val finalStatus = machineStatus ?: statusMesin ?: "Normal"
        val finalNotes = notes ?: catatan ?: ""
        val finalPhotoAttached = hasPhoto == true || !fotoUri.isNullOrBlank() || !fotoUrl.isNullOrBlank()
        val finalPhotoUri = fotoUri ?: fotoUrl ?: ""
        val finalTime = reportedAt ?: timestamp ?: parseIsoDate(createdAt) ?: System.currentTimeMillis()

        return ReportHistory(
            id = finalId,
            namaMesin = finalMesin,
            shift = finalShift,
            statusMesin = finalStatus,
            cekPelumas = cekPelumas == true,
            cekSuhu = cekSuhu == true,
            cekListrik = cekListrik == true,
            cekBersih = cekBersih == true,
            catatan = finalNotes,
            fotoTerlampir = finalPhotoAttached,
            fotoUri = finalPhotoUri,
            operatorId = finalOperator,
            timestamp = finalTime
        )
    }
}

/**
 * Wrapper umum untuk respons API yang berisi list laporan (GET /reports).
 */
data class ReportListResponse(
    @SerializedName("success") val success: Boolean? = null,
    @SerializedName("status")  val status:  String?  = null,
    @SerializedName("data")    val data:    List<ApiReportItem>? = null,
    @SerializedName("reports") val reports: List<ApiReportItem>? = null
)

/**
 * Request body – dikirim ke endpoint POST /attendance.
 */
data class AttendanceRequest(
    @SerializedName("operator_id") val operatorId: String,
    val tipe: String,
    val latitude: Double,
    val longitude: Double,
    val shift: String?,
    val keterangan: String? = null
)

/**
 * Response body – diterima dari backend setelah absensi berhasil disimpan.
 */
data class AttendanceResponse(
    @SerializedName("success")       val success: Boolean? = null,
    @SerializedName("status")        val status:  String?  = null,
    @SerializedName("message")       val message: String?  = null,
    @SerializedName("attendance_id") val attendanceId: String? = null,
    @SerializedName("id")            val id: String? = null
)

/**
 * Model item absensi yang diterima dari API GET /attendance.
 */
data class ApiAttendanceItem(
    @SerializedName("id")
    val id: String? = null,

    @SerializedName("attendance_id")
    val attendanceId: String? = null,

    @SerializedName("operator_id")
    val operatorId: String? = null,

    @SerializedName("Id_Pegawai")
    val idPegawai: String? = null,

    @SerializedName("tipe")
    val tipe: String? = null,

    @SerializedName("jenis")
    val jenis: String? = null,

    @SerializedName("timestamp")
    val timestamp: Long? = null,

    @SerializedName("created_at")
    val createdAt: String? = null,

    @SerializedName("latitude")
    val latitude: Double? = null,

    @SerializedName("lat")
    val lat: Double? = null,

    @SerializedName("longitude")
    val longitude: Double? = null,

    @SerializedName("lng")
    val lng: Double? = null,

    @SerializedName("long")
    val long: Double? = null,

    @SerializedName("foto_lokasi")
    val fotoLokasi: String? = null,

    @SerializedName("fotoLokasiUri")
    val fotoLokasiUri: String? = null,

    @SerializedName("foto_wajah")
    val fotoWajah: String? = null,

    @SerializedName("fotoWajahUri")
    val fotoWajahUri: String? = null,

    @SerializedName("laporan_kerja")
    val laporanKerja: String? = null,

    @SerializedName("catatan")
    val catatan: String? = null,

    @SerializedName("keterangan")
    val keterangan: String? = null,

    @SerializedName("foto_kerja")
    val fotoKerja: String? = null,

    @SerializedName("fotoKerjaUri")
    val fotoKerjaUri: String? = null,

    @SerializedName("shift")
    val shift: String? = null
) {
    fun toAttendanceRecord(): AttendanceRecord {
        val finalId = attendanceId ?: id ?: UUID.randomUUID().toString()
        val finalOperator = operatorId ?: idPegawai ?: ""
        val finalTipe = tipe ?: jenis ?: AttendanceRecord.MASUK
        val finalTime = timestamp ?: parseIsoDate(createdAt) ?: System.currentTimeMillis()
        val finalLat = latitude ?: lat ?: 0.0
        val finalLng = longitude ?: lng ?: long ?: 0.0
        val finalFotoLokasi = fotoLokasiUri ?: fotoLokasi ?: ""
        val finalFotoWajah = fotoWajahUri ?: fotoWajah ?: ""
        val finalLaporan = laporanKerja ?: catatan ?: keterangan
        val finalFotoKerja = fotoKerjaUri ?: fotoKerja

        return AttendanceRecord(
            id = finalId,
            operatorId = finalOperator,
            tipe = finalTipe,
            timestamp = finalTime,
            latitude = finalLat,
            longitude = finalLng,
            fotoLokasiUri = finalFotoLokasi,
            fotoWajahUri = finalFotoWajah,
            laporanKerja = finalLaporan,
            fotoKerjaUri = finalFotoKerja,
            shift = shift
        )
    }
}

/**
 * Wrapper umum untuk respons API yang berisi list absensi (GET /attendance).
 */
data class AttendanceListResponse(
    @SerializedName("success") val success: Boolean? = null,
    @SerializedName("status")  val status:  String?  = null,
    @SerializedName("data")    val data:    List<ApiAttendanceItem>? = null,
    @SerializedName("attendance") val attendance: List<ApiAttendanceItem>? = null
)

fun parseIsoDate(dateStr: String?): Long? {
    if (dateStr.isNullOrBlank()) return null
    return try {
        val format = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)
        format.parse(dateStr)?.time
    } catch (e: Exception) {
        null
    }
}
