package com.assistant.core.security

import android.content.Context
import android.util.Base64
import com.google.crypto.tink.Aead
import com.google.crypto.tink.aead.AeadConfig
import com.google.crypto.tink.aead.AesGcmKeyManager
import com.google.crypto.tink.integration.android.AndroidKeysetManager
import dagger.hilt.android.qualifiers.ApplicationContext
import java.nio.charset.StandardCharsets
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Stores secrets (e.g., cloud provider API keys) using Tink AEAD with a Keystore-wrapped keyset,
 * replacing deprecated EncryptedSharedPreferences.
 */
@Singleton
class TinkVault @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val prefs by lazy { context.getSharedPreferences(VAULT_PREFS, Context.MODE_PRIVATE) }

    private val aead: Aead by lazy {
        AeadConfig.register()
        AndroidKeysetManager.Builder()
            .withSharedPref(context, KEYSET_NAME, KEYSET_PREFS)
            .withKeyTemplate(AesGcmKeyManager.aes256GcmTemplate())
            .withMasterKeyUri(MASTER_KEY_URI)
            .build()
            .keysetHandle
            .getPrimitive(Aead::class.java)
    }

    fun putSecret(key: String, value: String) {
        val ciphertext = aead.encrypt(
            value.toByteArray(StandardCharsets.UTF_8),
            key.toByteArray(StandardCharsets.UTF_8),
        )
        prefs.edit().putString(key, Base64.encodeToString(ciphertext, Base64.NO_WRAP)).apply()
    }

    fun getSecret(key: String): String? {
        val encoded = prefs.getString(key, null) ?: return null
        return runCatching {
            val plaintext = aead.decrypt(
                Base64.decode(encoded, Base64.NO_WRAP),
                key.toByteArray(StandardCharsets.UTF_8),
            )
            String(plaintext, StandardCharsets.UTF_8)
        }.getOrNull()
    }

    fun deleteSecret(key: String) {
        prefs.edit().remove(key).apply()
    }

    fun putBoolean(key: String, value: Boolean) {
        prefs.edit().putBoolean("cfg_$key", value).apply()
    }

    fun getBoolean(key: String, default: Boolean = false): Boolean =
        prefs.getBoolean("cfg_$key", default)

    fun putStringSet(key: String, values: Set<String>) {
        prefs.edit().putStringSet("cfg_$key", values).apply()
    }

    fun getStringSet(key: String, default: Set<String> = emptySet()): Set<String> =
        prefs.getStringSet("cfg_$key", default) ?: default

    companion object {
        private const val KEYSET_NAME = "assistant_tink_keyset"
        private const val KEYSET_PREFS = "assistant_tink_keyset_prefs"
        private const val VAULT_PREFS = "assistant_tink_vault"
        private const val MASTER_KEY_URI = "android-keystore://assistant_tink_master_key"

        const val KEY_PROVIDER_NAME = "cloud_provider_name"
        const val KEY_PROVIDER_API_KEY = "cloud_provider_api_key"
        const val KEY_EXCLUDE_PRIVATE_FROM_CLOUD = "exclude_private_from_cloud"
        const val KEY_HOST_ALLOWLIST = "host_allowlist"
    }
}
