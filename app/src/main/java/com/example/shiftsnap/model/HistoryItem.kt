package com.example.shiftsnap.model

sealed class HistoryItem {
    abstract val id: String
    abstract val timestamp: Long
    abstract val operatorId: String

    data class Report(val report: ReportHistory) : HistoryItem() {
        override val id: String get() = report.id
        override val timestamp: Long get() = report.timestamp
        override val operatorId: String get() = report.operatorId
    }

    data class Attendance(val record: AttendanceRecord) : HistoryItem() {
        override val id: String get() = record.id
        override val timestamp: Long get() = record.timestamp
        override val operatorId: String get() = record.operatorId
    }
}
