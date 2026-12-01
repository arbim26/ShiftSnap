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

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var session: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        session = SessionManager(this)

        AppCompatDelegate.setDefaultNightMode(
            if (session.isDarkMode()) AppCompatDelegate.MODE_NIGHT_YES
            else AppCompatDelegate.MODE_NIGHT_NO
        )

        if (session.isLoggedIn()) {
            goToMain()
            return
        }

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupUi()
    }

    private fun setupUi() {
        binding.etPassword.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                attemptLogin()
                true
            } else false
        }

        binding.btnLogin.setOnClickListener { attemptLogin() }
    }

    private fun attemptLogin() {
        val id   = binding.etOperatorId.text?.toString()?.trim() ?: ""
        val pass = binding.etPassword.text?.toString() ?: ""

        binding.tilOperatorId.error = null
        binding.tilPassword.error   = null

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

        setLoading(true)

        lifecycleScope.launch {
            try {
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
                }
            } catch (e: Exception) {
                showError("Tidak dapat terhubung ke server. Periksa koneksi internet.")
            } finally {
                setLoading(false)
            }
        }
    }

    private fun setLoading(loading: Boolean) {
        binding.btnLogin.isEnabled = !loading
        binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
    }

    private fun showError(msg: String) {
        Snackbar.make(binding.root, msg, Snackbar.LENGTH_SHORT).show()
    }

    private fun goToMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}