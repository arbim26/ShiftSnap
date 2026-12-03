package com.example.shiftsnap.model

import java.util.Calendar

/**
 * Repository sederhana berbasis in-memory list + sync dari database API.
 */
object ReportRepository {

    private val _reports = mutableListOf<ReportHistory>()

    /** Daftar laporan (terbaru di atas). */
    val reports: List<ReportHistory>
        get() = _reports.sortedByDescending { it.timestamp }

    /** Tambah laporan baru. */
    fun add(report: ReportHistory) {
        if (_reports.none { it.id == report.id }) {
            _reports.add(0, report)
        }
    }

    /** Laporan mesin hari ini untuk operator tertentu. */
    fun todayReport(operatorId: String): ReportHistory? {
        val todayCal = Calendar.getInstance()
        return reports.find { r ->
            (operatorId.isBlank() || r.operatorId.equals(operatorId, ignoreCase = true)) &&
                    isToday(r.timestamp, todayCal)
        }
    }

    private fun isToday(millis: Long, todayCal: Calendar): Boolean {
        val cal = Calendar.getInstance().apply { timeInMillis = millis }
        return cal.get(Calendar.YEAR) == todayCal.get(Calendar.YEAR) &&
                cal.get(Calendar.DAY_OF_YEAR) == todayCal.get(Calendar.DAY_OF_YEAR)
    }

    /** Sync laporan dari Database API. */
    fun syncFromApi(apiReports: List<ReportHistory>) {
        for (report in apiReports) {
            val idx = _reports.indexOfFirst { it.id == report.id }
            if (idx != -1) {
                _reports[idx] = report
            } else {
                _reports.add(report)
            }
        }
    }

    /** Hapus laporan berdasarkan ID. */
    fun delete(id: String) {
        _reports.removeAll { it.id == id }
    }

    /** Ambil laporan berdasarkan ID (untuk Edit). */
    fun getById(id: String): ReportHistory? = _reports.find { it.id == id }

    /** Update laporan yang sudah ada (untuk Edit). */
    fun update(updated: ReportHistory) {
        val idx = _reports.indexOfFirst { it.id == updated.id }
        if (idx != -1) _reports[idx] = updated
    }
}
