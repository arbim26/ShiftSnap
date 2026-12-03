package com.example.shiftsnap.api

<<<<<<< HEAD
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

// ═══════════════════════════════════════════════════════════════════════════════
// ApiService.kt  –  Retrofit interface (sinkron dengan routes/api.php GSM)
//
// Semua endpoint wajib auth menggunakan middleware("auth:api") di backend.
// Token dikirim otomatis lewat interceptor di ApiClient.kt.
//
// PERUBAHAN dari versi sebelumnya:
//   • Endpoint reports (placeholder) digantikan oleh endpoint GSM yang nyata.
//   • Ditambah seluruh grup auth (/api/auth/*) dan absensi (/api/absensi).
// ═══════════════════════════════════════════════════════════════════════════════

=======
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

>>>>>>> 9641a8c0e43a732261b9fb9bd3396f8b56c0f3b8
interface ApiService {

    // ── Auth ──────────────────────────────────────────────────────────────────

<<<<<<< HEAD
    /**
     * POST /api/auth/login
     * Login menggunakan Id_Pegawai + password.
     * Tidak butuh token (endpoint publik).
     */
    @POST("auth/login")
    suspend fun login(
        @Body body: LoginRequest
    ): Response<LoginResponse>

    /**
     * POST /api/auth/logout
     * Invalidate token aktif. Butuh header Authorization.
     */
    @POST("auth/logout")
    suspend fun logout(): Response<MessageResponse>

    /**
     * POST /api/auth/refresh
     * Perbarui token sebelum kadaluarsa. Butuh header Authorization.
     */
    @POST("auth/refresh")
    suspend fun refresh(): Response<RefreshResponse>

    /**
     * GET /api/auth/me
     * Ambil data pegawai yang sedang login.
     */
    @GET("auth/me")
    suspend fun me(): Response<MeResponse>

    // ── Absensi ───────────────────────────────────────────────────────────────

    /**
     * GET /api/absensi
     * Riwayat absensi milik pegawai yang sedang login.
     *
     * @param tipe     Filter opsional: "masuk" atau "pulang"
     * @param perPage  Jumlah item per halaman (default backend: 15)
     */
    @GET("absensi")
    suspend fun getAbsensi(
        @Query("tipe")     tipe:    String? = null,
        @Query("per_page") perPage: Int     = 15
    ): Response<AbsensiListResponse>

    /**
     * GET /api/absensi/{id}
     * Ambil satu record absensi berdasarkan ID.
     */
    @GET("absensi/{id}")
    suspend fun getAbsensiById(
        @Path("id") id: Long
    ): Response<AbsensiItemResponse>

    /**
     * POST /api/absensi
     * Check-in (masuk) atau check-out (pulang).
     *
     * Dikirim sebagai multipart/form-data karena ada upload foto (opsional).
     * Field yang diterima backend:
     *   - tipe       (required): "masuk" | "pulang"
     *   - latitude   (required): numeric
     *   - longitude  (required): numeric
     *   - keterangan (optional): string max 500
     *   - foto       (optional): image jpg/jpeg/png/webp max 5MB
     */
    @Multipart
    @POST("absensi")
    suspend fun postAbsensi(
        @Part("tipe")        tipe:        RequestBody,
        @Part("latitude")    latitude:    RequestBody,
        @Part("longitude")   longitude:   RequestBody,
        @Part("keterangan")  keterangan:  RequestBody? = null,
        @Part             foto:        MultipartBody.Part? = null
    ): Response<AbsensiItemResponse>
}
=======
    @POST("auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<LoginResponse>

    @POST("auth/logout")
    suspend fun logout(): Response<BaseResponse>

    @GET("auth/me")
    suspend fun me(): Response<MeResponse>

    // ── Laporan ───────────────────────────────────────────────────────────────

    @POST("reports")
    suspend fun submitReport(
        @Body report: MachineReportRequest
    ): Response<MachineReportResponse>

    @GET("reports")
    suspend fun getReports(
        @Query("operator_id") operatorId: String,
        @Query("page")        page:       Int = 1,
        @Query("limit")       limit:      Int = 20
    ): Response<ReportListResponse>

    @GET("reports/{id}")
    suspend fun getReportById(
        @Path("id") reportId: String
    ): Response<MachineReportResponse>

    // ── Absensi ───────────────────────────────────────────────────────────────

    @POST("attendance")
    suspend fun submitAttendance(
        @Body request: AttendanceRequest
    ): Response<AttendanceResponse>

    @GET("attendance")
    suspend fun getAttendance(
        @Query("operator_id") operatorId: String
    ): Response<AttendanceListResponse>
}
>>>>>>> 9641a8c0e43a732261b9fb9bd3396f8b56c0f3b8
