package com.example.shiftsnap

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.shiftsnap.adapter.ReportHistoryAdapter
import com.example.shiftsnap.api.ApiClient
import com.example.shiftsnap.api.fetchHistoryFromBackend
import com.example.shiftsnap.api.sendReportToBackend
import com.example.shiftsnap.databinding.ActivityRecapListBinding
import com.example.shiftsnap.model.AttendanceRecord
import com.example.shiftsnap.model.AttendanceRepository
import com.example.shiftsnap.model.HistoryItem
import com.example.shiftsnap.model.ReportHistory
import com.example.shiftsnap.model.ReportRepository
import com.google.android.material.imageview.ShapeableImageView
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.tabs.TabLayout
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class RecapListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRecapListBinding
    private lateinit var adapter: ReportHistoryAdapter
    private lateinit var session: SessionManager
    private lateinit var attendanceRepo: AttendanceRepository

    private var currentTabPosition = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        session = SessionManager(this)
        attendanceRepo = AttendanceRepository(this)
        binding = ActivityRecapListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupTabLayout()
        setupRecyclerView()
        setupFab()
        refreshList()
        fetchDataFromDatabase()
    }

    override fun onResume() {
        super.onResume()
        refreshList()
        fetchDataFromDatabase()
    }

    // ── Toolbar ───────────────────────────────────────────────────────────────

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        val opId = session.getOperatorId()
        supportActionBar?.title = "Riwayat"
        supportActionBar?.subtitle = if (opId.isNotEmpty()) "Operator: $opId" else null
        binding.toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }
        binding.toolbar.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.menu_dark_mode -> {
                    val newMode = !session.isDarkMode()
                    session.setDarkMode(newMode)
                    AppCompatDelegate.setDefaultNightMode(
                        if (newMode) AppCompatDelegate.MODE_NIGHT_YES
                        else AppCompatDelegate.MODE_NIGHT_NO
                    )
                    true
                }
                R.id.menu_logout -> {
                    confirmLogout()
                    true
                }
                else -> false
            }
        }
    }

    private fun setupTabLayout() {
        binding.tabFilter.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                currentTabPosition = tab?.position ?: 0
                refreshList()
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
    }

    private fun confirmLogout() {
        AlertDialog.Builder(this)
            .setTitle("Logout")
            .setMessage("Yakin ingin keluar dari akun ini?")
            .setPositiveButton("Logout") { _, _ ->
                session.logout()
                val intent = Intent(this, LoginActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                }
                startActivity(intent)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    // ── Database Fetching & Sync ───────────────────────────────────────────────

    private fun fetchDataFromDatabase() {
        val operatorId = session.getOperatorId()
        binding.progressLoading.visibility = View.VISIBLE

        fetchHistoryFromBackend(
            apiService = ApiClient.instance,
            operatorId = operatorId,
            scope = lifecycleScope,
            onSuccess = { apiReports, apiAttendance ->
                binding.progressLoading.visibility = View.GONE
                if (apiReports.isNotEmpty()) {
                    ReportRepository.syncFromApi(apiReports)
                }
                if (apiAttendance.isNotEmpty()) {
                    attendanceRepo.syncFromApi(apiAttendance)
                }
                refreshList()
            },
            onError = { _ ->
                binding.progressLoading.visibility = View.GONE
            }
        )
    }

    // ── RecyclerView & Combined History Filtering ──────────────────────────────

    private fun setupRecyclerView() {
        adapter = ReportHistoryAdapter(
            onReportClick     = { report -> openDetail(report) },
            onAttendanceClick = { record -> openAttendanceDetail(record) },
            onEditReport      = { report -> openEdit(report) },
            onDeleteReport    = { report -> confirmDelete(report) },
            onShareReport     = { report -> shareReport(report) }
        )
        binding.rvReports.layoutManager = LinearLayoutManager(this)
        binding.rvReports.adapter       = adapter
    }

    private fun refreshList() {
        val operatorId = session.getOperatorId()

        // 1. Load Machine Reports (filtered by operatorId)
        val reportList = ReportRepository.reports.filter { r ->
            operatorId.isBlank() || operatorId.equals("ADMIN", ignoreCase = true) ||
                    r.operatorId.equals(operatorId, ignoreCase = true)
        }.map { HistoryItem.Report(it) }

        // 2. Load Attendance Records (filtered by operatorId)
        val attendanceList = attendanceRepo.all().filter { a ->
            operatorId.isBlank() || operatorId.equals("ADMIN", ignoreCase = true) ||
                    a.operatorId.equals(operatorId, ignoreCase = true)
        }.map { HistoryItem.Attendance(it) }

        // 3. Filter by tab selection (0: Semua, 1: Absensi, 2: Laporan Mesin)
        val combined = when (currentTabPosition) {
            1 -> attendanceList
            2 -> reportList
            else -> reportList + attendanceList
        }.sortedByDescending { it.timestamp }

        adapter.submitList(combined)

        // Empty state UI
        binding.layoutEmpty.visibility = if (combined.isEmpty()) View.VISIBLE else View.GONE
        binding.rvReports.visibility   = if (combined.isEmpty()) View.GONE   else View.VISIBLE
    }

    // ── FAB ───────────────────────────────────────────────────────────────────

    private fun setupFab() {
        binding.fabNewReport.setOnClickListener {
            startActivity(Intent(this, FormReportActivity::class.java))
        }
    }

    // ── Detail Handlers ────────────────────────────────────────────────────────

    private fun openDetail(report: ReportHistory) {
        val intent = Intent(this, DetailReportActivity::class.java).apply {
            putExtra(DetailReportActivity.EXTRA_REPORT_ID, report.id)
        }
        startActivity(intent)
    }

    private fun openAttendanceDetail(record: AttendanceRecord) {
        val view = LayoutInflater.from(this).inflate(R.layout.dialog_attendance_detail, null)

        val tvTitle = view.findViewById<TextView>(R.id.tvTitle)
        val tvWaktu = view.findViewById<TextView>(R.id.tvWaktu)
        val tvInfo = view.findViewById<TextView>(R.id.tvInfo)
        val imgLokasi = view.findViewById<ShapeableImageView>(R.id.imgLokasi)
        val imgWajah = view.findViewById<ShapeableImageView>(R.id.imgWajah)
        val tvLabelFotoKerja = view.findViewById<TextView>(R.id.tvLabelFotoKerja)
        val imgKerja = view.findViewById<ShapeableImageView>(R.id.imgKerja)

        val isMasuk = record.tipe == AttendanceRecord.MASUK
        val sdf = SimpleDateFormat("EEEE, dd MMM yyyy • HH:mm 'WIB'", Locale("id", "ID"))

        tvTitle.text = if (isMasuk) "Detail Absen MASUK" else "Detail Absen PULANG"
        tvWaktu.text = sdf.format(Date(record.timestamp))

        val infoBuilder = StringBuilder()
        infoBuilder.append("Operator ID : ${record.operatorId}\n")
        infoBuilder.append("Tipe Absensi : ${record.tipe.uppercase()}\n")
        if (!record.shift.isNullOrBlank()) infoBuilder.append("Shift : ${record.shift}\n")
        infoBuilder.append("Koordinat : ${record.latitude}, ${record.longitude}\n")
        if (!record.laporanKerja.isNullOrBlank()) {
            infoBuilder.append("\nCatatan Pekerjaan:\n${record.laporanKerja}")
        }
        tvInfo.text = infoBuilder.toString()

        // Load Photos
        val hasLokasi = PhotoLoader.load(imgLokasi, record.fotoLokasiUri, 800)
        imgLokasi.visibility = if (hasLokasi) View.VISIBLE else View.GONE

        val hasWajah = PhotoLoader.load(imgWajah, record.fotoWajahUri, 800)
        imgWajah.visibility = if (hasWajah) View.VISIBLE else View.GONE

        if (!record.fotoKerjaUri.isNullOrBlank()) {
            val hasKerja = PhotoLoader.load(imgKerja, record.fotoKerjaUri, 800)
            if (hasKerja) {
                tvLabelFotoKerja.visibility = View.VISIBLE
                imgKerja.visibility = View.VISIBLE
            }
        }

        AlertDialog.Builder(this)
            .setView(view)
            .setPositiveButton("Tutup", null)
            .show()
    }

    private fun openEdit(report: ReportHistory) {
        val intent = Intent(this, FormReportActivity::class.java).apply {
            putExtra(FormReportActivity.EXTRA_EDIT_REPORT_ID, report.id)
        }
        startActivity(intent)
    }

    private fun confirmDelete(report: ReportHistory) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Laporan?")
            .setMessage("Laporan mesin \"${report.namaMesin}\" akan dihapus permanen.")
            .setPositiveButton("Hapus") { _, _ ->
                ReportRepository.delete(report.id)
                refreshList()
                Snackbar.make(binding.root, "Laporan dihapus", Snackbar.LENGTH_SHORT).show()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun shareReport(report: ReportHistory) {
        val text = buildShareText(report)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type    = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Laporan Mesin ${report.namaMesin} – ShiftSnap")
            putExtra(Intent.EXTRA_TEXT, text)
        }
        startActivity(Intent.createChooser(shareIntent, "Bagikan Laporan via..."))
    }

    private fun buildShareText(report: ReportHistory): String {
        val checklist = buildString {
            append("  - Pelumas / Oli    : ${if (report.cekPelumas) "Sudah" else "Belum"}\n")
            append("  - Suhu Mesin       : ${if (report.cekSuhu) "Sudah" else "Belum"}\n")
            append("  - Modul Kelistrikan: ${if (report.cekListrik) "Sudah" else "Belum"}\n")
            append("  - Kebersihan Area  : ${if (report.cekBersih) "Sudah" else "Belum"}\n")
        }
        val foto = if (report.fotoTerlampir) "Ada (terlampir)" else "Tidak ada"

        return """
*LAPORAN KONDISI MESIN – ShiftSnap*
━━━━━━━━━━━━━━━━━━━━
Mesin     : ${report.namaMesin}
Shift     : ${report.shift}
Operator  : ${report.operatorId}
Status    : ${report.statusMesin}

*Daftar Periksa:*
$checklist
Foto      : $foto
Catatan   : ${report.catatan.ifBlank { "Tidak ada catatan" }}
━━━━━━━━━━━━━━━━━━━━
Dikirim via ShiftSnap App
        """.trimIndent()
    }

    @Suppress("unused")
    private fun sendToBackend(report: ReportHistory) {
        sendReportToBackend(
            apiService = ApiClient.instance,
            report     = report,
            onSuccess  = { response ->
                Snackbar.make(
                    binding.root,
                    "Terkirim ke server (ID: ${response.displayReportId})",
                    Snackbar.LENGTH_LONG
                ).show()
            },
            onError = { message ->
                Snackbar.make(binding.root, "Gagal: $message", Snackbar.LENGTH_LONG).show()
            }
        )
    }
}
