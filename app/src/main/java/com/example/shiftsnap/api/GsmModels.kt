package com.example.shiftsnap.api

import com.google.gson.annotations.SerializedName

// ═══════════════════════════════════════════════════════════════════════════════
// GsmModels.kt  –  DTO yang persis mengikuti kontrak JSON backend GSM (Laravel)
//
// Auth:
//   POST /api/auth/login         →  LoginRequest   /  LoginResponse
//   POST /api/auth/logout        →  (body kosong)  /  MessageResponse
//   POST /api/auth/refresh       →  (body kosong)  /  RefreshResponse
//   GET  /api/auth/me            →  –              /  MeResponse
//
// Absensi:
//   GET  /api/absensi            →  –              /  AbsensiListResponse
//   GET  /api/absensi/{id}       →  –              /  AbsensiItemResponse
//   POST /api/absensi (multipart)→  AbsensiRequest /  AbsensiItemResponse
// ═══════════════════════════════════════════════════════════════════════════════

// ── Auth ─────────────────────────────────────────────────────────────────────

data class LoginRequest(
    @SerializedName("Id_Pegawai") val idPegawai: String,
    @SerializedName("password")   val password:  String
)

data class LoginResponse(
    @SerializedName("status")        val status:      String,   // "success" | "error"
    @SerializedName("message")       val message:     String?,
    @SerializedName("access_token")  val accessToken: String?,
    @SerializedName("token_type")    val tokenType:   String?,
    @SerializedName("expires_in")    val expiresIn:   Long?,
    @SerializedName("pegawai")       val pegawai:     PegawaiDto?
)

data class RefreshResponse(
    @SerializedName("status")        val status:      String,
    @SerializedName("access_token")  val accessToken: String?,
    @SerializedName("token_type")    val tokenType:   String?,
    @SerializedName("expires_in")    val expiresIn:   Long?,
    @SerializedName("message")       val message:     String?
)

data class MeResponse(
    @SerializedName("status")  val status:  String,
    @SerializedName("pegawai") val pegawai: PegawaiDto?
)

data class MessageResponse(
    @SerializedName("status")  val status:  String,
    @SerializedName("message") val message: String?
)

// ── Shared sub-DTO ───────────────────────────────────────────────────────────

data class PegawaiDto(
    @SerializedName("Id_Pegawai")   val idPegawai:   String,
    @SerializedName("Nama_Pegawai") val namaPegawai: String,
    @SerializedName("Jabatan")      val jabatan:     String
)

// ── Absensi ──────────────────────────────────────────────────────────────────

/**
 * Satu record absensi dari respons server.
 * Field ini persis sesuai output [formatAbsensi()] di AbsensiController.php:
 *   id, Id_Pegawai, tipe, waktu (ISO-8601), foto_url, latitude, longitude,
 *   keterangan, created_at.
 */
data class AbsensiDto(
    @SerializedName("id")          val id:          Long,
    @SerializedName("Id_Pegawai")  val idPegawai:   String,
    @SerializedName("tipe")        val tipe:        String,   // "masuk" | "pulang"
    @SerializedName("waktu")       val waktu:       String?,  // ISO-8601
    @SerializedName("foto_url")    val fotoUrl:     String?,
    @SerializedName("latitude")    val latitude:    Double,
    @SerializedName("longitude")   val longitude:   Double,
    @SerializedName("keterangan")  val keterangan:  String?,
    @SerializedName("created_at")  val createdAt:   String?
)

/** Wrapper untuk GET /api/absensi (dengan paginasi Laravel) */
data class AbsensiListResponse(
    @SerializedName("status") val status: String,
    @SerializedName("data")   val data:   AbsensiPage?
)

/** Subset field paginasi Laravel yang kita butuhkan */
data class AbsensiPage(
    @SerializedName("data")          val items:       List<AbsensiDto>,
    @SerializedName("current_page")  val currentPage: Int,
    @SerializedName("last_page")     val lastPage:    Int,
    @SerializedName("total")         val total:       Int
)

/** Wrapper untuk GET /api/absensi/{id} dan POST /api/absensi */
data class AbsensiItemResponse(
    @SerializedName("status")  val status:  String,
    @SerializedName("message") val message: String?,
    @SerializedName("data")    val data:    AbsensiDto?
)
