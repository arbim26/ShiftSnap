package com.example.shiftsnap.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.PopupMenu
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.shiftsnap.PhotoLoader
import com.example.shiftsnap.R
import com.example.shiftsnap.databinding.ItemReportHistoryBinding
import com.example.shiftsnap.model.AttendanceRecord
import com.example.shiftsnap.model.HistoryItem
import com.example.shiftsnap.model.ReportHistory
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * RecyclerView Adapter untuk daftar riwayat (Laporan Mesin + Absensi) di RecapListActivity.
 */
class ReportHistoryAdapter(
    private val onReportClick: (ReportHistory) -> Unit,
    private val onAttendanceClick: (AttendanceRecord) -> Unit,
    private val onEditReport: (ReportHistory) -> Unit,
    private val onDeleteReport: (ReportHistory) -> Unit,
    private val onShareReport: (ReportHistory) -> Unit
) : ListAdapter<HistoryItem, ReportHistoryAdapter.ViewHolder>(DiffCallback) {

    private object DiffCallback : DiffUtil.ItemCallback<HistoryItem>() {
        override fun areItemsTheSame(old: HistoryItem, new: HistoryItem) =
            old.id == new.id && old.javaClass == new.javaClass

        override fun areContentsTheSame(old: HistoryItem, new: HistoryItem) =
            old == new
    }

    inner class ViewHolder(
        private val binding: ItemReportHistoryBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        private val sdf = SimpleDateFormat("dd MMM yyyy  •  HH:mm", Locale("id", "ID"))

        fun bind(item: HistoryItem, context: Context) {
            when (item) {
                is HistoryItem.Report -> bindReport(item.report, context)
                is HistoryItem.Attendance -> bindAttendance(item.record, context)
            }
        }

        private fun bindReport(report: ReportHistory, context: Context) {
            // Header
            binding.tvMesinName.text = report.namaMesin
            binding.tvShift.text = if (report.shift.isNotBlank()) report.shift else "Shift Tidak Ditentukan"
            binding.tvTimestamp.text = sdf.format(Date(report.timestamp))
            binding.tvOperator.text = "Operator: ${report.operatorId}"

            // Chip status
            binding.chipStatus.text = report.statusMesin
            val (bgColor, textColor) = when {
                report.statusMesin.contains("Normal", ignoreCase = true) ->
                    R.color.status_normal_bg to R.color.status_normal_text
                report.statusMesin.contains("Maintenance", ignoreCase = true) ->
                    R.color.status_warning_bg to R.color.status_warning_text
                else ->
                    R.color.status_error_bg to R.color.status_error_text
            }
            binding.chipStatus.setChipBackgroundColorResource(bgColor)
            binding.chipStatus.setTextColor(ContextCompat.getColor(context, textColor))

            // Checklist summary
            val checks = buildString {
                if (report.cekPelumas) append("🛢️ ")
                if (report.cekSuhu) append("🌡️ ")
                if (report.cekListrik) append("⚡ ")
                if (report.cekBersih) append("🧹 ")
                if (isEmpty()) append("Tidak ada")
            }
            binding.tvChecklist.text = "Diperiksa: $checks"

            // Foto text
            binding.tvFoto.text = if (report.fotoTerlampir) "📷 Ada foto" else "Tanpa foto"

            // Foto preview thumbnail
            if (report.fotoTerlampir && report.fotoUri.isNotBlank()) {
                val loaded = PhotoLoader.load(binding.imgPreview, report.fotoUri, 600)
                binding.imgPreview.visibility = if (loaded) View.VISIBLE else View.GONE
            } else {
                binding.imgPreview.visibility = View.GONE
            }

            // Catatan preview
            binding.tvCatatanPreview.text = report.catatan.ifBlank { "– Tidak ada catatan –" }

            // Click entire card
            binding.root.setOnClickListener { onReportClick(report) }

            // Overflow menu
            binding.btnOverflow.setOnClickListener { view ->
                PopupMenu(context, view).apply {
                    menuInflater.inflate(R.menu.menu_report_item, menu)
                    setOnMenuItemClickListener { menuItem ->
                        when (menuItem.itemId) {
                            R.id.action_edit -> { onEditReport(report); true }
                            R.id.action_delete -> { onDeleteReport(report); true }
                            R.id.action_resend -> { onShareReport(report); true }
                            else -> false
                        }
                    }
                    show()
                }
            }
        }

        private fun bindAttendance(record: AttendanceRecord, context: Context) {
            val isMasuk = record.tipe == AttendanceRecord.MASUK
            binding.tvMesinName.text = if (isMasuk) "Absensi MASUK" else "Absensi PULANG"
            binding.tvShift.text = record.shift ?: "Shift –"
            binding.tvTimestamp.text = sdf.format(Date(record.timestamp))
            binding.tvOperator.text = "Operator: ${record.operatorId}"

            // Chip status
            binding.chipStatus.text = if (isMasuk) "MASUK" else "PULANG"
            val (bgColor, textColor) = if (isMasuk) {
                R.color.status_normal_bg to R.color.status_normal_text
            } else {
                R.color.status_warning_bg to R.color.status_warning_text
            }
            binding.chipStatus.setChipBackgroundColorResource(bgColor)
            binding.chipStatus.setTextColor(ContextCompat.getColor(context, textColor))

            // Details summary
            binding.tvChecklist.text = "GPS: ${String.format(Locale.US, "%.5f, %.5f", record.latitude, record.longitude)}"
            binding.tvFoto.text = "📷 Foto Lokasi & Wajah"

            // Load photo preview (Priority: Foto Kerja -> Foto Lokasi -> Foto Wajah)
            val photoUriToDisplay = record.fotoKerjaUri?.takeIf { it.isNotBlank() }
                ?: record.fotoLokasiUri.takeIf { it.isNotBlank() }
                ?: record.fotoWajahUri.takeIf { it.isNotBlank() }

            if (photoUriToDisplay != null) {
                val loaded = PhotoLoader.load(binding.imgPreview, photoUriToDisplay, 600)
                binding.imgPreview.visibility = if (loaded) View.VISIBLE else View.GONE
            } else {
                binding.imgPreview.visibility = View.GONE
            }

            // Laporan kerja / catatan
            val catatan = record.laporanKerja
            binding.tvCatatanPreview.text = if (!catatan.isNullOrBlank()) "Pekerjaan: $catatan" else "Absensi Harian Shift"

            // Click entire card
            binding.root.setOnClickListener { onAttendanceClick(record) }

            // Overflow menu for attendance (Show Detail)
            binding.btnOverflow.setOnClickListener {
                onAttendanceClick(record)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemReportHistoryBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position), holder.itemView.context)
    }
}
