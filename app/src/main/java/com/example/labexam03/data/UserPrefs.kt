package com.example.labexam03.data

import android.content.Context
import android.content.SharedPreferences

class UserPrefs(context: Context) {
    private val sp: SharedPreferences =
        context.getSharedPreferences("zentrack_prefs", Context.MODE_PRIVATE)

    fun saveUser(name: String, email: String, password: String) {
        sp.edit()
            .putString("user_name", name.trim())
            .putString("user_email", email.trim().lowercase())
            .putString("user_pass", password) // demo only
            .apply()
    }

    fun hasUser(): Boolean = sp.contains("user_email")

    fun validate(email: String, pass: String): Boolean {
        val e = sp.getString("user_email", null)?.lowercase()
        val p = sp.getString("user_pass", null)
        return email.trim().lowercase() == e && pass == p
    }

    fun setLoggedIn(v: Boolean) = sp.edit().putBoolean("logged_in", v).apply()
    fun isLoggedIn(): Boolean = sp.getBoolean("logged_in", false)

    fun name(): String = sp.getString("user_name", "") ?: ""
    fun logout() = sp.edit().putBoolean("logged_in", false).apply()
}
