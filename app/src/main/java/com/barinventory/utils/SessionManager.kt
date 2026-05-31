package com.barinventory.utils

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

class SessionManager(context: Context) {

    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val prefs = EncryptedSharedPreferences.create(
        context,
        "bar_session",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    var serverUrl: String
        get() = prefs.getString(KEY_SERVER_URL, "") ?: ""
        set(value) = prefs.edit().putString(KEY_SERVER_URL, value).apply()

    var sessionCookie: String
        get() = prefs.getString(KEY_SESSION_COOKIE, "") ?: ""
        set(value) = prefs.edit().putString(KEY_SESSION_COOKIE, value).apply()

    var username: String
        get() = prefs.getString(KEY_USERNAME, "") ?: ""
        set(value) = prefs.edit().putString(KEY_USERNAME, value).apply()

    var userRole: String
        get() = prefs.getString(KEY_USER_ROLE, "viewer") ?: "viewer"
        set(value) = prefs.edit().putString(KEY_USER_ROLE, value).apply()

    var userId: Int
        get() = prefs.getInt(KEY_USER_ID, 0)
        set(value) = prefs.edit().putInt(KEY_USER_ID, value).apply()

    var appName: String
        get() = prefs.getString(KEY_APP_NAME, "Bar Inventory") ?: "Bar Inventory"
        set(value) = prefs.edit().putString(KEY_APP_NAME, value).apply()

    var requireLogin: Boolean
        get() = prefs.getBoolean(KEY_REQUIRE_LOGIN, true)
        set(value) = prefs.edit().putBoolean(KEY_REQUIRE_LOGIN, value).apply()

    var guestRole: String
        get() = prefs.getString(KEY_GUEST_ROLE, "viewer") ?: "viewer"
        set(value) = prefs.edit().putString(KEY_GUEST_ROLE, value).apply()

    val isLoggedIn: Boolean
        get() = sessionCookie.isNotEmpty()

    val isAdmin: Boolean
        get() = userRole == "admin"

    val canEdit: Boolean
        get() = userRole == "admin" || userRole == "editor"

    fun clearSession() {
        prefs.edit()
            .remove(KEY_SESSION_COOKIE)
            .remove(KEY_USERNAME)
            .remove(KEY_USER_ROLE)
            .remove(KEY_USER_ID)
            .apply()
    }

    fun clearAll() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val KEY_SERVER_URL     = "server_url"
        private const val KEY_SESSION_COOKIE = "session_cookie"
        private const val KEY_USERNAME       = "username"
        private const val KEY_USER_ROLE      = "user_role"
        private const val KEY_USER_ID        = "user_id"
        private const val KEY_APP_NAME       = "app_name"
        private const val KEY_REQUIRE_LOGIN  = "require_login"
        private const val KEY_GUEST_ROLE     = "guest_role"

        @Volatile
        private var instance: SessionManager? = null

        fun getInstance(context: Context): SessionManager {
            return instance ?: synchronized(this) {
                instance ?: SessionManager(context.applicationContext).also { instance = it }
            }
        }
    }
}
