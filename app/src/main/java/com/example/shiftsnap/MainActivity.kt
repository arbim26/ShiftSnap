package com.example.shiftsnap

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.lifecycle.lifecycleScope
import com.example.shiftsnap.api.ApiClient
<<<<<<< HEAD
import com.example.shiftsnap.databinding.ActivityMainBinding
import com.example.shiftsnap.model.AttendanceRecord
import com.example.shiftsnap.model.AttendanceRepository
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
=======
import com.example.shiftsnap.api.fetchHistoryFromBackend
import com.example.shiftsnap.databinding.ActivityMainBinding
import com.example.shiftsnap.model.AttendanceRecord
import com.example.shiftsnap.model.AttendanceRepository
import com.example.shiftsnap.model.ReportRepository
import com.google.android.material.snackbar.Snackbar
>>>>>>> 9641a8c0e43a732261b9fb9bd3396f8b56c0f3b8
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

<<<<<<< HEAD
// ═══════════════════════════════════════════════════════════════════════════════
// MainActivity.kt
//
// PERUBAHAN (sinkronisasi GSM ↔ ShiftSnap):
//   • ApiClient.init(session) dipanggil di sini agar interceptor token aktif.
//   • setupUser() kini menampilkan Nama_Pegawai dari SessionManager
//     (bukan hanya ID operator).
//   • Logout sekarang memanggil POST /api/auth/logout sebelum clear sesi lokal.
// ═══════════════════════════════════════════════════════════════════════════════

=======
>>>>>>> 9641a8c0e43a732261b9fb9bd3396f8b56c0f3b8
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var session: SessionManager
<<<<<<< HEAD
=======
    private lateinit var attendanceRepo: AttendanceRepository

    private val jamFormat = SimpleDateFormat("HH:mm", Locale("id", "ID"))
>>>>>>> 9641a8c0e43a732261b9fb9bd3396f8b56c0f3b8

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        session = SessionManager(this)
<<<<<<< HEAD
        ApiClient.init(session)   // wajib: pastikan interceptor punya token terbaru
=======
        attendanceRepo = AttendanceRepository(this)
>>>>>>> 9641a8c0e43a732261b9fb9bd3396f8b56c0f3b8

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        setupUser()
        setupClickListeners()
<<<<<<< HEAD
        updateAttendanceStatus()
=======
>>>>>>> 9641a8c0e43a732261b9fb9bd3396f8b56c0f3b8
    }

    override fun onResume() {
        super.onResume()
<<<<<<< HEAD
        updateAttendanceStatus()
=======
        binding.tvTanggal.text = SimpleDateFormat("EEEE, dd MMMM yyyy", Locale("id", "ID"))
            .format(Date())
        syncTodayDataFromDatabase()
        refreshAttendanceStatus()
    }

    private fun syncTodayDataFromDatabase() {
        val operatorId = session.getOperatorId()
        fetchHistoryFromBackend(
            apiService = ApiClient.instance,
            operatorId = operatorId,
            scope = lifecycleScope,
            onSuccess = { apiReports, apiAttendance ->
                if (apiReports.isNotEmpty()) {
                    ReportRepository.syncFromApi(apiReports)
                }
                if (apiAttendance.isNotEmpty()) {
                    attendanceRepo.syncFromApi(apiAttendance)
                }
                refreshAttendanceStatus()
            }
        )
>>>>>>> 9641a8c0e43a732261b9fb9bd3396f8b56c0f3b8
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

<<<<<<< HEAD
    override fun onOptionsItemSelected(item: MenuItem): Boolean = when (item.itemId) {
        R.id.menu_dark_mode -> {
            val newMode = !session.isDarkMode()
            session.setDarkMode(newMode)
            AppCompatDelegate.setDefaultNightMode(
                if (newMode) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
            )
            Snackbar.make(binding.root, if (newMode) "Mode Gelap aktif" else "Mode Terang aktif", Snackbar.LENGTH_SHORT).show()
            true
        }
        R.id.menu_logout -> { confirmLogout(); true }
        else -> super.onOptionsItemSelected(item)
=======
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.menu_dark_mode -> {
                val newMode = !session.isDarkMode()
                session.setDarkMode(newMode)
                AppCompatDelegate.setDefaultNightMode(
                    if (newMode) AppCompatDelegate.MODE_NIGHT_YES
                    else AppCompatDelegate.MODE_NIGHT_NO
                )
                val msg = if (newMode) "Mode Gelap aktif" else "Mode Terang aktif"
                Snackbar.make(binding.root, msg, Snackbar.LENGTH_SHORT).show()
                true
            }
            R.id.menu_logout -> {
                confirmLogout()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
>>>>>>> 9641a8c0e43a732261b9fb9bd3396f8b56c0f3b8
    }

    private fun confirmLogout() {
        AlertDialog.Builder(this)
            .setTitle("Logout")
            .setMessage("Yakin ingin keluar dari akun ini?")
<<<<<<< HEAD
            .setPositiveButton("Logout") { _, _ -> performLogout() }
=======
            .setPositiveButton("Logout") { _, _ ->
                session.logout()
                val intent = Intent(this, LoginActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                }
                startActivity(intent)
            }
>>>>>>> 9641a8c0e43a732261b9fb9bd3396f8b56c0f3b8
            .setNegativeButton("Batal", null)
            .show()
    }

<<<<<<< HEAD
    /**
     * 1. Panggil POST /api/auth/logout ke backend (best-effort, tidak blocking).
     * 2. Hapus sesi lokal.
     * 3. Navigasi ke LoginActivity.
     */
    private fun performLogout() {
        lifecycleScope.launch {
            try { ApiClient.apiService.logout() } catch (_: Exception) { /* abaikan */ }
            session.logout()
            startActivity(
                Intent(this@MainActivity, LoginActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                }
            )
        }
    }

    private fun setupUser() {
        // Tampilkan nama pegawai (dari GSM) jika ada, fallback ke ID
        val nama = session.getOperatorNama().ifBlank { session.getOperatorId() }
        binding.tvOperatorName.text = nama.ifBlank { "Operator" }
    }

    private fun updateAttendanceStatus() {
        val repo      = AttendanceRepository(this)
        val id        = session.getOperatorId()
        val masuk     = repo.todayMasuk(id)
        val pulang    = repo.todayPulang(id)
        val timeFmt   = SimpleDateFormat("HH:mm", Locale.getDefault())

        val masukText  = if (masuk  != null) "sudah (${timeFmt.format(Date(masuk.timestamp))})"  else "belum"
        val pulangText = if (pulang != null) "sudah (${timeFmt.format(Date(pulang.timestamp))})" else "belum"

        binding.tvStatusAbsen.text = "Masuk: $masukText  •  Pulang: $pulangText"
    }

    private fun setupClickListeners() {
        binding.cardAttendance.setOnClickListener    { navigateToAttendance() }
        binding.btnMainAbsenMasuk.setOnClickListener { navigateToAttendance(AttendanceRecord.MASUK) }
        binding.btnMainAbsenPulang.setOnClickListener{ navigateToAttendance(AttendanceRecord.PULANG) }
        binding.cardNewReport.setOnClickListener     { navigateToNewReport() }
        binding.cardRecap.setOnClickListener         { navigateToRecap() }
        binding.fabNewReport.setOnClickListener      { navigateToNewReport() }
    }

    private fun navigateToAttendance(jenis: String? = null) {
        val nama = session.getOperatorNama().ifBlank { session.getOperatorId() }
        startActivity(Intent(this, AttendanceActivity::class.java).apply {
            putExtra(AttendanceActivity.EXTRA_OPERATOR_NAME, nama.ifBlank { "Operator" })
            if (jenis != null) putExtra(AttendanceActivity.EXTRA_JENIS, jenis)
        })
    }

    private fun navigateToNewReport()  = startActivity(Intent(this, FormReportActivity::class.java))
    private fun navigateToRecap()      = startActivity(Intent(this, RecapListActivity::class.java))
=======
    private fun setupUser() {
        val operatorId = session.getOperatorId()
        binding.tvOperatorName.text = if (operatorId.isNotEmpty()) operatorId else "Operator"
    }

    private fun setupClickListeners() {
        binding.cardAttendance.setOnClickListener { navigateToAttendance() }
        binding.cardNewReport.setOnClickListener { navigateToNewReport() }
        binding.cardRecap.setOnClickListener { navigateToRecap() }
    }

    // ── Absensi & Laporan Status ─────────────────────────────────────────────

    private fun refreshAttendanceStatus() {
        val id = session.getOperatorId()
        val masuk = attendanceRepo.todayMasuk(id)
        val pulang = attendanceRepo.todayPulang(id)

        binding.tvAbsenMasukInfo.text =
            masuk?.let { "Pukul ${jamFormat.format(Date(it.timestamp))}" } ?: "Belum absen masuk"
        binding.tvAbsenPulangInfo.text =
            pulang?.let { "Pukul ${jamFormat.format(Date(it.timestamp))}" } ?: "Belum absen pulang"

        val (label, bg, fg) = when {
            pulang != null -> Triple("Selesai", R.color.status_normal_bg, R.color.status_normal_text)
            masuk != null -> Triple(
                "Sedang bekerja",
                R.color.md_theme_primaryContainer,
                R.color.md_theme_onPrimaryContainer
            )
            else -> Triple("Belum absen", R.color.status_warning_bg, R.color.status_warning_text)
        }
        binding.chipAbsenState.text = label
        binding.chipAbsenState.setChipBackgroundColorResource(bg)
        binding.chipAbsenState.setTextColor(getColor(fg))

        val selesai = pulang != null
        binding.cardAttendance.alpha = if (selesai) 0.5f else 1f
        binding.tvAttendanceTitle.text = when {
            selesai -> "Absensi Selesai"
            masuk != null -> "Absen Pulang"
            else -> "Absen Masuk"
        }
        binding.tvAttendanceSubtitle.text = when {
            selesai -> "Sampai jumpa besok"
            masuk != null -> "Isi pekerjaan hari ini"
            else -> "Dokumentasi Absen"
        }
    }

    private fun navigateToAttendance() {
        val operatorId = session.getOperatorId()

        // Sync dulu dari database sebelum navigasi
        syncTodayDataFromDatabase()

        // Sudah absen pulang → absensi hari ini selesai, tidak bisa absen lagi
        if (attendanceRepo.todayPulang(operatorId) != null) {
            Snackbar.make(
                binding.root,
                "Kamu sudah absen masuk dan pulang hari ini",
                Snackbar.LENGTH_SHORT
            ).show()
            return
        }

        val tipe = if (attendanceRepo.todayMasuk(operatorId) != null)
            AttendanceRecord.PULANG else AttendanceRecord.MASUK

        val intent = Intent(this, AttendanceActivity::class.java).apply {
            putExtra(
                AttendanceActivity.EXTRA_OPERATOR_NAME,
                if (operatorId.isNotEmpty()) operatorId else "Operator"
            )
            putExtra(AttendanceActivity.EXTRA_TIPE, tipe)
        }
        startActivity(intent)
    }

    private fun navigateToNewReport() {
        val operatorId = session.getOperatorId()

        // Sync dulu dari database
        syncTodayDataFromDatabase()

        // Batasi 1 laporan per hari per akun
        if (ReportRepository.todayReport(operatorId) != null) {
            Snackbar.make(
                binding.root,
                "Kamu sudah membuat 1 laporan mesin hari ini",
                Snackbar.LENGTH_SHORT
            ).show()
            return
        }

        startActivity(Intent(this, FormReportActivity::class.java))
    }

    private fun navigateToRecap() {
        startActivity(Intent(this, RecapListActivity::class.java))
    }
>>>>>>> 9641a8c0e43a732261b9fb9bd3396f8b56c0f3b8
}
