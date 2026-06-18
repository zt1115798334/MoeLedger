package com.moeteam.moeledger.backup.data.repository

import android.content.Context
import com.moeteam.moeledger.common.result.MoeResult
import com.moeteam.moeledger.common.dispatcher.MoeDispatcher
import com.moeteam.moeledger.backup.data.local.dao.*
import com.moeteam.moeledger.backup.data.local.entity.*
import com.moeteam.moeledger.backup.data.remote.api.GitHubApi
import com.moeteam.moeledger.backup.data.remote.api.GiteeApi
import com.moeteam.moeledger.backup.data.remote.dto.*
import com.moeteam.moeledger.backup.domain.model.*
import com.moeteam.moeledger.backup.domain.repository.BackupRepository
import com.moeteam.moeledger.backup.util.EncryptionUtils
import com.moeteam.moeledger.backup.util.TokenManager
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.time.Instant
import java.time.ZoneId
import java.util.Base64
import java.util.UUID
import javax.inject.Inject

// ==========================================
// Repository Implementation
// ==========================================

class BackupRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val gitHubApi: GitHubApi,
    private val giteeApi: GiteeApi,
    private val oAuthTokenDao: OAuthTokenDao,
    private val cloudUserDao: CloudUserDao,
    private val repositoryDao: RepositoryDao,
    private val backupRecordDao: BackupRecordDao,
    private val backupConfigDao: BackupConfigDao,
    private val syncStateDao: SyncStateDao,
    private val tokenManager: TokenManager,
    private val dispatchers: MoeDispatcher
) : BackupRepository {

    // ==========================================
    // OAuth 认证
    // ==========================================
    
    override suspend fun getAuthorizationUrl(provider: CloudProvider): MoeResult<String> =
        withContext(dispatchers.io) {
            try {
                val url = when (provider) {
                    CloudProvider.GITHUB -> {
                        "https://github.com/login/oauth/authorize?" +
                        "client_id=${BuildConfig.GITHUB_CLIENT_ID}&" +
                        "scope=repo&" +
                        "redirect_uri=${BuildConfig.GITHUB_REDIRECT_URI}"
                    }
                    CloudProvider.GITEE -> {
                        "https://gitee.com/oauth/authorize?" +
                        "client_id=${BuildConfig.GITEE_CLIENT_ID}&" +
                        "response_type=code&" +
                        "redirect_uri=${BuildConfig.GITEE_REDIRECT_URI}"
                    }
                }
                MoeResult.Success(url)
            } catch (e: Exception) {
                MoeResult.Error("获取授权URL失败: ${e.message}")
            }
        }

    override suspend fun exchangeCodeForToken(
        provider: CloudProvider,
        code: String
    ): MoeResult<OAuthToken> =
        withContext(dispatchers.io) {
            try {
                val tokenResponse = when (provider) {
                    CloudProvider.GITHUB -> {
                        gitHubApi.getAccessToken(
                            clientId = BuildConfig.GITHUB_CLIENT_ID,
                            clientSecret = BuildConfig.GITHUB_CLIENT_SECRET,
                            code = code,
                            redirectUri = BuildConfig.GITHUB_REDIRECT_URI
                        )
                    }
                    CloudProvider.GITEE -> {
                        giteeApi.getAccessToken(
                            clientId = BuildConfig.GITEE_CLIENT_ID,
                            clientSecret = BuildConfig.GITEE_CLIENT_SECRET,
                            code = code,
                            redirectUri = BuildConfig.GITEE_REDIRECT_URI
                        )
                    }
                }
                
                if (tokenResponse.isSuccessful) {
                    val body = tokenResponse.body() ?: return@withContext MoeResult.Error("响应为空")
                    
                    val token = OAuthToken(
                        accessToken = body.access_token,
                        refreshToken = body.refresh_token,
                        tokenType = body.token_type,
                        expiresIn = body.expires_in,
                        scope = body.scope
                    )
                    
                    // 保存 Token
                    tokenManager.saveToken(provider.name, token)
                    
                    // 保存到数据库
                    oAuthTokenDao.insert(
                        OAuthTokenEntity(
                            id = UUID.randomUUID().toString(),
                            provider = provider.name,
                            accessToken = body.access_token,
                            refreshToken = body.refresh_token,
                            tokenType = body.token_type,
                            expiresIn = body.expires_in,
                            scope = body.scope,
                            createdAt = Instant.now(),
                            updatedAt = Instant.now()
                        )
                    )
                    
                    MoeResult.Success(token)
                } else {
                    MoeResult.Error("获取Token失败: ${tokenResponse.message()}")
                }
            } catch (e: Exception) {
                MoeResult.Error("获取Token失败: ${e.message}")
            }
        }

    override suspend fun refreshToken(provider: CloudProvider): MoeResult<OAuthToken> =
        withContext(dispatchers.io) {
            try {
                val refreshToken = tokenManager.getRefreshToken(provider.name)
                    ?: return@withContext MoeResult.Error("没有Refresh Token")
                
                val tokenResponse = when (provider) {
                    CloudProvider.GITEE -> {
                        giteeApi.getAccessToken(
                            clientId = BuildConfig.GITEE_CLIENT_ID,
                            clientSecret = BuildConfig.GITEE_CLIENT_SECRET,
                            code = refreshToken,
                            grantType = "refresh_token"
                        )
                    }
                    else -> return@withContext MoeResult.Error("GitHub不支持Refresh Token")
                }
                
                if (tokenResponse.isSuccessful) {
                    val body = tokenResponse.body() ?: return@withContext MoeResult.Error("响应为空")
                    
                    val token = OAuthToken(
                        accessToken = body.access_token,
                        refreshToken = body.refresh_token,
                        tokenType = body.token_type,
                        expiresIn = body.expires_in
                    )
                    
                    tokenManager.saveToken(provider.name, token)
                    
                    MoeResult.Success(token)
                } else {
                    MoeResult.Error("刷新Token失败: ${tokenResponse.message()}")
                }
            } catch (e: Exception) {
                MoeResult.Error("刷新Token失败: ${e.message}")
            }
        }

    override suspend fun logout(provider: CloudProvider): MoeResult<Unit> =
        withContext(dispatchers.io) {
            try {
                tokenManager.clearToken(provider.name)
                oAuthTokenDao.deleteByProvider(provider.name)
                cloudUserDao.deleteByProvider(provider.name)
                MoeResult.Success(Unit)
            } catch (e: Exception) {
                MoeResult.Error("退出登录失败: ${e.message}")
            }
        }

    override suspend fun isLoggedIn(provider: CloudProvider): Boolean {
        return tokenManager.isTokenValid(provider.name)
    }

    override suspend fun getCurrentUser(provider: CloudProvider): MoeResult<CloudUser> =
        withContext(dispatchers.io) {
            try {
                val token = tokenManager.getAccessToken(provider.name)
                    ?: return@withContext MoeResult.Error("未登录")
                
                val userResponse = when (provider) {
                    CloudProvider.GITHUB -> gitHubApi.getUser("Bearer $token")
                    CloudProvider.GITEE -> giteeApi.getUser("Bearer $token")
                }
                
                if (userResponse.isSuccessful) {
                    val body = userResponse.body() ?: return@withContext MoeResult.Error("响应为空")
                    
                    val user = CloudUser(
                        id = body.id.toString(),
                        username = body.login,
                        displayName = body.name,
                        avatarUrl = body.avatar_url,
                        email = body.email,
                        provider = provider
                    )
                    
                    // 保存到数据库
                    cloudUserDao.insert(
                        CloudUserEntity(
                            id = body.id.toString(),
                            provider = provider.name,
                            username = body.login,
                            displayName = body.name,
                            avatarUrl = body.avatar_url,
                            email = body.email,
                            createdAt = Instant.now(),
                            updatedAt = Instant.now()
                        )
                    )
                    
                    MoeResult.Success(user)
                } else {
                    MoeResult.Error("获取用户信息失败: ${userResponse.message()}")
                }
            } catch (e: Exception) {
                MoeResult.Error("获取用户信息失败: ${e.message}")
            }
        }

    // ==========================================
    // 仓库操作
    // ==========================================
    
    override suspend fun getRepositories(provider: CloudProvider): MoeResult<List<Repository>> =
        withContext(dispatchers.io) {
            try {
                val token = tokenManager.getAccessToken(provider.name)
                    ?: return@withContext MoeResult.Error("未登录")
                
                val reposResponse = when (provider) {
                    CloudProvider.GITHUB -> gitHubApi.getUserRepos("Bearer $token")
                    CloudProvider.GITEE -> giteeApi.getUserRepos("Bearer $token")
                }
                
                if (reposResponse.isSuccessful) {
                    val repos = reposResponse.body()?.map { it.toDomain(provider) } ?: emptyList()
                    MoeResult.Success(repos)
                } else {
                    MoeResult.Error("获取仓库列表失败: ${reposResponse.message()}")
                }
            } catch (e: Exception) {
                MoeResult.Error("获取仓库列表失败: ${e.message}")
            }
        }

    override suspend fun createRepository(
        provider: CloudProvider,
        name: String,
        description: String?,
        isPrivate: Boolean
    ): MoeResult<Repository> =
        withContext(dispatchers.io) {
            try {
                val token = tokenManager.getAccessToken(provider.name)
                    ?: return@withContext MoeResult.Error("未登录")
                
                val request = CreateRepoRequest(
                    name = name,
                    description = description,
                    `private` = isPrivate
                )
                
                val repoResponse = when (provider) {
                    CloudProvider.GITHUB -> gitHubApi.createRepo("Bearer $token", request)
                    CloudProvider.GITEE -> giteeApi.createRepo("Bearer $token", request)
                }
                
                if (repoResponse.isSuccessful) {
                    val body = repoResponse.body() ?: return@withContext MoeResult.Error("响应为空")
                    val repo = body.toDomain(provider)
                    MoeResult.Success(repo)
                } else {
                    MoeResult.Error("创建仓库失败: ${repoResponse.message()}")
                }
            } catch (e: Exception) {
                MoeResult.Error("创建仓库失败: ${e.message}")
            }
        }

    override suspend fun getRepository(
        provider: CloudProvider,
        owner: String,
        name: String
    ): MoeResult<Repository> =
        withContext(dispatchers.io) {
            try {
                val token = tokenManager.getAccessToken(provider.name)
                    ?: return@withContext MoeResult.Error("未登录")
                
                // TODO: 实现获取单个仓库
                MoeResult.Error("未实现")
            } catch (e: Exception) {
                MoeResult.Error("获取仓库失败: ${e.message}")
            }
        }

    // ==========================================
    // 备份操作
    // ==========================================
    
    override suspend fun backupDatabase(
        provider: CloudProvider,
        repositoryName: String,
        databasePath: String,
        isIncremental: Boolean,
        onProgress: (Float) -> Unit
    ): MoeResult<BackupRecord> =
        withContext(dispatchers.io) {
            try {
                val token = tokenManager.getAccessToken(provider.name)
                    ?: return@withContext MoeResult.Error("未登录")
                
                val owner = cloudUserDao.getByProvider(provider.name)?.username
                    ?: return@withContext MoeResult.Error("无法获取用户信息")
                
                onProgress(0.1f)
                
                // 读取数据库文件
                val dbFile = java.io.File(databasePath)
                if (!dbFile.exists()) {
                    return@withContext MoeResult.Error("数据库文件不存在")
                }
                
                onProgress(0.2f)
                
                // 加密并压缩
                val encryptedData = if (true) { // TODO: 检查加密设置
                    val inputStream = dbFile.inputStream()
                    val outputStream = ByteArrayOutputStream()
                    
                    // 使用简单加密 (实际应使用 AES-GCM)
                    val key = EncryptionUtils.getOrCreateKey()
                    EncryptionUtils.encryptStream(inputStream, outputStream, key)
                    
                    outputStream.toByteArray()
                } else {
                    dbFile.readBytes()
                }
                
                onProgress(0.5f)
                
                // 上传到 Git
                val fileName = "backup_${System.currentTimeMillis()}.db"
                val content = Base64.getEncoder().encodeToString(encryptedData)
                
                val fileResponse = when (provider) {
                    CloudProvider.GITHUB -> {
                        gitHubApi.createOrUpdateFile(
                            token = "Bearer $token",
                            owner = owner,
                            repo = repositoryName,
                            path = "backups/$fileName",
                            request = CreateFileRequest(
                                message = "Backup: $fileName",
                                content = content
                            )
                        )
                    }
                    CloudProvider.GITEE -> {
                        giteeApi.createFile(
                            token = "Bearer $token",
                            owner = owner,
                            repo = repositoryName,
                            path = "backups/$fileName",
                            request = CreateFileRequest(
                                message = "Backup: $fileName",
                                content = content
                            )
                        )
                    }
                }
                
                onProgress(0.9f)
                
                if (fileResponse.isSuccessful) {
                    val record = BackupRecord(
                        id = UUID.randomUUID().toString(),
                        type = BackupType.DATABASE,
                        provider = provider,
                        repositoryName = repositoryName,
                        commitSha = fileResponse.body()?.sha,
                        commitMessage = "Backup: $fileName",
                        fileName = fileName,
                        fileSize = encryptedData.size.toLong(),
                        fileHash = EncryptionUtils.sha256(encryptedData),
                        status = SyncStatus.COMPLETED,
                        backupTime = Instant.now(),
                        createdAt = Instant.now(),
                        updatedAt = Instant.now()
                    )
                    
                    backupRecordDao.insert(record.toEntity())
                    
                    onProgress(1f)
                    
                    MoeResult.Success(record)
                } else {
                    MoeResult.Error("上传失败: ${fileResponse.message()}")
                }
            } catch (e: Exception) {
                MoeResult.Error("备份失败: ${e.message}")
            }
        }

    override suspend fun backupJson(
        provider: CloudProvider,
        repositoryName: String,
        jsonData: String,
        fileName: String,
        onProgress: (Float) -> Unit
    ): MoeResult<BackupRecord> =
        withContext(dispatchers.io) {
            try {
                val token = tokenManager.getAccessToken(provider.name)
                    ?: return@withContext MoeResult.Error("未登录")
                
                val owner = cloudUserDao.getByProvider(provider.name)?.username
                    ?: return@withContext MoeResult.Error("无法获取用户信息")
                
                onProgress(0.5f)
                
                val content = Base64.getEncoder().encodeToString(jsonData.toByteArray())
                
                val fileResponse = when (provider) {
                    CloudProvider.GITHUB -> {
                        gitHubApi.createOrUpdateFile(
                            token = "Bearer $token",
                            owner = owner,
                            repo = repositoryName,
                            path = "backups/$fileName",
                            request = CreateFileRequest(
                                message = "Backup: $fileName",
                                content = content
                            )
                        )
                    }
                    CloudProvider.GITEE -> {
                        giteeApi.createFile(
                            token = "Bearer $token",
                            owner = owner,
                            repo = repositoryName,
                            path = "backups/$fileName",
                            request = CreateFileRequest(
                                message = "Backup: $fileName",
                                content = content
                            )
                        )
                    }
                }
                
                onProgress(0.9f)
                
                if (fileResponse.isSuccessful) {
                    val record = BackupRecord(
                        id = UUID.randomUUID().toString(),
                        type = BackupType.JSON,
                        provider = provider,
                        repositoryName = repositoryName,
                        commitSha = fileResponse.body()?.sha,
                        commitMessage = "Backup: $fileName",
                        fileName = fileName,
                        fileSize = jsonData.toByteArray().size.toLong(),
                        fileHash = EncryptionUtils.sha256(jsonData.toByteArray()),
                        status = SyncStatus.COMPLETED,
                        backupTime = Instant.now(),
                        createdAt = Instant.now(),
                        updatedAt = Instant.now()
                    )
                    
                    backupRecordDao.insert(record.toEntity())
                    
                    onProgress(1f)
                    
                    MoeResult.Success(record)
                } else {
                    MoeResult.Error("上传失败: ${fileResponse.message()}")
                }
            } catch (e: Exception) {
                MoeResult.Error("备份JSON失败: ${e.message}")
            }
        }

    override suspend fun backupAttachments(
        provider: CloudProvider,
        repositoryName: String,
        attachments: List<Pair<String, InputStream>>,
        onProgress: (Float) -> Unit
    ): MoeResult<BackupRecord> =
        withContext(dispatchers.io) {
            // TODO: 实现附件备份
            MoeResult.Error("未实现")
        }

    // ==========================================
    // 恢复操作
    // ==========================================
    
    override suspend fun restoreDatabase(
        provider: CloudProvider,
        repositoryName: String,
        backupId: String,
        onProgress: (Float) -> Unit
    ): MoeResult<InputStream> =
        withContext(dispatchers.io) {
            try {
                val token = tokenManager.getAccessToken(provider.name)
                    ?: return@withContext MoeResult.Error("未登录")
                
                val record = backupRecordDao.getById(backupId)
                    ?: return@withContext MoeResult.Error("备份记录不存在")
                
                val owner = cloudUserDao.getByProvider(provider.name)?.username
                    ?: return@withContext MoeResult.Error("无法获取用户信息")
                
                onProgress(0.3f)
                
                val fileResponse = when (provider) {
                    CloudProvider.GITHUB -> {
                        gitHubApi.getFile(
                            token = "Bearer $token",
                            owner = owner,
                            repo = repositoryName,
                            path = "backups/${record.fileName}"
                        )
                    }
                    CloudProvider.GITEE -> {
                        giteeApi.getFile(
                            token = "Bearer $token",
                            owner = owner,
                            repo = repositoryName,
                            path = "backups/${record.fileName}"
                        )
                    }
                }
                
                onProgress(0.6f)
                
                if (fileResponse.isSuccessful) {
                    val fileData = fileResponse.body() ?: return@withContext MoeResult.Error("文件为空")
                    val content = fileData.content ?: return@withContext MoeResult.Error("文件内容为空")
                    
                    val decodedBytes = Base64.getDecoder().decode(content)
                    
                    // 解密
                    val decryptedBytes = if (true) { // TODO: 检查加密设置
                        val key = EncryptionUtils.getOrCreateKey()
                        val inputStream = ByteArrayInputStream(decodedBytes)
                        val outputStream = ByteArrayOutputStream()
                        EncryptionUtils.decryptStream(inputStream, outputStream, key)
                        outputStream.toByteArray()
                    } else {
                        decodedBytes
                    }
                    
                    onProgress(0.9f)
                    
                    MoeResult.Success(ByteArrayInputStream(decryptedBytes))
                } else {
                    MoeResult.Error("下载失败: ${fileResponse.message()}")
                }
            } catch (e: Exception) {
                MoeResult.Error("恢复失败: ${e.message}")
            }
        }

    override suspend fun restoreJson(
        provider: CloudProvider,
        repositoryName: String,
        backupId: String
    ): MoeResult<String> =
        withContext(dispatchers.io) {
            try {
                val token = tokenManager.getAccessToken(provider.name)
                    ?: return@withContext MoeResult.Error("未登录")
                
                val record = backupRecordDao.getById(backupId)
                    ?: return@withContext MoeResult.Error("备份记录不存在")
                
                val owner = cloudUserDao.getByProvider(provider.name)?.username
                    ?: return@withContext MoeResult.Error("无法获取用户信息")
                
                val fileResponse = when (provider) {
                    CloudProvider.GITHUB -> {
                        gitHubApi.getFile(
                            token = "Bearer $token",
                            owner = owner,
                            repo = repositoryName,
                            path = "backups/${record.fileName}"
                        )
                    }
                    CloudProvider.GITEE -> {
                        giteeApi.getFile(
                            token = "Bearer $token",
                            owner = owner,
                            repo = repositoryName,
                            path = "backups/${record.fileName}"
                        )
                    }
                }
                
                if (fileResponse.isSuccessful) {
                    val fileData = fileResponse.body() ?: return@withContext MoeResult.Error("文件为空")
                    val content = fileData.content ?: return@withContext MoeResult.Error("文件内容为空")
                    
                    val decodedBytes = Base64.getDecoder().decode(content)
                    MoeResult.Success(String(decodedBytes))
                } else {
                    MoeResult.Error("下载失败: ${fileResponse.message()}")
                }
            } catch (e: Exception) {
                MoeResult.Error("恢复JSON失败: ${e.message}")
            }
        }

    override suspend fun restoreAttachments(
        provider: CloudProvider,
        repositoryName: String,
        backupId: String,
        onProgress: (Float) -> Unit
    ): MoeResult<List<Pair<String, InputStream>>> =
        withContext(dispatchers.io) {
            // TODO: 实现附件恢复
            MoeResult.Error("未实现")
        }

    // ==========================================
    // 增量同步
    // ==========================================
    
    override suspend fun getLatestVersion(
        provider: CloudProvider,
        repositoryName: String
    ): MoeResult<VersionInfo> =
        withContext(dispatchers.io) {
            try {
                val token = tokenManager.getAccessToken(provider.name)
                    ?: return@withContext MoeResult.Error("未登录")
                
                val owner = cloudUserDao.getByProvider(provider.name)?.username
                    ?: return@withContext MoeResult.Error("无法获取用户信息")
                
                val commitsResponse = when (provider) {
                    CloudProvider.GITHUB -> {
                        gitHubApi.getCommits(
                            token = "Bearer $token",
                            owner = owner,
                            repo = repositoryName,
                            perPage = 1
                        )
                    }
                    CloudProvider.GITEE -> {
                        giteeApi.getCommits(
                            token = "Bearer $token",
                            owner = owner,
                            repo = repositoryName,
                            perPage = 1
                        )
                    }
                }
                
                if (commitsResponse.isSuccessful) {
                    val commit = commitsResponse.body()?.firstOrNull()
                        ?: return@withContext MoeResult.Error("没有提交记录")
                    
                    MoeResult.Success(VersionInfo(
                        version = 1, // TODO: 从 commit 解析版本号
                        commitSha = commit.sha,
                        commitMessage = commit.commit.message,
                        author = commit.commit.author.name,
                        date = Instant.parse(commit.commit.author.date),
                        changes = emptyList()
                    ))
                } else {
                    MoeResult.Error("获取版本失败: ${commitsResponse.message()}")
                }
            } catch (e: Exception) {
                MoeResult.Error("获取版本失败: ${e.message}")
            }
        }

    override suspend fun getChangedRecords(
        provider: CloudProvider,
        repositoryName: String,
        sinceVersion: Long
    ): MoeResult<List<VersionChange>> =
        withContext(dispatchers.io) {
            // TODO: 实现增量同步
            MoeResult.Success(emptyList())
        }

    // ==========================================
    // 版本管理
    // ==========================================
    
    override suspend fun getVersionHistory(
        provider: CloudProvider,
        repositoryName: String,
        limit: Int
    ): MoeResult<List<VersionInfo>> =
        withContext(dispatchers.io) {
            try {
                val token = tokenManager.getAccessToken(provider.name)
                    ?: return@withContext MoeResult.Error("未登录")
                
                val owner = cloudUserDao.getByProvider(provider.name)?.username
                    ?: return@withContext MoeResult.Error("无法获取用户信息")
                
                val commitsResponse = when (provider) {
                    CloudProvider.GITHUB -> {
                        gitHubApi.getCommits(
                            token = "Bearer $token",
                            owner = owner,
                            repo = repositoryName,
                            perPage = limit
                        )
                    }
                    CloudProvider.GITEE -> {
                        giteeApi.getCommits(
                            token = "Bearer $token",
                            owner = owner,
                            repo = repositoryName,
                            perPage = limit
                        )
                    }
                }
                
                if (commitsResponse.isSuccessful) {
                    val versions = commitsResponse.body()?.mapIndexed { index, commit ->
                        VersionInfo(
                            version = (commitsResponse.body()?.size ?: 0) - index,
                            commitSha = commit.sha,
                            commitMessage = commit.commit.message,
                            author = commit.commit.author.name,
                            date = Instant.parse(commit.commit.author.date),
                            changes = emptyList()
                        )
                    } ?: emptyList()
                    
                    MoeResult.Success(versions)
                } else {
                    MoeResult.Error("获取版本历史失败: ${commitsResponse.message()}")
                }
            } catch (e: Exception) {
                MoeResult.Error("获取版本历史失败: ${e.message}")
            }
        }

    override suspend fun restoreToVersion(
        provider: CloudProvider,
        repositoryName: String,
        version: Long
    ): MoeResult<Unit> =
        withContext(dispatchers.io) {
            // TODO: 实现版本恢复
            MoeResult.Error("未实现")
        }

    // ==========================================
    // 记录管理
    // ==========================================
    
    override suspend fun getBackupRecords(): Flow<List<BackupRecord>> {
        return backupRecordDao.getAllFlow().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getBackupRecordsByProvider(provider: CloudProvider): Flow<List<BackupRecord>> {
        return backupRecordDao.getByProviderFlow(provider.name).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getBackupRecord(id: String): MoeResult<BackupRecord> =
        withContext(dispatchers.io) {
            try {
                val entity = backupRecordDao.getById(id)
                    ?: return@withContext MoeResult.Error("备份记录不存在")
                MoeResult.Success(entity.toDomain())
            } catch (e: Exception) {
                MoeResult.Error("获取备份记录失败: ${e.message}")
            }
        }

    override suspend fun deleteBackupRecord(id: String): MoeResult<Unit> =
        withContext(dispatchers.io) {
            try {
                backupRecordDao.deleteById(id)
                MoeResult.Success(Unit)
            } catch (e: Exception) {
                MoeResult.Error("删除备份记录失败: ${e.message}")
            }
        }

    // ==========================================
    // 配置管理
    // ==========================================
    
    override suspend fun getBackupConfig(provider: CloudProvider): BackupConfig? =
        withContext(dispatchers.io) {
            val entity = backupConfigDao.getByProvider(provider.name) ?: return@withContext null
            entity.toDomain()
        }

    override suspend fun saveBackupConfig(config: BackupConfig): MoeResult<Unit> =
        withContext(dispatchers.io) {
            try {
                backupConfigDao.insert(config.toEntity())
                MoeResult.Success(Unit)
            } catch (e: Exception) {
                MoeResult.Error("保存配置失败: ${e.message}")
            }
        }

    override suspend fun getAutoBackupConfigs(): Flow<List<BackupConfig>> {
        return backupConfigDao.getAutoBackupConfigsFlow().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    // ==========================================
    // 自动备份
    // ==========================================
    
    override suspend fun checkAutoBackup(): MoeResult<List<BackupRecord>> =
        withContext(dispatchers.io) {
            try {
                val configs = backupConfigDao.getAutoBackupConfigs()
                val results = mutableListOf<BackupRecord>()
                
                for (config in configs) {
                    if (config.lastAutoBackupTime != null) {
                        val nextBackupTime = config.lastAutoBackupTime.plusMillis(config.autoBackupInterval)
                        if (Instant.now().isAfter(nextBackupTime)) {
                            // 需要执行自动备份
                            val result = performAutoBackup(config.toDomain())
                            if (result is MoeResult.Success) {
                                results.add(result.data)
                            }
                        }
                    }
                }
                
                MoeResult.Success(results)
            } catch (e: Exception) {
                MoeResult.Error("检查自动备份失败: ${e.message}")
            }
        }

    override suspend fun performAutoBackup(config: BackupConfig): MoeResult<BackupRecord> =
        withContext(dispatchers.io) {
            // TODO: 实现自动备份
            MoeResult.Error("未实现")
        }

    // ==========================================
    // 冲突解决
    // ==========================================
    
    override suspend fun getSyncState(): SyncState? =
        withContext(dispatchers.io) {
            val entity = syncStateDao.get() ?: return@withContext null
            entity.toDomain()
        }

    override suspend fun resolveConflict(
        strategy: ConflictStrategy,
        localData: Any?,
        remoteData: Any?
    ): MoeResult<Unit> =
        withContext(dispatchers.io) {
            // TODO: 实现冲突解决
            MoeResult.Success(Unit)
        }

    // ==========================================
    // 统计
    // ==========================================
    
    override suspend fun getStatistics(): MoeResult<BackupStatistics> =
        withContext(dispatchers.io) {
            try {
                val count = backupRecordDao.getCount()
                val totalSize = backupRecordDao.getTotalSize() ?: 0L
                
                val lastBackup = backupRecordDao.getLatest()
                val lastRestore = backupRecordDao.getLatest() // TODO: 获取最后恢复记录
                
                MoeResult.Success(BackupStatistics(
                    totalBackups = count,
                    totalSize = totalSize,
                    lastBackupTime = lastBackup?.backupTime,
                    lastRestoreTime = lastRestore?.restoreTime
                ))
            } catch (e: Exception) {
                MoeResult.Error("获取统计失败: ${e.message}")
            }
        }
}

// ==========================================
// 扩展函数 - 映射
// ==========================================

private fun GitHubRepoResponse.toDomain(provider: CloudProvider): Repository {
    return Repository(
        id = id.toString(),
        name = name,
        fullName = full_name,
        description = description,
        isPrivate = private,
        defaultBranch = default_branch,
        createdAt = Instant.parse(created_at),
        updatedAt = Instant.parse(updated_at),
        size = size,
        provider = provider
    )
}

private fun GiteeRepoResponse.toDomain(provider: CloudProvider): Repository {
    return Repository(
        id = id.toString(),
        name = name,
        fullName = full_name,
        description = description,
        isPrivate = private,
        defaultBranch = default_branch,
        createdAt = Instant.parse(created_at),
        updatedAt = Instant.parse(updated_at),
        size = size,
        provider = provider
    )
}

private fun BackupRecordEntity.toDomain(): BackupRecord {
    return BackupRecord(
        id = id,
        type = BackupType.valueOf(type),
        provider = CloudProvider.valueOf(provider),
        repositoryName = repositoryName,
        branch = branch,
        commitSha = commitSha,
        commitMessage = commitMessage,
        fileName = fileName,
        fileSize = fileSize,
        fileHash = fileHash,
        status = SyncStatus.valueOf(status),
        progress = progress,
        errorMessage = errorMessage,
        isIncremental = isIncremental,
        changesCount = changesCount,
        backupTime = backupTime,
        restoreTime = restoreTime,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

private fun BackupRecord.toEntity(): BackupRecordEntity {
    return BackupRecordEntity(
        id = id,
        type = type.name,
        provider = provider.name,
        repositoryName = repositoryName,
        branch = branch,
        commitSha = commitSha,
        commitMessage = commitMessage,
        fileName = fileName,
        fileSize = fileSize,
        fileHash = fileHash,
        status = status.name,
        progress = progress,
        errorMessage = errorMessage,
        isIncremental = isIncremental,
        changesCount = changesCount,
        backupTime = backupTime,
        restoreTime = restoreTime,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

private fun BackupConfigEntity.toDomain(): BackupConfig {
    return BackupConfig(
        provider = CloudProvider.valueOf(provider),
        repositoryName = repositoryName,
        branch = branch,
        backupType = BackupType.valueOf(backupType),
        autoBackup = autoBackup,
        autoBackupInterval = autoBackupInterval,
        lastAutoBackupTime = lastAutoBackupTime,
        encryptBackup = encryptBackup,
        includeAttachments = includeAttachments,
        maxBackupCount = maxBackupCount
    )
}

private fun BackupConfig.toEntity(): BackupConfigEntity {
    return BackupConfigEntity(
        id = UUID.randomUUID().toString(),
        provider = provider.name,
        repositoryName = repositoryName,
        branch = branch,
        backupType = backupType.name,
        autoBackup = autoBackup,
        autoBackupInterval = autoBackupInterval,
        lastAutoBackupTime = lastAutoBackupTime,
        encryptBackup = encryptBackup,
        encryptionKeyHash = null,
        includeAttachments = includeAttachments,
        maxBackupCount = maxBackupCount,
        createdAt = Instant.now(),
        updatedAt = Instant.now()
    )
}

private fun SyncStateEntity.toDomain(): SyncState {
    return SyncState(
        status = SyncStatus.valueOf(status),
        progress = progress,
        message = message,
        lastSyncTime = lastSyncTime,
        localVersion = localVersion,
        remoteVersion = remoteVersion,
        hasConflict = hasConflict
    )
}
