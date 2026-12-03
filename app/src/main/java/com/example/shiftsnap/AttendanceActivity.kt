package com.example.shiftsnap

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.lifecycleScope
import com.example.shiftsnap.model.AttendanceRecord
import com.example.shiftsnap.model.AttendanceRepository
import com.example.shiftsnap.model.AttendanceResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.button.MaterialButtonToggleGroup
import com.google.android.material.chip.Chip
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// ═══════════════════════════════════════════════════════════════════════════════
// AttendanceActivity.kt
//
// PERUBAHAN (sinkronisasi GSM ↔ ShiftSnap):
//   • submitAttendance() sekarang memanggil AttendanceRepository.submitAbsensi()
//     untuk mengirim data ke backend GSM via POST /api/absensi (multipart).
//   • Record lokal tetap disimpan (untuk status hari ini offline).
//   • Progress indicator ditampilkan selama API call berlangsung.
//   • Jika API gagal, record lokal tetap tersimpan dan user diberi notifikasi.
// ═══════════════════════════════════════════════════════════════════════════════

class AttendanceActivity : AppCompatActivity() {

    // ── Views ────────────────────────────────────────────────────────────────
    private lateinit var toolbar:          MaterialToolbar
    private lateinit var tvNama:           TextView
    private lateinit var tvWaktu:          TextView
    private lateinit var tvStatus:         TextView
    private lateinit var toggleJenis:      MaterialButtonToggleGroup

    private lateinit var layoutLokasiEmpty: View
    private lateinit var imgLokasi:         ImageView
    private lateinit var chipLokasi:        Chip
    private lateinit var tvLokasiError:     TextView
    private lateinit var tvKoordinat:       TextView
    private lateinit var btnFotoLokasi:     MaterialButton

    private lateinit var layoutWajahEmpty: View
    private lateinit var imgWajah:         ImageView
    private lateinit var chipWajah:        Chip
    private lateinit var tvWajahError:     TextView
    private lateinit var btnFotoWajah:     MaterialButton

    private lateinit var cardPekerjaan: View
    private lateinit var tilPekerjaan:  TextInputLayout
    private lateinit var etPekerjaan:   TextInputEditText
    private lateinit var imgKerja:      ImageView
    private lateinit var btnFotoKerja:  MaterialButton

    private lateinit var btnKirim:       MaterialButton
    private lateinit var progressKirim:  View   // ProgressBar / indeterminate

    // ── State ────────────────────────────────────────────────────────────────
    private var lokasiUri:       Uri?      = null
    private var wajahUri:        Uri?      = null
    private var kerjaUri:        Uri?      = null
    private var pendingUri:      Uri?      = null
    private var currentLocation: Location? = null
    private var pendingAction:   (() -> Unit)? = null

    private lateinit var repo:       AttendanceRepository
    private lateinit var operatorId: String

    private val fusedClient by lazy { LocationServices.getFusedLocationProviderClient(this) }
    private val dateFormat  = SimpleDateFormat("EEEE, dd MMM yyyy  HH:mm", Locale("id", "ID"))

    // ── Launchers ────────────────────────────────────────────────────────────
    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
            if (result.values.all { it }) pendingAction?.invoke()
            else Toast.makeText(this, "Izin kamera/lokasi diperlukan untuk absensi", Toast.LENGTH_LONG).show()
            pendingAction = null
        }

    private val takeLokasiLauncher =
        registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
            if (success) { lokasiUri = pendingUri; showLokasiPreview() }
            pendingUri = null
        }

    private val takeWajahLauncher =
        registerForActivityResult(FrontCameraContract()) { success ->
            if (success) { wajahUri = pendingUri; showWajahPreview() }
            pendingUri = null
        }

    private val takeKerjaLauncher =
        registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
            if (success) {
                kerjaUri = pendingUri
                imgKerja.visibility = View.VISIBLE
                PhotoLoader.load(imgKerja, kerjaUri.toString())
                btnFotoKerja.text = "Ambil Ulang Foto Hasil Kerja"
            }
            pendingUri = null
        }

    // ── Lifecycle ────────────────────────────────────────────────────────────
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_attendance)

        repo       = AttendanceRepository(this)
        operatorId = SessionManager(this).getOperatorId()

        bindViews()
        setupHeader()
        setupListeners()

        if (hasPermission(Manifest.permission.ACCESS_FINE_LOCATION)) fetchLocation()
    }

    private fun bindViews() {
        toolbar         = findViewById(R.id.toolbar)
        tvNama          = findViewById(R.id.tvAbsenNama)
        tvWaktu         = findViewById(R.id.tvAbsenWaktu)
        tvStatus        = findViewById(R.id.tvAbsenStatus)
        toggleJenis     = findViewById(R.id.toggleJenisAbsen)

        layoutLokasiEmpty = findViewById(R.id.layoutLokasiEmpty)
        imgLokasi         = findViewById(R.id.imgFotoLokasi)
        chipLokasi        = findViewById(R.id.chipLokasiAttached)
        tvLokasiError     = findViewById(R.id.tvLokasiError)
        tvKoordinat       = findViewById(R.id.tvKoordinat)
        btnFotoLokasi     = findViewById(R.id.btnAmbilFotoLokasi)

        layoutWajahEmpty  = findViewById(R.id.layoutWajahEmpty)
        imgWajah          = findViewById(R.id.imgFotoWajah)
        chipWajah         = findViewById(R.id.chipWajahAttached)
        tvWajahError      = findViewById(R.id.tvWajahError)
        btnFotoWajah      = findViewById(R.id.btnAmbilFotoWajah)

        cardPekerjaan     = findViewById(R.id.cardPekerjaan)
        tilPekerjaan      = findViewById(R.id.tilPekerjaan)
        etPekerjaan       = findViewById(R.id.etPekerjaan)
        imgKerja          = findViewById(R.id.imgFotoKerja)
        btnFotoKerja      = findViewById(R.id.btnAmbilFotoKerja)

        btnKirim          = findViewById(R.id.btnKirimAbsen)
        progressKirim     = findViewById(R.id.progressKirimAbsen)
    }

    private fun setupHeader() {
        toolbar.setNavigationOnClickListener { finish() }
        tvNama.text  = intent.getStringExtra(EXTRA_OPERATOR_NAME) ?: "Operator"
        tvWaktu.text = dateFormat.format(Date())

        val pekerjaanTerkirim = repo.todayPulang(operatorId)?.laporanKerja
        tvStatus.text = buildString {
            append("Hari ini → ${repo.statusText(operatorId)}")
            if (!pekerjaanTerkirim.isNullOrBlank()) append("\nPekerjaan: $pekerjaanTerkirim")
        }

        val jenis = intent.getStringExtra(EXTRA_JENIS) ?: AttendanceRecord.MASUK
        toggleJenis.check(
            if (jenis == AttendanceRecord.PULANG) R.id.btnAbsenPulang else R.id.btnAbsenMasuk
        )
    }

    private fun setupListeners() {
        btnFotoLokasi.setOnClickListener {
            requestPermissions(Manifest.permission.CAMERA, Manifest.permission.ACCESS_FINE_LOCATION) {
                fetchLocation()
                launchCamera("ABSEN_LOKASI") { uri -> takeLokasiLauncher.launch(uri) }
            }
        }
        btnFotoWajah.setOnClickListener {
            requestPermissions(Manifest.permission.CAMERA) {
                launchCamera("ABSEN_WAJAH") { uri -> takeWajahLauncher.launch(uri) }
            }
        }
        btnFotoKerja.setOnClickListener {
            requestPermissions(Manifest.permission.CAMERA) {
                launchCamera("ABSEN_KERJA") { uri -> takeKerjaLauncher.launch(uri) }
            }
        }
        toggleJenis.addOnButtonCheckedListener { _, _, isChecked -> if (isChecked) updateJenisUi() }
        updateJenisUi()
        btnKirim.setOnClickListener { submitAttendance() }
    }

    private fun updateJenisUi() {
        val pulang = toggleJenis.checkedButtonId == R.id.btnAbsenPulang
        cardPekerjaan.visibility = if (pulang) View.VISIBLE else View.GONE
        btnKirim.text = if (pulang) "Kirim Absen Pulang" else "Kirim Absen Masuk"
    }

    // ── Kamera ───────────────────────────────────────────────────────────────
    private fun launchCamera(prefix: String, launch: (Uri) -> Unit) {
        val file = createImageFile(prefix)
        val uri  = FileProvider.getUriForFile(this, "$packageName.fileprovider", file)
        pendingUri = uri
        launch(uri)
    }

    private fun createImageFile(prefix: String): File {
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val dir   = getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        return File(dir, "${prefix}_$stamp.jpg")
    }

    private fun showLokasiPreview() {
        PhotoLoader.load(imgLokasi, lokasiUri.toString())
        imgLokasi.visibility         = View.VISIBLE
        layoutLokasiEmpty.visibility = View.GONE
        chipLokasi.visibility        = View.VISIBLE
        tvLokasiError.visibility     = View.GONE
        btnFotoLokasi.text           = "Ambil Ulang Foto Lokasi"
    }

    private fun showWajahPreview() {
        PhotoLoader.load(imgWajah, wajahUri.toString())
        imgWajah.visibility         = View.VISIBLE
        layoutWajahEmpty.visibility = View.GONE
        chipWajah.visibility        = View.VISIBLE
        tvWajahError.visibility     = View.GONE
        btnFotoWajah.text           = "Ambil Ulang Foto Wajah"
    }

    // ── Lokasi GPS ────────────────────────────────────────────────────────────
    @SuppressLint("MissingPermission")
    private fun fetchLocation() {
        if (!hasPermission(Manifest.permission.ACCESS_FINE_LOCATION)) return
        tvKoordinat.text = "Mencari koordinat…"
        fusedClient
            .getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, CancellationTokenSource().token)
            .addOnSuccessListener { loc ->
                if (loc != null) {
                    currentLocation = loc
                    tvKoordinat.text = String.format(
                        Locale.US, "%.6f, %.6f  (±%d m)",
                        loc.latitude, loc.longitude, loc.accuracy.toInt()
                    )
                } else {
                    tvKoordinat.text = "Koordinat tidak tersedia. Aktifkan GPS."
                }
            }
            .addOnFailureListener { tvKoordinat.text = "Gagal mendapatkan koordinat" }
    }

    // ── Submit (lokal + API) ──────────────────────────────────────────────────
    private fun submitAttendance() {
        var valid = true
        if (lokasiUri  == null) { tvLokasiError.visibility = View.VISIBLE; valid = false }
        if (wajahUri   == null) { tvWajahError.visibility  = View.VISIBLE; valid = false }
        if (currentLocation == null) {
            Toast.makeText(this, "Koordinat GPS belum didapat. Tunggu sebentar atau aktifkan GPS.", Toast.LENGTH_LONG).show()
            fetchLocation(); valid = false
        }
        if (!valid) return

        val jenis = if (toggleJenis.checkedButtonId == R.id.btnAbsenMasuk)
            AttendanceRecord.MASUK else AttendanceRecord.PULANG
        val loc   = currentLocation!!

        // Cek aturan harian (berbasis cache lokal)
        if (jenis == AttendanceRecord.MASUK && repo.todayMasuk(operatorId) != null) {
            Toast.makeText(this, "Kamu sudah absen masuk hari ini", Toast.LENGTH_LONG).show(); return
        }
        if (jenis == AttendanceRecord.PULANG) {
            if (repo.todayMasuk(operatorId)  == null) {
                Toast.makeText(this, "Absen masuk dulu sebelum absen pulang", Toast.LENGTH_LONG).show(); return
            }
            if (repo.todayPulang(operatorId) != null) {
                Toast.makeText(this, "Kamu sudah absen pulang hari ini", Toast.LENGTH_LONG).show(); return
            }
        }

        var pekerjaan: String? = null
        if (jenis == AttendanceRecord.PULANG) {
            pekerjaan = etPekerjaan.text?.toString()?.trim().orEmpty()
            if (pekerjaan.isEmpty()) {
                tilPekerjaan.error = "Isi dulu pekerjaan yang dikerjakan hari ini"
                tilPekerjaan.requestFocus(); return
            }
            tilPekerjaan.error = null
        }

        // 1. Simpan ke cache lokal dulu
        val record = AttendanceRecord(
            operatorId   = operatorId,
            jenis        = jenis,
            latitude     = loc.latitude,
            longitude    = loc.longitude,
            fotoLokasiUri = lokasiUri.toString(),
            fotoWajahUri  = wajahUri.toString(),
            laporanKerja  = pekerjaan,
            fotoKerjaUri  = kerjaUri?.toString()
        )
        repo.add(record)

        // 2. Kirim ke backend GSM
        setSubmitting(true)
        lifecycleScope.launch {
            // Konversi URI foto lokasi ke File untuk diupload
            val fotoFile = lokasiUri?.let { repo.uriToFile(this@AttendanceActivity, it, "absen") }

            val result = repo.submitAbsensi(
                tipe       = jenis.lowercase(),   // "masuk" / "pulang" sesuai enum backend
                latitude   = loc.latitude,
                longitude  = loc.longitude,
                keterangan = pekerjaan,
                fotoFile   = fotoFile
            )

            setSubmitting(false)

            when (result) {
                is AttendanceResult.Success -> {
                    val label = if (jenis == AttendanceRecord.MASUK) "masuk" else "pulang"
                    Toast.makeText(this@AttendanceActivity, "Absen $label berhasil dikirim ke server", Toast.LENGTH_SHORT).show()
                    finishWithResult(record)
                }
                is AttendanceResult.Error -> {
                    // Data sudah tersimpan lokal — beri tahu user tapi tetap lanjut
                    Snackbar.make(
                        btnKirim,
                        "Tersimpan lokal. Gagal kirim ke server: ${result.message}",
                        Snackbar.LENGTH_LONG
                    ).show()
                    finishWithResult(record)
                }
            }
        }
    }

    private fun setSubmitting(submitting: Boolean) {
        btnKirim.isEnabled          = !submitting
        progressKirim.visibility    = if (submitting) View.VISIBLE else View.GONE
    }

    private fun finishWithResult(record: AttendanceRecord) {
        setResult(RESULT_OK, Intent().apply {
            putExtra(RESULT_JENIS,       record.jenis)
            putExtra(RESULT_WAKTU,       record.timestamp)
            putExtra(RESULT_FOTO_LOKASI, record.fotoLokasiUri)
            putExtra(RESULT_FOTO_WAJAH,  record.fotoWajahUri)
            putExtra(RESULT_LAT,         record.latitude)
            putExtra(RESULT_LNG,         record.longitude)
        })
        finish()
    }

    // ── Izin ─────────────────────────────────────────────────────────────────
    private fun hasPermission(permission: String) =
        ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED

    private fun requestPermissions(vararg permissions: String, onGranted: () -> Unit) {
        val missing = permissions.filterNot { hasPermission(it) }
        if (missing.isEmpty()) onGranted()
        else { pendingAction = onGranted; permissionLauncher.launch(missing.toTypedArray()) }
    }

    private class FrontCameraContract : ActivityResultContracts.TakePicture() {
        override fun createIntent(context: Context, input: Uri): Intent =
            super.createIntent(context, input).apply {
                putExtra("android.intent.extras.CAMERA_FACING",    1)
                putExtra("android.intent.extras.LENS_FACING_FRONT", 1)
                putExtra("android.intent.extra.USE_FRONT_CAMERA",   true)
            }
    }

    companion object {
        const val EXTRA_OPERATOR_NAME = "extra_operator_name"
        const val EXTRA_JENIS         = "extra_jenis"
        const val RESULT_JENIS        = "result_jenis"
        const val RESULT_WAKTU        = "result_waktu"
        const val RESULT_FOTO_LOKASI  = "result_foto_lokasi"
        const val RESULT_FOTO_WAJAH   = "result_foto_wajah"
        const val RESULT_LAT          = "result_lat"
        const val RESULT_LNG          = "result_lng"
    }
}
