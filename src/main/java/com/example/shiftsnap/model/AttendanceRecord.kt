package com.example.shiftsnap.model

data class AttendanceRecord(
    val id: String = java.util.UUID.randomUUID().toString(),
    val operatorId: String,
    val jenis: String,
    val timestamp: Long = System.currentTimeMillis(),
    val latitude: Double,
    val longitude: Double,
    val fotoLokasiUri: String? = null,
    val fotoWajahUri: String? = null,
    val laporanKerja: String? = null,
    val fotoKerjaUri: String? = null
) {
    companion object {
        const val MASUK = "MASUK"
        const val PULANG = "PULANG"
    }
}
