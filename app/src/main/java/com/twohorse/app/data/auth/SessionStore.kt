package com.twohorse.app.data.auth

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

internal const val SESSION_PREFS_NAME = "two_horse_session"
private const val KEY_TOKEN = "session_token"

/*
 * Session token storage, encrypted at rest. There is no revocation
 * list on the backend (the token is a stateless 30-day JWT), so the
 * only way to end a session locally is to delete the stored token.
 *
 * The file's encryption key lives in the phone's Android Keystore,
 * which is never backed up. If the file itself comes back without its
 * key (an old backup restored on reinstall, a new phone, a wiped
 * Keystore), it can no longer be decrypted and opening it throws. The
 * app then crashed on every launch before the login screen. Now the
 * unreadable file is deleted and the member simply logs in again.
 * backup_rules.xml / data_extraction_rules.xml also keep the file out
 * of backups so this normally never happens.
 */
class SessionStore(
    private val context: Context
) {
    private val prefs: SharedPreferences =
        try {
            open()
        } catch (e: Exception) {
            context.deleteSharedPreferences(SESSION_PREFS_NAME)
            open()
        }

    private fun open(): SharedPreferences =
        EncryptedSharedPreferences.create(
            context,
            SESSION_PREFS_NAME,
            MasterKey.Builder(context)
                .setKeyScheme(
                    MasterKey.KeyScheme.AES256_GCM
                )
                .build(),
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )

    /* A value that can't be decrypted counts as no session. */
    fun getToken(): String? =
        try {
            prefs.getString(
                KEY_TOKEN,
                null
            )
        } catch (e: Exception) {
            clear()
            null
        }

    fun saveToken(
        token: String
    ) {
        prefs.edit()
            .putString(
                KEY_TOKEN,
                token
            )
            .apply()
    }

    fun clear() {
        prefs.edit()
            .remove(
                KEY_TOKEN
            )
            .apply()
    }
}
