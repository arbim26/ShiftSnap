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
<<<<<<< HEAD
import android.view.View
=======
import android.os.Looper
import android.view.View
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
>>>>>>> 9641a8c0e43a732261b9fb9bd3396f8b56c0f3b8
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
<<<<<<< HEAD
import androidx.lifecycle.lifecycleScope
import com.example.shiftsnap.model.AttendanceRecord
import com.example.shiftsnap.model.AttendanceRepository
import com.example.shiftsnap.model.AttendanceResult
=======
import com.example.shiftsnap.model.AttendanceRecord
import com.example.shiftsnap.model.AttendanceRepository
import com.example.shiftsnap.model.ReportRepository
import com.example.shiftsnap.api.fetchHistoryFromBackend
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
>>>>>>> 9641a8c0e43a732261b9fb9bd3396f8b56c0f3b8
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.button.MaterialButtonToggleGroup
import com.google.android.material.chip.Chip
<<<<<<< HEAD
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.launch
=======
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
>>>>>>> 9641a8c0e43a732261b9fb9bd3396f8b56c0f3b8
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
<<<<<<< HEAD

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
=======
import androidx.lifecycle.lifecycleScope
import com.example.shiftsnap.api.ApiClient
import com.example.shiftsnap.api.sendAttendanceToBackend

class AttendanceActivity : AppCompatActivity() {

    // ── Views ───────────────────────────────────────────────
    private lateinit var toolbar: MaterialToolbar
    private lateinit var tvNama: TextView
    private lateinit var tvWaktu: TextView
    private lateinit var tvStatus: TextView
    private lateinit var toggleTipe: MaterialButtonToggleGroup
    private lateinit var btnMasuk: MaterialButton
    private lateinit var tilShift: TextInputLayout
    private lateinit var spinnerShift: AutoCompleteTextView

    private lateinit var layoutLokasiEmpty: View
    private lateinit var imgLokasi: ImageView
    private lateinit var chipLokasi: Chip
    private lateinit var tvLokasiError: TextView
    private lateinit var tvKoordinat: TextView
    private lateinit var btnFotoLokasi: MaterialButton

    private lateinit var layoutWajahEmpty: View
    private lateinit var imgWajah: ImageView
    private lateinit var chipWajah: Chip
    private lateinit var tvWajahError: TextView
    private lateinit var btnFotoWajah: MaterialButton

    private lateinit var cardPekerjaan: View
    private lateinit var tilPekerjaan: TextInputLayout
    private lateinit var etPekerjaan: TextInputEditText
    private lateinit var imgKerja: ImageView
    private lateinit var btnFotoKerja: MaterialButton

    private lateinit var btnKirim: MaterialButton
    private lateinit var mapView: WebView

    // ── State ───────────────────────────────────────────────
    private var lokasiUri: Uri? = null
    private var wajahUri: Uri? = null
    private var kerjaUri: Uri? = null
    private var pendingUri: Uri? = null
    private var currentLocation: Location? = null
    private var pendingAction: (() -> Unit)? = null
    private var updatesActive = false
    private var mapLoaded = false

    private var alamatText: String? = null
    private var lastResolved: Location? = null
    private var resolving = false

    private lateinit var repo: AttendanceRepository
    private lateinit var operatorId: String

    private val fusedClient by lazy { LocationServices.getFusedLocationProviderClient(this) }

    private val locationCallback = object : LocationCallback() {
        override fun onLocationResult(result: LocationResult) {
            result.lastLocation?.let { showLocation(it) }
        }
    }
    private val dateFormat = SimpleDateFormat("EEEE, dd MMM yyyy  HH:mm", Locale("id", "ID"))

    // ── Activity result launchers ───────────────────────────
    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
            if (result.values.all { it }) {
                pendingAction?.invoke()
            } else {
                Toast.makeText(this, "Izin kamera/lokasi diperlukan untuk absensi", Toast.LENGTH_LONG).show()
            }
>>>>>>> 9641a8c0e43a732261b9fb9bd3396f8b56c0f3b8
            pendingAction = null
        }

    private val takeLokasiLauncher =
        registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
<<<<<<< HEAD
            if (success) { lokasiUri = pendingUri; showLokasiPreview() }
=======
            if (success) {
                lokasiUri = pendingUri
                showLokasiPreview()
                currentLocation?.let { resolveAlamat(it, force = true) } ?: fetchLocation()
            }
>>>>>>> 9641a8c0e43a732261b9fb9bd3396f8b56c0f3b8
            pendingUri = null
        }

    private val takeWajahLauncher =
        registerForActivityResult(FrontCameraContract()) { success ->
<<<<<<< HEAD
            if (success) { wajahUri = pendingUri; showWajahPreview() }
=======
            if (success) {
                wajahUri = pendingUri
                showWajahPreview()
            }
>>>>>>> 9641a8c0e43a732261b9fb9bd3396f8b56c0f3b8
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

<<<<<<< HEAD
    // ── Lifecycle ────────────────────────────────────────────────────────────
=======
    // ── Lifecycle ───────────────────────────────────────────
>>>>>>> 9641a8c0e43a732261b9fb9bd3396f8b56c0f3b8
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_attendance)

<<<<<<< HEAD
        repo       = AttendanceRepository(this)
=======
        repo = AttendanceRepository(this)
>>>>>>> 9641a8c0e43a732261b9fb9bd3396f8b56c0f3b8
        operatorId = SessionManager(this).getOperatorId()

        bindViews()
        setupHeader()
        setupListeners()

<<<<<<< HEAD
        if (hasPermission(Manifest.permission.ACCESS_FINE_LOCATION)) fetchLocation()
    }

    private fun bindViews() {
        toolbar         = findViewById(R.id.toolbar)
        tvNama          = findViewById(R.id.tvAbsenNama)
        tvWaktu         = findViewById(R.id.tvAbsenWaktu)
        tvStatus        = findViewById(R.id.tvAbsenStatus)
        toggleJenis     = findViewById(R.id.toggleJenisAbsen)
=======
        syncFromBackend()

        if (repo.todayPulang(operatorId) != null) {
            Toast.makeText(this, "Absensi hari ini sudah selesai", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        ensurePermissions(Manifest.permission.ACCESS_FINE_LOCATION) {
            fetchLocation()
            startLocationUpdates()
        }
    }

    private fun syncFromBackend() {
        fetchHistoryFromBackend(
            apiService = ApiClient.instance,
            operatorId = operatorId,
            scope = lifecycleScope,
            onSuccess = { apiReports, apiAttendance ->
                if (apiAttendance.isNotEmpty()) {
                    repo.syncFromApi(apiAttendance)
                }
                if (apiReports.isNotEmpty()) {
                    ReportRepository.syncFromApi(apiReports)
                }
                if (!isFinishing && !isDestroyed) {
                    if (repo.todayPulang(operatorId) != null) {
                        Toast.makeText(this@AttendanceActivity, "Absensi hari ini sudah selesai", Toast.LENGTH_LONG).show()
                        finish()
                    } else {
                        setupHeader()
                    }
                }
            }
        )
    }

    override fun onResume() {
        super.onResume()
        startLocationUpdates()
    }

    override fun onPause() {
        stopLocationUpdates()
        super.onPause()
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun bindViews() {
        toolbar          = findViewById(R.id.toolbar)
        tvNama           = findViewById(R.id.tvAbsenNama)
        tvWaktu          = findViewById(R.id.tvAbsenWaktu)
        tvStatus         = findViewById(R.id.tvAbsenStatus)
        toggleTipe       = findViewById(R.id.toggleTipeAbsen)
        btnMasuk         = findViewById(R.id.btnAbsenMasuk)
        tilShift         = findViewById(R.id.tilShiftAbsen)
        spinnerShift     = findViewById(R.id.spinnerShiftAbsen)
>>>>>>> 9641a8c0e43a732261b9fb9bd3396f8b56c0f3b8

        layoutLokasiEmpty = findViewById(R.id.layoutLokasiEmpty)
        imgLokasi         = findViewById(R.id.imgFotoLokasi)
        chipLokasi        = findViewById(R.id.chipLokasiAttached)
        tvLokasiError     = findViewById(R.id.tvLokasiError)
        tvKoordinat       = findViewById(R.id.tvKoordinat)
        btnFotoLokasi     = findViewById(R.id.btnAmbilFotoLokasi)

<<<<<<< HEAD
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
=======
        layoutWajahEmpty = findViewById(R.id.layoutWajahEmpty)
        imgWajah         = findViewById(R.id.imgFotoWajah)
        chipWajah        = findViewById(R.id.chipWajahAttached)
        tvWajahError     = findViewById(R.id.tvWajahError)
        btnFotoWajah     = findViewById(R.id.btnAmbilFotoWajah)

        cardPekerjaan = findViewById(R.id.cardPekerjaan)
        tilPekerjaan  = findViewById(R.id.tilPekerjaan)
        etPekerjaan   = findViewById(R.id.etPekerjaan)
        imgKerja      = findViewById(R.id.imgFotoKerja)
        btnFotoKerja  = findViewById(R.id.btnAmbilFotoKerja)

        btnKirim = findViewById(R.id.btnKirimAbsen)

        // Setup WebView sebagai peta
        mapView = findViewById(R.id.mapView)
        mapView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            cacheMode = WebSettings.LOAD_CACHE_ELSE_NETWORK
        }
        mapView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                mapLoaded = true
                // Kalau lokasi sudah tersedia sebelum map selesai load, langsung update
                currentLocation?.let { updateMapLocation(it) }
            }
        }
        mapView.isClickable = false
        mapView.isFocusable = false
        // Load peta kosong dulu (akan di-update saat lokasi tersedia)
        loadMapHtml(-6.2088, 106.8456, 15) // default Jakarta
    }

    // ── Setup ───────────────────────────────────────────────
    private fun setupHeader() {
        toolbar.setNavigationOnClickListener { finish() }
        tvNama.text   = intent.getStringExtra(EXTRA_OPERATOR_NAME) ?: "Operator"
        tvWaktu.text  = dateFormat.format(Date())
        tvStatus.text = "Hari ini → ${repo.statusText(operatorId)}"

        val sudahMasuk = repo.todayMasuk(operatorId) != null
        btnMasuk.isEnabled = !sudahMasuk

        val tipe = intent.getStringExtra(EXTRA_TIPE)
            ?: if (sudahMasuk) AttendanceRecord.PULANG else AttendanceRecord.MASUK
        toggleTipe.check(
            if (tipe == AttendanceRecord.PULANG) R.id.btnAbsenPulang else R.id.btnAbsenMasuk
        )
    }

    private fun setupShiftDropdown() {
        spinnerShift.setAdapter(
            ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, AttendanceRecord.SHIFT_OPTIONS)
        )
        spinnerShift.setOnClickListener { spinnerShift.showDropDown() }
        spinnerShift.setOnItemClickListener { _, _, _, _ -> tilShift.error = null }
    }

    private fun setupListeners() {
        setupShiftDropdown()

        btnFotoLokasi.setOnClickListener {
            ensurePermissions(Manifest.permission.CAMERA, Manifest.permission.ACCESS_FINE_LOCATION) {
                fetchLocation()
                startLocationUpdates()
                launchCamera(prefix = "ABSEN_LOKASI") { uri -> takeLokasiLauncher.launch(uri) }
            }
        }
        btnFotoWajah.setOnClickListener {
            ensurePermissions(Manifest.permission.CAMERA) {
                launchCamera(prefix = "ABSEN_WAJAH") { uri -> takeWajahLauncher.launch(uri) }
            }
        }
        btnFotoKerja.setOnClickListener {
            ensurePermissions(Manifest.permission.CAMERA) {
                launchCamera(prefix = "ABSEN_KERJA") { uri -> takeKerjaLauncher.launch(uri) }
            }
        }

        toggleTipe.addOnButtonCheckedListener { _, _, isChecked ->
            if (isChecked) updateTipeUi()
        }
        updateTipeUi()

        btnKirim.setOnClickListener { submitAttendance() }
    }

    private fun updateTipeUi() {
        val pulang = toggleTipe.checkedButtonId == R.id.btnAbsenPulang
        cardPekerjaan.visibility = if (pulang) View.VISIBLE else View.GONE
        if (pulang) {
            val shiftHariIni = repo.todayShift(operatorId)
            spinnerShift.setText(shiftHariIni ?: "", false)
            tilShift.isEnabled = false
            tilShift.error = null
        } else {
            tilShift.isEnabled = true
        }
        btnKirim.text = if (pulang) "Kirim Absen Pulang" else "Kirim Absen Masuk"
    }

    // ── Kamera ──────────────────────────────────────────────
>>>>>>> 9641a8c0e43a732261b9fb9bd3396f8b56c0f3b8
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

<<<<<<< HEAD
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
=======
    // ── Lokasi GPS ──────────────────────────────────────────
    @SuppressLint("MissingPermission")
    private fun fetchLocation() {
        if (!hasPermission(Manifest.permission.ACCESS_FINE_LOCATION)) return
        if (alamatText == null) tvKoordinat.text = "Mencari lokasi…"
        fusedClient
            .getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, CancellationTokenSource().token)
            .addOnSuccessListener { loc ->
                if (loc != null) showLocation(loc, forceResolve = lokasiUri != null)
                else if (alamatText == null) tvKoordinat.text = "Lokasi tidak tersedia. Aktifkan GPS."
            }
            .addOnFailureListener {
                if (alamatText == null) tvKoordinat.text = "Gagal mendapatkan lokasi"
            }
    }

    private fun showLocation(loc: Location, forceResolve: Boolean = false) {
        currentLocation = loc
        if (alamatText == null) tvKoordinat.text = koordinatText(loc)
        resolveAlamat(loc, force = forceResolve)
        updateMapLocation(loc)
    }

    private fun resolveAlamat(loc: Location, force: Boolean = false) {
        val last = lastResolved
        if (!force && last != null && last.distanceTo(loc) < 50f) {
            alamatText?.let { tvKoordinat.text = "$it\n${koordinatText(loc)}" }
            return
        }
        if (resolving) return
        resolving = true
        if (alamatText == null) tvKoordinat.text = "Mendeteksi alamat…"

        LocationResolver.resolve(this, loc.latitude, loc.longitude) { info ->
            resolving = false
            if (isFinishing || isDestroyed) return@resolve
            lastResolved = loc
            alamatText   = info.alamatTampil
            tvKoordinat.text = "${info.alamatTampil}\n${koordinatText(loc)}"
        }
    }

    private fun koordinatText(loc: Location) = String.format(
        Locale.US, "%.6f, %.6f  (±%d m)",
        loc.latitude, loc.longitude, loc.accuracy.toInt()
    )

    // ── Peta WebView ────────────────────────────────────────
    private fun loadMapHtml(lat: Double, lng: Double, zoom: Int) {
        val html = """
            <!DOCTYPE html>
            <html>
            <head>
              <meta name="viewport" content="width=device-width, initial-scale=1.0">
              <link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css"/>
              <script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"></script>
              <style>
                * { margin:0; padding:0; }
                #map { width:100%; height:100vh; }
              </style>
            </head>
            <body>
              <div id="map"></div>
              <script>
                var map = L.map('map', { zoomControl:false, attributionControl:false })
                          .setView([$lat, $lng], $zoom);
                L.tileLayer('https://{s}.tile.openstreetmap.de/tiles/osmde/{z}/{x}/{y}.png', {
                    maxZoom: 19
                }).addTo(map);
                var marker = L.marker([$lat, $lng]).addTo(map);

                function updateLocation(lat, lng) {
                  map.setView([lat, lng], $zoom);
                  marker.setLatLng([lat, lng]);
                }
              </script>
            </body>
            </html>
        """.trimIndent()
        mapView.loadDataWithBaseURL("https://openstreetmap.org", html, "text/html", "UTF-8", null)
    }

    private fun updateMapLocation(loc: Location) {
        if (!mapLoaded) {
            // Map belum siap, load ulang dengan koordinat baru
            loadMapHtml(loc.latitude, loc.longitude, 17)
            return
        }
        // Map sudah siap, cukup panggil JS function
        mapView.evaluateJavascript(
            "updateLocation(${loc.latitude}, ${loc.longitude});", null
        )
    }

    @SuppressLint("MissingPermission")
    private fun startLocationUpdates() {
        if (updatesActive) return
        if (!hasPermission(Manifest.permission.ACCESS_FINE_LOCATION)) return
        val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 3000L)
            .setMinUpdateIntervalMillis(2000L)
            .build()
        fusedClient.requestLocationUpdates(request, locationCallback, Looper.getMainLooper())
        updatesActive = true
    }

    private fun stopLocationUpdates() {
        if (!updatesActive) return
        fusedClient.removeLocationUpdates(locationCallback)
        updatesActive = false
    }

    // ── Validasi & kirim ────────────────────────────────────
    private fun submitAttendance() {
        var valid = true

        if (lokasiUri == null) { tvLokasiError.visibility = View.VISIBLE; valid = false }
        if (wajahUri == null)  { tvWajahError.visibility  = View.VISIBLE; valid = false }

        val shiftDipilih = spinnerShift.text?.toString()?.trim().orEmpty()
        val isMasuk = toggleTipe.checkedButtonId == R.id.btnAbsenMasuk
        if (isMasuk && shiftDipilih.isEmpty()) {
            tilShift.error = "Pilih shift terlebih dahulu"
            valid = false
        }
        if (currentLocation == null) {
            Toast.makeText(this, "Lokasi GPS belum didapat. Tunggu sebentar atau aktifkan GPS.", Toast.LENGTH_LONG).show()
            fetchLocation()
            valid = false
        }
        if (!valid) return

        val tipe = if (toggleTipe.checkedButtonId == R.id.btnAbsenMasuk)
            AttendanceRecord.MASUK else AttendanceRecord.PULANG
        val loc = currentLocation!!

        if (tipe == AttendanceRecord.MASUK && repo.todayMasuk(operatorId) != null) {
            Toast.makeText(this, "Kamu sudah absen masuk hari ini", Toast.LENGTH_LONG).show()
            return
        }
        if (tipe == AttendanceRecord.PULANG) {
            if (repo.todayMasuk(operatorId) == null) {
                Toast.makeText(this, "Absen masuk dulu sebelum absen pulang", Toast.LENGTH_LONG).show()
                return
            }
            if (repo.todayPulang(operatorId) != null) {
                Toast.makeText(this, "Kamu sudah absen pulang hari ini", Toast.LENGTH_LONG).show()
                return
>>>>>>> 9641a8c0e43a732261b9fb9bd3396f8b56c0f3b8
            }
        }

        var pekerjaan: String? = null
<<<<<<< HEAD
        if (jenis == AttendanceRecord.PULANG) {
            pekerjaan = etPekerjaan.text?.toString()?.trim().orEmpty()
            if (pekerjaan.isEmpty()) {
                tilPekerjaan.error = "Isi dulu pekerjaan yang dikerjakan hari ini"
                tilPekerjaan.requestFocus(); return
=======
        if (tipe == AttendanceRecord.PULANG) {
            pekerjaan = etPekerjaan.text?.toString()?.trim().orEmpty()
            if (pekerjaan.isEmpty()) {
                tilPekerjaan.error = "Isi dulu pekerjaan yang dikerjakan hari ini"
                tilPekerjaan.requestFocus()
                return
>>>>>>> 9641a8c0e43a732261b9fb9bd3396f8b56c0f3b8
            }
            tilPekerjaan.error = null
        }

<<<<<<< HEAD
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
=======
        val record = AttendanceRecord(
            operatorId    = operatorId,
            tipe          = tipe,
            latitude      = loc.latitude,
            longitude     = loc.longitude,
            fotoLokasiUri = lokasiUri.toString(),
            fotoWajahUri  = wajahUri.toString(),
            laporanKerja  = pekerjaan,
            fotoKerjaUri  = kerjaUri?.toString(),
            shift         = if (tipe == AttendanceRecord.MASUK) shiftDipilih else null
        )
        repo.add(record)

        sendAttendanceToBackend(
            apiService = ApiClient.instance,
            record     = record,
            scope      = lifecycleScope,
            onSuccess  = { Toast.makeText(this, "Absensi tersimpan ke server ✓", Toast.LENGTH_SHORT).show() },
            onError    = { Toast.makeText(this, "Absensi tersimpan lokal (offline)", Toast.LENGTH_SHORT).show() }
        )

        setResult(RESULT_OK, Intent().apply {
            putExtra(RESULT_TIPE,        record.tipe)
>>>>>>> 9641a8c0e43a732261b9fb9bd3396f8b56c0f3b8
            putExtra(RESULT_WAKTU,       record.timestamp)
            putExtra(RESULT_FOTO_LOKASI, record.fotoLokasiUri)
            putExtra(RESULT_FOTO_WAJAH,  record.fotoWajahUri)
            putExtra(RESULT_LAT,         record.latitude)
            putExtra(RESULT_LNG,         record.longitude)
        })
<<<<<<< HEAD
        finish()
    }

    // ── Izin ─────────────────────────────────────────────────────────────────
    private fun hasPermission(permission: String) =
        ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED

    private fun requestPermissions(vararg permissions: String, onGranted: () -> Unit) {
        val missing = permissions.filterNot { hasPermission(it) }
        if (missing.isEmpty()) onGranted()
        else { pendingAction = onGranted; permissionLauncher.launch(missing.toTypedArray()) }
=======

        val label = if (tipe == AttendanceRecord.MASUK) "masuk" else "pulang"
        Toast.makeText(this, "Absen $label berhasil disimpan", Toast.LENGTH_SHORT).show()
        finish()


    }


    // ── Izin ────────────────────────────────────────────────
    private fun hasPermission(permission: String) =
        ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED

    private fun ensurePermissions(vararg permissions: String, onGranted: () -> Unit) {
        val missing = permissions.filterNot { hasPermission(it) }
        if (missing.isEmpty()) onGranted()
        else {
            pendingAction = onGranted
            permissionLauncher.launch(missing.toTypedArray())
        }
>>>>>>> 9641a8c0e43a732261b9fb9bd3396f8b56c0f3b8
    }

    private class FrontCameraContract : ActivityResultContracts.TakePicture() {
        override fun createIntent(context: Context, input: Uri): Intent =
            super.createIntent(context, input).apply {
<<<<<<< HEAD
                putExtra("android.intent.extras.CAMERA_FACING",    1)
                putExtra("android.intent.extras.LENS_FACING_FRONT", 1)
                putExtra("android.intent.extra.USE_FRONT_CAMERA",   true)
=======
                putExtra("android.intent.extras.CAMERA_FACING", 1)
                putExtra("android.intent.extras.LENS_FACING_FRONT", 1)
                putExtra("android.intent.extra.USE_FRONT_CAMERA", true)
>>>>>>> 9641a8c0e43a732261b9fb9bd3396f8b56c0f3b8
            }
    }

    companion object {
        const val EXTRA_OPERATOR_NAME = "extra_operator_name"
<<<<<<< HEAD
        const val EXTRA_JENIS         = "extra_jenis"
        const val RESULT_JENIS        = "result_jenis"
=======
        const val EXTRA_TIPE          = "extra_tipe"
        const val RESULT_TIPE         = "result_tipe"
>>>>>>> 9641a8c0e43a732261b9fb9bd3396f8b56c0f3b8
        const val RESULT_WAKTU        = "result_waktu"
        const val RESULT_FOTO_LOKASI  = "result_foto_lokasi"
        const val RESULT_FOTO_WAJAH   = "result_foto_wajah"
        const val RESULT_LAT          = "result_lat"
        const val RESULT_LNG          = "result_lng"
    }
<<<<<<< HEAD
}
=======
}
>>>>>>> 9641a8c0e43a732261b9fb9bd3396f8b56c0f3b8
