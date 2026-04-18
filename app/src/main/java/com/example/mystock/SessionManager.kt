package com.example.mystock

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("user_session", Context.MODE_PRIVATE)

    fun saveUser(user: User) {
        val editor = prefs.edit()
        editor.putInt("user_id", user.id)
        editor.putString("user_name", user.name)
        editor.putString("user_email", user.email)
        editor.putBoolean("is_logged_in", true)
        editor.apply()
    }

    fun isLoggedIn(): Boolean = prefs.getBoolean("is_logged_in", false)

    fun getUserName(): String? = prefs.getString("user_name", "Admin User")
    fun getUserEmail(): String? = prefs.getString("user_email", "admin@mystock.com")

    fun logout() {
        val editor = prefs.edit()
        editor.clear()
        editor.apply()
    }
}