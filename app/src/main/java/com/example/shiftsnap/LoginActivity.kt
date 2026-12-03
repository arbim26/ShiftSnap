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

<<<<<<< HEAD
// ═══════════════════════════════════════════════════════════════════════════════
// LoginActivity.kt
//
// PERUBAHAN (sinkronisasi GSM ↔ ShiftSnap):
//   • Autentikasi kini dilakukan lewat POST /api/auth/login ke backend GSM.
//   • Field login berubah dari "ID Operator" ke "ID Pegawai" (sesuai GSM).
//   • JWT token + data pegawai disimpan ke SessionManager setelah login sukses.
//   • DUMMY_USERS dihapus seluruhnya.
// ═══════════════════════════════════════════════════════════════════════════════

=======
>>>>>>> 9641a8c0e43a732261b9fb9bd3396f8b56c0f3b8
class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var session: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        session = SessionManager(this)
<<<<<<< HEAD
        ApiClient.init(session)   // pastikan interceptor punya referensi SessionManager
=======
>>>>>>> 9641a8c0e43a732261b9fb9bd3396f8b56c0f3b8

        AppCompatDelegate.setDefaultNightMode(
            if (session.isDarkMode()) AppCompatDelegate.MODE_NIGHT_YES
            else AppCompatDelegate.MODE_NIGHT_NO
        )

<<<<<<< HEAD
        if (session.isLoggedIn()) { goToMain(); return }
=======
        if (session.isLoggedIn()) {
            goToMain()
            return
        }
>>>>>>> 9641a8c0e43a732261b9fb9bd3396f8b56c0f3b8

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupUi()
    }

    private fun setupUi() {
        binding.etPassword.setOnEditorActionListener { _, actionId, _ ->
<<<<<<< HEAD
            if (actionId == EditorInfo.IME_ACTION_DONE) { attemptLogin(); true } else false
        }
=======
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                attemptLogin()
                true
            } else false
        }

>>>>>>> 9641a8c0e43a732261b9fb9bd3396f8b56c0f3b8
        binding.btnLogin.setOnClickListener { attemptLogin() }
    }

    private fun attemptLogin() {
        val id   = binding.etOperatorId.text?.toString()?.trim() ?: ""
        val pass = binding.etPassword.text?.toString() ?: ""

        binding.tilOperatorId.error = null
        binding.tilPassword.error   = null

<<<<<<< HEAD
        if (id.isEmpty())   { binding.tilOperatorId.error = "ID Pegawai wajib diisi"; return }
        if (pass.isEmpty()) { binding.tilPassword.error   = "Password wajib diisi";   return }
=======
        if (id.isEmpty()) {
            binding.tilOperatorId.error = "ID Pegawai wajib diisi"
            binding.tilOperatorId.requestFocus()
            return
        }
        if (pass.isEmpty()) {
            binding.tilPassword.error = "Password wajib diisi"
            binding.tilPassword.requestFocus()
            return
        }
>>>>>>> 9641a8c0e43a732261b9fb9bd3396f8b56c0f3b8

        setLoading(true)

        lifecycleScope.launch {
            try {
<<<<<<< HEAD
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
=======
                val response = ApiClient.instance.login(LoginRequest(id, pass))

                if (response.isSuccessful && response.body()?.status == "success") {
                    val body = response.body()!!
                    session.saveLogin(
                        operatorId = body.pegawai.idPegawai,
                        token      = body.accessToken,
                        nama       = body.pegawai.namaPegawai,
                        jabatan    = body.pegawai.jabatan
                    )
                    goToMain()
                } else {
                    val msg = when (response.code()) {
                        401  -> "ID Pegawai atau password salah."
                        403  -> "Akun Anda tidak memiliki akses ke aplikasi mobile."
                        else -> "Login gagal. Coba lagi."
                    }
                    showError(msg)
>>>>>>> 9641a8c0e43a732261b9fb9bd3396f8b56c0f3b8
                }
            } catch (e: Exception) {
                showError("Tidak dapat terhubung ke server. Periksa koneksi internet.")
            } finally {
                setLoading(false)
            }
        }
    }

    private fun setLoading(loading: Boolean) {
<<<<<<< HEAD
        binding.btnLogin.isEnabled  = !loading
        binding.progressLogin.visibility = if (loading) View.VISIBLE else View.GONE
    }

    private fun showError(message: String) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG).show()
=======
        binding.btnLogin.isEnabled = !loading
        binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
    }

    private fun showError(msg: String) {
        Snackbar.make(binding.root, msg, Snackbar.LENGTH_SHORT).show()
>>>>>>> 9641a8c0e43a732261b9fb9bd3396f8b56c0f3b8
    }

    private fun goToMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
<<<<<<< HEAD
}
=======
}
>>>>>>> 9641a8c0e43a732261b9fb9bd3396f8b56c0f3b8
