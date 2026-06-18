package com.moeteam.moeledger.backup.util

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import java.io.InputStream
import java.io.OutputStream
import java.security.KeyStore
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

// ==========================================
// 加密工具
// ==========================================

object EncryptionUtils {
    
    private const val ANDROID_KEYSTORE = "AndroidKeyStore"
    private const val KEY_ALIAS = "MoeLedgerBackupKey"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private const val GCM_TAG_LENGTH = 128
    private const val GCM_IV_LENGTH = 12
    
    // ==========================================
    // 密钥管理
    // ==========================================
    
    /**
     * 生成或获取加密密钥 (使用 Android Keystore)
     */
    fun getOrCreateKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        
        // 检查密钥是否已存在
        keyStore.getEntry(KEY_ALIAS, null)?.let {
            return (it as KeyStore.SecretKeyEntry).secretKey
        }
        
        // 生成新密钥
        val keyGenerator = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            ANDROID_KEYSTORE
        )
        
        val spec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        
        keyGenerator.init(spec)
        return keyGenerator.generateKey()
    }
    
    /**
     * 从密码生成密钥
     */
    fun generateKeyFromPassword(password: String, salt: ByteArray): SecretKey {
        val factory = javax.crypto.SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val spec = javax.crypto.spec.PBEKeySpec(
            password.toCharArray(),
            salt,
            100000,
            256
        )
        val secret = factory.generateSecret(spec)
        return SecretKeySpec(secret.encoded, "AES")
    }
    
    // ==========================================
    // 加密/解密
    // ==========================================
    
    /**
     * 加密数据
     */
    fun encrypt(data: ByteArray, key: SecretKey): EncryptedData {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, key)
        
        val iv = cipher.iv
        val encrypted = cipher.doFinal(data)
        
        return EncryptedData(iv, encrypted)
    }
    
    /**
     * 解密数据
     */
    fun decrypt(encryptedData: EncryptedData, key: SecretKey): ByteArray {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        val spec = GCMParameterSpec(GCM_TAG_LENGTH, encryptedData.iv)
        cipher.init(Cipher.DECRYPT_MODE, key, spec)
        
        return cipher.doFinal(encryptedData.encrypted)
    }
    
    /**
     * 加密输入流
     */
    fun encryptStream(
        inputStream: InputStream,
        outputStream: OutputStream,
        key: SecretKey
    ) {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, key)
        
        // 写入 IV
        outputStream.write(cipher.iv)
        outputStream.write(cipher.iv.size)
        
        // 加密并写入
        val buffer = ByteArray(8192)
        val cipherOutputStream = javax.crypto.CipherOutputStream(outputStream, cipher)
        
        var bytesRead: Int
        while (inputStream.read(buffer).also { bytesRead = it } != -1) {
            cipherOutputStream.write(buffer, 0, bytesRead)
        }
        
        cipherOutputStream.flush()
        cipherOutputStream.close()
    }
    
    /**
     * 解密输入流
     */
    fun decryptStream(
        inputStream: InputStream,
        outputStream: OutputStream,
        key: SecretKey
    ) {
        // 读取 IV
        val ivLength = inputStream.read()
        val iv = ByteArray(ivLength)
        inputStream.read(iv)
        
        val cipher = Cipher.getInstance(TRANSFORMATION)
        val spec = GCMParameterSpec(GCM_TAG_LENGTH, iv)
        cipher.init(Cipher.DECRYPT_MODE, key, spec)
        
        // 解密并写入
        val cipherInputStream = javax.crypto.CipherInputStream(inputStream, cipher)
        val buffer = ByteArray(8192)
        
        var bytesRead: Int
        while (cipherInputStream.read(buffer).also { bytesRead = it } != -1) {
            outputStream.write(buffer, 0, bytesRead)
        }
        
        outputStream.flush()
        cipherInputStream.close()
    }
    
    // ==========================================
    // 哈希
    // ==========================================
    
    /**
     * 计算 SHA-256 哈希
     */
    fun sha256(data: ByteArray): String {
        val digest = java.security.MessageDigest.getInstance("SHA-256")
        val hash = digest.digest(data)
        return hash.joinToString("") { "%02x".format(it) }
    }
    
    /**
     * 计算文件哈希
     */
    fun calculateFileHash(inputStream: InputStream): String {
        val digest = java.security.MessageDigest.getInstance("SHA-256")
        val buffer = ByteArray(8192)
        var bytesRead: Int
        
        while (inputStream.read(buffer).also { bytesRead = it } != -1) {
            digest.update(buffer, 0, bytesRead)
        }
        
        return digest.digest().joinToString("") { "%02x".format(it) }
    }
    
    // ==========================================
    // Base64
    // ==========================================
    
    fun encodeBase64(data: ByteArray): String {
        return Base64.getEncoder().encodeToString(data)
    }
    
    fun decodeBase64(encoded: String): ByteArray {
        return Base64.getDecoder().decode(encoded)
    }
}

// ==========================================
// 加密数据类
// ==========================================

data class EncryptedData(
    val iv: ByteArray,
    val encrypted: ByteArray
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        
        other as EncryptedData
        
        if (!iv.contentEquals(other.iv)) return false
        if (!encrypted.contentEquals(other.encrypted)) return false
        
        return true
    }
    
    override fun hashCode(): Int {
        var result = iv.contentHashCode()
        result = 31 * result + encrypted.contentHashCode()
        return result
    }
}

// ==========================================
// 安全存储
// ==========================================

object SecureStorage {
    
    private const val PREFS_NAME = "moeledger_secure_prefs"
    
    /**
     * 获取加密的 SharedPreferences
     */
    fun getEncryptedPrefs(context: Context): android.content.SharedPreferences {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        
        return EncryptedSharedPreferences.create(
            context,
            PREFS_NAME,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }
    
    /**
     * 安全存储字符串
     */
    fun putString(context: Context, key: String, value: String) {
        getEncryptedPrefs(context).edit().putString(key, value).apply()
    }
    
    /**
     * 安全读取字符串
     */
    fun getString(context: Context, key: String, defaultValue: String = ""): String {
        return getEncryptedPrefs(context).getString(key, defaultValue) ?: defaultValue
    }
    
    /**
     * 删除安全存储
     */
    fun remove(context: Context, key: String) {
        getEncryptedPrefs(context).edit().remove(key).apply()
    }
    
    /**
     * 清空安全存储
     */
    fun clear(context: Context) {
        getEncryptedPrefs(context).edit().clear().apply()
    }
}

// ==========================================
// Token 管理器
// ==========================================

class TokenManager(private val context: Context) {
    
    companion object {
        private const val KEY_ACCESS_TOKEN = "access_token"
        private const val KEY_REFRESH_TOKEN = "refresh_token"
        private const val KEY_TOKEN_EXPIRY = "token_expiry"
    }
    
    fun saveToken(provider: String, token: com.moeteam.moeledger.backup.domain.model.OAuthToken) {
        val prefix = provider.lowercase()
        SecureStorage.putString(context, "${prefix}_$KEY_ACCESS_TOKEN", token.accessToken)
        token.refreshToken?.let {
            SecureStorage.putString(context, "${prefix}_$KEY_REFRESH_TOKEN", it)
        }
        SecureStorage.putString(context, "${prefix}_$KEY_TOKEN_EXPIRY", token.createdAt.plusSeconds(token.expiresIn).toEpochMilli().toString())
    }
    
    fun getAccessToken(provider: String): String? {
        val prefix = provider.lowercase()
        val expiry = SecureStorage.getString(context, "${prefix}_$KEY_TOKEN_EXPIRY").toLongOrNull() ?: 0
        if (System.currentTimeMillis() > expiry) {
            return null // Token 已过期
        }
        return SecureStorage.getString(context, "${prefix}_$KEY_ACCESS_TOKEN")
    }
    
    fun getRefreshToken(provider: String): String? {
        val prefix = provider.lowercase()
        return SecureStorage.getString(context, "${prefix}_$KEY_REFRESH_TOKEN").ifBlank { null }
    }
    
    fun clearToken(provider: String) {
        val prefix = provider.lowercase()
        SecureStorage.remove(context, "${prefix}_$KEY_ACCESS_TOKEN")
        SecureStorage.remove(context, "${prefix}_$KEY_REFRESH_TOKEN")
        SecureStorage.remove(context, "${prefix}_$KEY_TOKEN_EXPIRY")
    }
    
    fun isTokenValid(provider: String): Boolean {
        return getAccessToken(provider) != null
    }
}
