package com.example.shiftsnap.api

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

interface ApiService {

    // ── Auth GSM ─────────────────────────────────────────────────────────────

    @POST("auth/login")
    suspend fun login(
        @Body body: LoginRequest
    ): Response<LoginResponse>

    @POST("auth/logout")
    suspend fun logout(): Response<MessageResponse>

    @POST("auth/refresh")
    suspend fun refresh(): Response<RefreshResponse>

    @GET("auth/me")
    suspend fun me(): Response<MeResponse>

    // ── Absensi GSM ──────────────────────────────────────────────────────────

    @GET("absensi")
    suspend fun getAbsensi(
        @Query("tipe")     tipe:    String? = null,
        @Query("per_page") perPage: Int     = 15
    ): Response<AbsensiListResponse>

    @GET("absensi/{id}")
    suspend fun getAbsensiById(
        @Path("id") id: Long
    ): Response<AbsensiItemResponse>

    @Multipart
    @POST("absensi")
    suspend fun postAbsensi(
        @Part("tipe")        tipe:        RequestBody,
        @Part("latitude")    latitude:    RequestBody,
        @Part("longitude")   longitude:   RequestBody,
        @Part("keterangan")  keterangan:  RequestBody? = null,
        @Part             foto:        MultipartBody.Part? = null
    ): Response<AbsensiItemResponse>

    // ── Laporan Mesin ────────────────────────────────────────────────────────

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
}
