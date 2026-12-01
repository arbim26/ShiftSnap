package com.example.shiftsnap.api

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    // ── Auth ──────────────────────────────────────────────────────────────────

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