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
import com.example.shiftsnap.databinding.ActivityMainBinding
import com.example.shiftsnap.model.AttendanceRecord
import com.example.shiftsnap.model.AttendanceRepository
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// ═══════════════════════════════════════════════════════════════════════════════
// MainActivity.kt
//
// PERUBAHAN (sinkronisasi GSM ↔ ShiftSnap):
//   • ApiClient.init(session) dipanggil di sini agar interceptor token aktif.
//   • setupUser() kini menampilkan Nama_Pegawai dari SessionManager
//     (bukan hanya ID operator).
//   • Logout sekarang memanggil POST /api/auth/logout sebelum clear sesi lokal.
// ═══════════════════════════════════════════════════════════════════════════════

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var session: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        session = SessionManager(this)
        ApiClient.init(session)   // wajib: pastikan interceptor punya token terbaru

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        setupUser()
        setupClickListeners()
        updateAttendanceStatus()
    }

    override fun onResume() {
        super.onResume()
        updateAttendanceStatus()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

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
    }

    private fun confirmLogout() {
        AlertDialog.Builder(this)
            .setTitle("Logout")
            .setMessage("Yakin ingin keluar dari akun ini?")
            .setPositiveButton("Logout") { _, _ -> performLogout() }
            .setNegativeButton("Batal", null)
            .show()
    }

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
}
