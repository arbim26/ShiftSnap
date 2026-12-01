package com.example.shiftsnap.api

import com.google.gson.annotations.SerializedName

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
 * Wrapper umum untuk respons API yang berisi list laporan (GET /reports).
 */
data class ReportListResponse(
    @SerializedName("success") val success: Boolean? = null,
    @SerializedName("status")  val status:  String?  = null,
    @SerializedName("data")    val data:    List<MachineReportResponse>? = null
)

/**
 * Request body – dikirim ke endpoint POST /attendance.
 */
data class AttendanceRequest(
    @SerializedName("operator_id") val operatorId: String,
    val tipe: String,              // ← jenis → tipe
    val latitude: Double,
    val longitude: Double,
    val shift: String?,
    val keterangan: String? = null
)

/**
 * Response body – diterima dari backend setelah absensi berhasil disimpan.
 */
data class AttendanceResponse(
    @SerializedName("success")       val success: Boolean,
    @SerializedName("message")       val message: String,
    @SerializedName("attendance_id") val attendanceId: String? = null
)

/**
 * Wrapper umum untuk respons API yang berisi list absensi (GET /attendance).
 */
data class AttendanceListResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("data")    val data:    List<AttendanceResponse>
)
