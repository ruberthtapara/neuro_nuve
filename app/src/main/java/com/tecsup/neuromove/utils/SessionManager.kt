package com.tecsup.neuromove.utils

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("neuromove_session", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_LOGGED_IN  = "logged_in"
        private const val KEY_USER_ID    = "user_id"
        private const val KEY_USER_NAME  = "user_name"
        private const val KEY_USER_EMAIL = "user_email"
        private const val KEY_USER_ROL   = "user_rol"
    }

    fun guardarSesion(id: Int, nombre: String, email: String, rol: String) {
        prefs.edit().apply {
            putBoolean(KEY_LOGGED_IN,  true)
            putInt    (KEY_USER_ID,    id)
            putString (KEY_USER_NAME,  nombre)
            putString (KEY_USER_EMAIL, email)
            putString (KEY_USER_ROL,   rol)
            apply()
        }
    }

    fun estaLogueado(): Boolean = prefs.getBoolean(KEY_LOGGED_IN, false)

    fun getNombre(): String  = prefs.getString(KEY_USER_NAME,  "") ?: ""
    fun getEmail():  String  = prefs.getString(KEY_USER_EMAIL, "") ?: ""
    fun getRol():    String  = prefs.getString(KEY_USER_ROL,   "") ?: ""
    fun getId():     Int     = prefs.getInt   (KEY_USER_ID,    0)

    fun cerrarSesion() {
        prefs.edit().clear().apply()
    }
}
