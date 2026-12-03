package id.go.riau.rsjtampan.siap.data.local

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import id.go.riau.rsjtampan.siap.data.model.UserDto

/**
 * Mengelola penyimpanan token JWT dan data singkat user secara terenkripsi
 * menggunakan EncryptedSharedPreferences (AES-256).
 */
class TokenManager(context: Context) {

    private val masterKey = MasterKey.Builder(context.applicationContext)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val prefs: SharedPreferences = EncryptedSharedPreferences.create(
        context.applicationContext,
        PREFS_NAME,
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    fun saveSession(token: String, user: UserDto) {
        prefs.edit()
            .putString(KEY_TOKEN, token)
            .putString(KEY_NIP, user.nip)
            .putString(KEY_NAMA, user.nama)
            .putString(KEY_ROLE, user.role)
            .apply()
    }

    fun getToken(): String? = prefs.getString(KEY_TOKEN, null)

    fun getUser(): UserDto? {
        val nip = prefs.getString(KEY_NIP, null) ?: return null
        val nama = prefs.getString(KEY_NAMA, "") ?: ""
        val role = prefs.getString(KEY_ROLE, "") ?: ""
        return UserDto(nip = nip, nama = nama, role = role)
    }

    fun isLoggedIn(): Boolean = !getToken().isNullOrBlank()

    fun clearSession() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val PREFS_NAME = "siap_rsj_tampan_secure_prefs"
        private const val KEY_TOKEN = "auth_token"
        private const val KEY_NIP = "user_nip"
        private const val KEY_NAMA = "user_nama"
        private const val KEY_ROLE = "user_role"
    }
}
