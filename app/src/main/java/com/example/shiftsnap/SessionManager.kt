package com.example.shiftsnap

import android.content.Context
import android.content.SharedPreferences

<<<<<<< HEAD
// ═══════════════════════════════════════════════════════════════════════════════
// SessionManager.kt
//
// PERUBAHAN (sinkronisasi GSM ↔ ShiftSnap):
//   • Ditambah penyimpanan JWT token (KEY_TOKEN) + nama pegawai (KEY_NAMA)
//     + jabatan (KEY_JABATAN) yang dikirim oleh backend saat login berhasil.
//   • DUMMY_USERS dihapus — validasi kini dilakukan oleh backend Laravel.
//   • saveLogin() kini menerima token + data pegawai dari respons API.
//   • getToken() dipakai oleh ApiClient interceptor.
// ═══════════════════════════════════════════════════════════════════════════════

=======
>>>>>>> 9641a8c0e43a732261b9fb9bd3396f8b56c0f3b8
class SessionManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    private val installTime: Long = try {
        context.packageManager
            .getPackageInfo(context.packageName, 0)
            .firstInstallTime
<<<<<<< HEAD
    } catch (e: Exception) { 0L }

    companion object {
        private const val PREF_NAME         = "ShiftSnapSession"
        const val KEY_IS_LOGGED_IN          = "isLoggedIn"
        const val KEY_OPERATOR_ID           = "operatorId"
        const val KEY_OPERATOR_NAMA         = "operatorNama"
        const val KEY_JABATAN               = "jabatan"
        private const val KEY_TOKEN         = "jwtToken"
        private const val KEY_TOKEN_EXPIRES = "tokenExpiresAt"   // epoch millis
        const val KEY_DARK_MODE             = "darkMode"
        private const val KEY_LOGIN_TIME    = "loginTime"
    }

    /**
     * Simpan sesi setelah login berhasil via API.
     *
     * @param idPegawai   ID pegawai (primary key di tabel pegawais)
     * @param nama        Nama lengkap pegawai
     * @param jabatan     Jabatan pegawai
     * @param token       JWT access_token dari response backend
     * @param expiresIn   Durasi kadaluarsa token dalam detik (dari backend)
     */
    fun saveLogin(
        idPegawai: String,
        nama:      String,
        jabatan:   String,
        token:     String,
        expiresIn: Long = 3600L
    ) {
        val expiresAt = System.currentTimeMillis() + (expiresIn * 1000L)
        prefs.edit()
            .putBoolean(KEY_IS_LOGGED_IN,  true)
            .putString(KEY_OPERATOR_ID,    idPegawai)
            .putString(KEY_OPERATOR_NAMA,  nama)
            .putString(KEY_JABATAN,        jabatan)
            .putString(KEY_TOKEN,          token)
            .putLong(KEY_TOKEN_EXPIRES,    expiresAt)
            .putLong(KEY_LOGIN_TIME,       System.currentTimeMillis())
=======
    } catch (e: Exception) {
        0L
    }

    companion object {
        private const val PREF_NAME      = "ShiftSnapSession"
        const val KEY_IS_LOGGED_IN       = "isLoggedIn"
        const val KEY_OPERATOR_ID        = "operatorId"
        const val KEY_DARK_MODE          = "darkMode"
        private const val KEY_LOGIN_TIME = "loginTime"
        private const val KEY_TOKEN      = "jwtToken"
        private const val KEY_NAMA       = "namaPegawai"
        private const val KEY_JABATAN    = "jabatan"

        val DUMMY_USERS = mapOf(
            "OPR001" to "shift123",
            "OP001"  to "123456",
            "OP002"  to "123456",
            "OP003"  to "123456",
            "ADMIN"  to "admin123",
            "123"    to "123"
        )
    }

    fun saveLogin(
        operatorId: String,
        token: String = "",
        nama: String = "",
        jabatan: String = ""
    ) {
        prefs.edit()
            .putBoolean(KEY_IS_LOGGED_IN, true)
            .putString(KEY_OPERATOR_ID, operatorId)
            .putString(KEY_TOKEN, token)
            .putString(KEY_NAMA, nama)
            .putString(KEY_JABATAN, jabatan)
            .putLong(KEY_LOGIN_TIME, System.currentTimeMillis())
>>>>>>> 9641a8c0e43a732261b9fb9bd3396f8b56c0f3b8
            .apply()
    }

    fun isLoggedIn(): Boolean {
        val loggedIn  = prefs.getBoolean(KEY_IS_LOGGED_IN, false)
        val loginTime = prefs.getLong(KEY_LOGIN_TIME, 0L)
<<<<<<< HEAD
        if (!loggedIn) return false
        if (installTime > 0L && loginTime < installTime) {
            logout(); return false
        }
        return true
    }

    /** JWT token aktif (dipakai oleh ApiClient interceptor). */
    fun getToken(): String? = prefs.getString(KEY_TOKEN, null)

    /** True jika token sudah kadaluarsa (dengan margin 60 detik). */
    fun isTokenExpired(): Boolean {
        val exp = prefs.getLong(KEY_TOKEN_EXPIRES, 0L)
        return exp > 0L && System.currentTimeMillis() > (exp - 60_000L)
    }

    fun getOperatorId():   String = prefs.getString(KEY_OPERATOR_ID,   "") ?: ""
    fun getOperatorNama(): String = prefs.getString(KEY_OPERATOR_NAMA, "") ?: ""
    fun getJabatan():      String = prefs.getString(KEY_JABATAN,       "") ?: ""
=======

        if (!loggedIn) return false

        if (installTime > 0L && loginTime < installTime) {
            logout()
            return false
        }

        return true
    }

    fun getOperatorId(): String = prefs.getString(KEY_OPERATOR_ID, "") ?: ""
    fun getToken(): String      = prefs.getString(KEY_TOKEN, "") ?: ""
    fun getNama(): String       = prefs.getString(KEY_NAMA, "") ?: ""
    fun getJabatan(): String    = prefs.getString(KEY_JABATAN, "") ?: ""
>>>>>>> 9641a8c0e43a732261b9fb9bd3396f8b56c0f3b8

    fun isDarkMode(): Boolean = prefs.getBoolean(KEY_DARK_MODE, false)

    fun setDarkMode(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DARK_MODE, enabled).apply()
    }

    fun logout() {
        prefs.edit()
            .remove(KEY_IS_LOGGED_IN)
            .remove(KEY_OPERATOR_ID)
<<<<<<< HEAD
            .remove(KEY_OPERATOR_NAMA)
            .remove(KEY_JABATAN)
            .remove(KEY_TOKEN)
            .remove(KEY_TOKEN_EXPIRES)
            .remove(KEY_LOGIN_TIME)
            .apply()
        // Dark-mode preference tetap tersimpan setelah logout
    }
}
=======
            .remove(KEY_TOKEN)
            .remove(KEY_NAMA)
            .remove(KEY_JABATAN)
            .remove(KEY_LOGIN_TIME)
            .apply()
    }
}
>>>>>>> 9641a8c0e43a732261b9fb9bd3396f8b56c0f3b8
