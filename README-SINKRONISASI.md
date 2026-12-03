# Sinkronisasi API: gesang_sukses_makmur ↔ ShiftSnap

## Ringkasan Perubahan

Sebelumnya ShiftSnap menggunakan **dummy credentials lokal** dan **tidak ada koneksi ke backend**.  
Setelah sinkronisasi ini, seluruh auth dan absensi ShiftSnap memanggil API backend Laravel (GSM) secara nyata.

---

## File yang Diubah / Ditambah di ShiftSnap

| File | Status | Keterangan |
|------|--------|------------|
| `api/ApiClient.kt` | **Diubah** | BASE_URL → GSM backend; interceptor otomatis sisipkan JWT token |
| `api/ApiService.kt` | **Diubah total** | Endpoint reports diganti endpoint GSM nyata (auth + absensi) |
| `api/GsmModels.kt` | **Baru** | DTO yang persis mengikuti JSON kontrak backend GSM |
| `SessionManager.kt` | **Diubah** | Simpan JWT token + Nama + Jabatan; hapus DUMMY_USERS |
| `LoginActivity.kt` | **Diubah** | Panggil `POST /api/auth/login`; hapus validasi dummy |
| `MainActivity.kt` | **Diubah** | Init ApiClient; tampilkan Nama_Pegawai; logout via API |
| `model/AttendanceRepository.kt` | **Diubah** | Tambah `submitAbsensi()` → `POST /api/absensi`; `fetchAbsensi()` → `GET /api/absensi` |
| `AttendanceActivity.kt` | **Diubah** | Setelah simpan lokal, langsung kirim ke API; progress indicator |

---

## Pemetaan Endpoint (GSM ↔ ShiftSnap)

```
Backend GSM (Laravel)                    ShiftSnap (Android / Kotlin)
─────────────────────────────────────    ────────────────────────────────────────
POST /api/auth/login              ←────  LoginActivity.attemptLogin()
POST /api/auth/logout             ←────  MainActivity.performLogout()
POST /api/auth/refresh            ←────  (tersedia, dipanggil bila perlu)
GET  /api/auth/me                 ←────  (tersedia, bisa dipakai di profil)

POST /api/absensi (multipart)     ←────  AttendanceRepository.submitAbsensi()
GET  /api/absensi                 ←────  AttendanceRepository.fetchAbsensi()
GET  /api/absensi/{id}            ←────  ApiService.getAbsensiById()
```

---

## Skema Data yang Disinkronkan

### Login
```
Android kirim:                        Backend terima:
{                                     Id_Pegawai (required)
  "Id_Pegawai": "P001",               password   (required)
  "password":   "secret"
}

Backend balas:
{
  "status": "success",
  "access_token": "eyJ...",
  "expires_in": 3600,
  "pegawai": {
    "Id_Pegawai":   "P001",           → SessionManager.getOperatorId()
    "Nama_Pegawai": "Budi Santoso",   → SessionManager.getOperatorNama()
    "Jabatan":      "Staf"            → SessionManager.getJabatan()
  }
}
```

### Kirim Absensi
```
Android kirim (multipart/form-data):  Backend terima (validation):
  tipe       = "masuk" | "pulang"     required, enum
  latitude   = -6.200000              required, numeric
  longitude  = 106.816666             required, numeric
  keterangan = "..."                  nullable, max:500
  foto       = <file jpg/png/webp>    nullable, image, max:5MB

Backend balas:
{
  "status": "success",
  "data": {
    "id":          1,
    "Id_Pegawai":  "P001",
    "tipe":        "masuk",
    "waktu":       "2026-11-15T08:00:00+07:00",
    "foto_url":    "https://gsm.example.com/storage/absensi/xxx.jpg",
    "latitude":    -6.2,
    "longitude":   106.816,
    "keterangan":  null,
    "created_at":  "2026-11-15T08:00:00+07:00"
  }
}
```

---

## Cara Pakai

### 1. Setel BASE_URL di `ApiClient.kt`

```kotlin
// Emulator Android (server di localhost):
const val BASE_URL = "http://10.0.2.2/gsm/public/api/"

// Device fisik (server di LAN):
const val BASE_URL = "http://192.168.1.xxx/gsm/public/api/"

// Production / ngrok:
const val BASE_URL = "https://xxxx.ngrok-free.app/api/"
```

### 2. Tambahkan `usesCleartextTraffic` jika pakai HTTP (development)

Di `AndroidManifest.xml` → tag `<application>`:
```xml
android:usesCleartextTraffic="true"
```
Atau buat `res/xml/network_security_config.xml` dan referensikan di manifest.

### 3. Tambah View di Layout

**`activity_login.xml`** — tambah setelah `btnLogin`:
```xml
<ProgressBar
    android:id="@+id/progressLogin"
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:layout_marginTop="12dp"
    android:visibility="gone"
    style="?attr/progressBarStyle" />
```
Hapus juga TextView hint "Demo: ID = OPR001 ..." karena sudah tidak relevan.

**`activity_attendance.xml`** — tambah setelah `btnKirimAbsen`:
```xml
<ProgressBar
    android:id="@+id/progressKirimAbsen"
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:layout_marginTop="8dp"
    android:visibility="gone"
    style="?attr/progressBarStyle" />
```

### 4. Init ApiClient di Application class (opsional tapi direkomendasikan)

Buat `ShiftSnapApp.kt`:
```kotlin
class ShiftSnapApp : Application() {
    override fun onCreate() {
        super.onCreate()
        ApiClient.init(SessionManager(this))
    }
}
```
Daftarkan di `AndroidManifest.xml`:
```xml
android:name=".ShiftSnapApp"
```
Ini memastikan interceptor token aktif sejak awal, bukan hanya saat MainActivity/LoginActivity dibuka.

---

## Tidak Ada Perubahan di Backend GSM

Backend Laravel **tidak perlu diubah sama sekali** — `routes/api.php`, semua controller, dan model sudah sesuai.

---

## Alur Kerja Lengkap Setelah Sinkronisasi

```
[ShiftSnap]                          [GSM Backend]
     │                                     │
     │── POST /api/auth/login ────────────►│ validasi Id_Pegawai + password
     │◄─ { access_token, pegawai } ────────│ cek jabatan (Staf/Staf IT/Pengemudi)
     │                                     │
     │   SessionManager.saveLogin()        │
     │   (simpan token + nama + jabatan)   │
     │                                     │
     │── POST /api/absensi (multipart) ───►│ simpan ke tabel absensis
     │   Authorization: Bearer <token>      │ upload foto ke storage/app/public/absensi
     │◄─ { status, data: AbsensiDto } ─────│
     │                                     │
     │── POST /api/auth/logout ───────────►│ invalidate token JWT
     │   SessionManager.logout()           │
     │◄─ { status: "success" } ────────────│
```
