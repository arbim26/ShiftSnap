package com.example.shiftsnap.api

import com.example.shiftsnap.SessionManager
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

// ═══════════════════════════════════════════════════════════════════════════════
// ApiClient.kt  –  Singleton Retrofit client
//
// PERUBAHAN (sinkronisasi GSM ↔ ShiftSnap):
//   • BASE_URL sekarang mengarah ke backend Laravel (gesang_sukses_makmur).
//     Ubah ke URL server production / ngrok kamu sebelum build.
//   • Interceptor secara otomatis menyisipkan header "Authorization: Bearer <token>"
//     yang diambil dari SessionManager (token disimpan saat login berhasil).
// ═══════════════════════════════════════════════════════════════════════════════

object ApiClient {

    /**
     * Base URL backend gesang_sukses_makmur (Laravel).
     * Pastikan diakhiri dengan "/" dan sesuaikan saat production / pakai ngrok.
     *
     * Contoh development (emulator):  "http://10.0.2.2/gsm/public/api/"
     * Contoh development (device):    "http://192.168.1.x/gsm/public/api/"
     * Contoh production:              "https://gsm.example.com/api/"
     */
    const val BASE_URL = "http://10.0.2.2/gsm/public/api/"

    // ── SessionManager (lazy – diisi lewat init()) ──────────────────────────
    private var sessionManager: SessionManager? = null

    /**
     * Harus dipanggil sekali di Application.onCreate() atau MainActivity.onCreate():
     *   ApiClient.init(this)
     */
    fun init(sm: SessionManager) {
        sessionManager = sm
    }

    // ── Logging ──────────────────────────────────────────────────────────────

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY   // ubah ke NONE di production
    }

    // ── OkHttp ───────────────────────────────────────────────────────────────

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            // Sisipkan JWT token dari SessionManager pada setiap request
            .addInterceptor { chain ->
                val token = sessionManager?.getToken()
                val req = chain.request().newBuilder()
                    .addHeader("Accept", "application/json")
                    .apply {
                        if (!token.isNullOrBlank()) {
                            addHeader("Authorization", "Bearer $token")
                        }
                    }
                    .build()
                chain.proceed(req)
            }
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)   // lebih lama untuk upload foto
            .build()
    }

    // ── Retrofit ─────────────────────────────────────────────────────────────

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val apiService: ApiService by lazy {
        retrofit.create(ApiService::class.java)
    }
}
