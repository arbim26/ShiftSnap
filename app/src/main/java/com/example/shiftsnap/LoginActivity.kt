package com.example.shiftsnap

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.lifecycle.lifecycleScope
import com.example.shiftsnap.api.ApiClient
import com.example.shiftsnap.api.LoginRequest
import com.example.shiftsnap.databinding.ActivityLoginBinding
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

// ═══════════════════════════════════════════════════════════════════════════════
// LoginActivity.kt
//
// PERUBAHAN (sinkronisasi GSM ↔ ShiftSnap):
//   • Autentikasi kini dilakukan lewat POST /api/auth/login ke backend GSM.
//   • Field login berubah dari "ID Operator" ke "ID Pegawai" (sesuai GSM).
//   • JWT token + data pegawai disimpan ke SessionManager setelah login sukses.
//   • DUMMY_USERS dihapus seluruhnya.
// ═══════════════════════════════════════════════════════════════════════════════

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var session: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        session = SessionManager(this)
        ApiClient.init(session)   // pastikan interceptor punya referensi SessionManager

        AppCompatDelegate.setDefaultNightMode(
            if (session.isDarkMode()) AppCompatDelegate.MODE_NIGHT_YES
            else AppCompatDelegate.MODE_NIGHT_NO
        )

        if (session.isLoggedIn()) { goToMain(); return }

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupUi()
    }

    private fun setupUi() {
        binding.etPassword.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) { attemptLogin(); true } else false
        }
        binding.btnLogin.setOnClickListener { attemptLogin() }
    }

    private fun attemptLogin() {
        val id   = binding.etOperatorId.text?.toString()?.trim() ?: ""
        val pass = binding.etPassword.text?.toString() ?: ""

        binding.tilOperatorId.error = null
        binding.tilPassword.error   = null

        if (id.isEmpty())   { binding.tilOperatorId.error = "ID Pegawai wajib diisi"; return }
        if (pass.isEmpty()) { binding.tilPassword.error   = "Password wajib diisi";   return }

        setLoading(true)

        lifecycleScope.launch {
            try {
                val response = ApiClient.apiService.login(LoginRequest(id, pass))

                if (response.isSuccessful) {
                    val body = response.body()
                    if (body?.status == "success" && body.accessToken != null && body.pegawai != null) {
                        session.saveLogin(
                            idPegawai = body.pegawai.idPegawai,
                            nama      = body.pegawai.namaPegawai,
                            jabatan   = body.pegawai.jabatan,
                            token     = body.accessToken,
                            expiresIn = body.expiresIn ?: 3600L
                        )
                        goToMain()
                    } else {
                        showError(body?.message ?: "Login gagal")
                    }
                } else {
                    // 401 → credentials salah, 403 → jabatan tidak diizinkan
                    val errorMsg = when (response.code()) {
                        401  -> "ID Pegawai atau password salah."
                        403  -> "Akun ini tidak memiliki akses ke aplikasi mobile."
                        else -> "Server error (${response.code()})"
                    }
                    showError(errorMsg)
                }
            } catch (e: Exception) {
                showError("Tidak dapat terhubung ke server. Periksa koneksi internet.")
            } finally {
                setLoading(false)
            }
        }
    }

    private fun setLoading(loading: Boolean) {
        binding.btnLogin.isEnabled  = !loading
        binding.progressLogin.visibility = if (loading) View.VISIBLE else View.GONE
    }

    private fun showError(message: String) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG).show()
    }

    private fun goToMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
