package com.example.shiftsnap.api

import com.google.gson.annotations.SerializedName

/**
 * Request body – dikirim ke endpoint POST /reports.
 */
data class MachineReportRequest(

    @SerializedName("operator_id")
    val operatorId: String,

    @SerializedName("machine_name")
    val machineName: String,

    @SerializedName("shift")
    val shift: String,

    @SerializedName("machine_status")
    val machineStatus: String,

    @SerializedName("notes")
    val notes: String,

    @SerializedName("has_photo")
    val hasPhoto: Boolean,

    /** Epoch millis – waktu laporan dibuat di device. */
    @SerializedName("reported_at")
    val reportedAt: Long
)

/**
 * Response body – diterima dari backend setelah laporan berhasil disimpan.
 */
data class MachineReportResponse(

    @SerializedName("success")
    val success: Boolean,

    @SerializedName("message")
    val message: String,

    /** ID unik laporan yang ditetapkan oleh server. */
    @SerializedName("report_id")
    val reportId: String,

    /** Timestamp server (ISO 8601). */
    @SerializedName("server_timestamp")
    val serverTimestamp: String
)

/**
 * Wrapper umum untuk respons API yang berisi list laporan (GET /reports).
 */
data class ReportListResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("data")    val data:    List<MachineReportResponse>
)
