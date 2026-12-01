package com.example.shiftsnap

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    private val installTime: Long = try {
        context.packageManager
            .getPackageInfo(context.packageName, 0)
            .firstInstallTime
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
            .apply()
    }

    fun isLoggedIn(): Boolean {
        val loggedIn  = prefs.getBoolean(KEY_IS_LOGGED_IN, false)
        val loginTime = prefs.getLong(KEY_LOGIN_TIME, 0L)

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

    fun isDarkMode(): Boolean = prefs.getBoolean(KEY_DARK_MODE, false)

    fun setDarkMode(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DARK_MODE, enabled).apply()
    }

    fun logout() {
        prefs.edit()
            .remove(KEY_IS_LOGGED_IN)
            .remove(KEY_OPERATOR_ID)
            .remove(KEY_TOKEN)
            .remove(KEY_NAMA)
            .remove(KEY_JABATAN)
            .remove(KEY_LOGIN_TIME)
            .apply()
    }
}