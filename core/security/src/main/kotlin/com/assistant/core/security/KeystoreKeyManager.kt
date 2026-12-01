package com.assistant.core.security

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import dagger.hilt.android.qualifiers.ApplicationContext
import java.security.KeyStore
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.Mac
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Manages non-exportable Android Keystore keys (StrongBox when available, TEE fallback)
 * for wrapping the SQLCipher DB passphrase and computing HMACs for audit checkpoints & approvals.
 */
@Singleton
class KeystoreKeyManager @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val keyStore: KeyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
    private val prefs by lazy { context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE) }

    private val hasStrongBox: Boolean by lazy {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.P &&
            context.packageManager.hasSystemFeature(PackageManager.FEATURE_STRONGBOX_KEYSTORE)
    }

    /** Returns a 32-byte SQLCipher passphrase, generated once and wrapped by Keystore AES-GCM. */
    @Synchronized
    fun getOrCreateDbPassphrase(): ByteArray {
        val wrappedB64 = prefs.getString(KEY_WRAPPED_DB_PASS, null)
        val ivB64 = prefs.getString(KEY_WRAPPED_DB_IV, null)
        val aesKey = getOrCreateAesKey()

        if (wrappedB64 != null && ivB64 != null) {
            val cipher = Cipher.getInstance(AES_GCM_TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, aesKey, GCMParameterSpec(128, Base64.decode(ivB64, Base64.NO_WRAP)))
            return cipher.doFinal(Base64.decode(wrappedB64, Base64.NO_WRAP))
        }

        val rawPass = ByteArray(32).also { SecureRandom().nextBytes(it) }
        val cipher = Cipher.getInstance(AES_GCM_TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, aesKey)
        val wrapped = cipher.doFinal(rawPass)
        prefs.edit()
            .putString(KEY_WRAPPED_DB_PASS, Base64.encodeToString(wrapped, Base64.NO_WRAP))
            .putString(KEY_WRAPPED_DB_IV, Base64.encodeToString(cipher.iv, Base64.NO_WRAP))
            .apply()
        return rawPass
    }

    fun hmacSha256(data: ByteArray): ByteArray {
        val key = getOrCreateHmacKey()
        val mac = Mac.getInstance(KeyProperties.KEY_ALGORITHM_HMAC_SHA256)
        mac.init(key)
        return mac.doFinal(data)
    }

    private fun getOrCreateAesKey(): SecretKey {
        keyStore.getKey(ALIAS_DB_KEK, null)?.let { return it as SecretKey }
        val spec = KeyGenParameterSpec.Builder(
            ALIAS_DB_KEK,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .apply { if (hasStrongBox && Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) setIsStrongBoxBacked(true) }
            .build()
        return generateKeyWithFallback(KeyProperties.KEY_ALGORITHM_AES, spec)
    }

    private fun getOrCreateHmacKey(): SecretKey {
        keyStore.getKey(ALIAS_AUDIT_HMAC, null)?.let { return it as SecretKey }
        val spec = KeyGenParameterSpec.Builder(ALIAS_AUDIT_HMAC, KeyProperties.PURPOSE_SIGN)
            .setDigests(KeyProperties.DIGEST_SHA256)
            .apply { if (hasStrongBox && Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) setIsStrongBoxBacked(true) }
            .build()
        return generateKeyWithFallback(KeyProperties.KEY_ALGORITHM_HMAC_SHA256, spec)
    }

    private fun generateKeyWithFallback(algorithm: String, spec: KeyGenParameterSpec): SecretKey {
        val kg = KeyGenerator.getInstance(algorithm, ANDROID_KEYSTORE)
        return try {
            kg.init(spec)
            kg.generateKey()
        } catch (_: Exception) {
            // Fallback to TEE if StrongBox throws StrongBoxUnavailableException or ProviderException
            val teeSpec = KeyGenParameterSpec.Builder(spec.keystoreAlias, spec.purposes)
                .setBlockModes(*spec.blockModes)
                .setEncryptionPaddings(*spec.encryptionPaddings)
                .setDigests(*spec.digests)
                .apply { if (algorithm == KeyProperties.KEY_ALGORITHM_AES) setKeySize(256) }
                .build()
            kg.init(teeSpec)
            kg.generateKey()
        }
    }

    companion object {
        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
        private const val AES_GCM_TRANSFORMATION = "AES/GCM/NoPadding"
        private const val ALIAS_DB_KEK = "assistant_db_kek_v1"
        private const val ALIAS_AUDIT_HMAC = "assistant_audit_hmac_v1"
        private const val PREFS_NAME = "assistant_keystore_meta"
        private const val KEY_WRAPPED_DB_PASS = "wrapped_db_pass"
        private const val KEY_WRAPPED_DB_IV = "wrapped_db_iv"
    }
}
