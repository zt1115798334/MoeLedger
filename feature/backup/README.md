# Backup Module - 云备份模块

## 目录结构

```
feature/backup/
├── build.gradle.kts
├── README.md
└── src/main/java/com/moeteam/moeledger/backup/
    ├── presentation/                          # 表现层
    │   ├── BackupUiState.kt                  # UI状态定义
    │   ├── BackupViewModel.kt                # ViewModel
    │   └── components/                       # 组件
    │
    ├── domain/                                # 领域层
    │   ├── model/
    │   │   └── BackupModels.kt               # 领域模型
    │   ├── repository/
    │   │   └── BackupRepository.kt           # Repository接口
    │   └── usecase/
    │       └── BackupUseCases.kt             # UseCase
    │
    ├── data/                                  # 数据层
    │   ├── local/
    │   │   ├── entity/
    │   │   │   └── BackupEntities.kt         # Room Entity
    │   │   └── dao/
    │   │       └── BackupDao.kt              # Room DAO
    │   ├── remote/
    │   │   ├── api/
    │   │   │   └── CloudApi.kt               # Retrofit API
    │   │   └── dto/
    │   │       └── CloudDtos.kt              # 网络DTO
    │   └── repository/
    │       └── BackupRepositoryImpl.kt       # Repository实现
    │
    ├── di/                                    # 依赖注入
    │   └── BackupModule.kt                   # Hilt Module
    │
    ├── util/                                  # 工具类
    │   └── EncryptionUtils.kt                # 加密工具
    │
    └── navigation/                            # 导航
        └── BackupNavigation.kt               # 导航图
```

## 功能模块

### 1. OAuth 登录

| 平台 | 认证方式 | 权限范围 |
|------|---------|---------|
| GitHub | OAuth 2.0 | repo |
| Gitee | OAuth 2.0 | repos |

### 2. 仓库操作

- 创建新仓库
- 选择已有仓库
- 查看仓库列表
- 仓库信息管理

### 3. 备份操作

| 备份类型 | 说明 | 格式 |
|---------|------|------|
| DATABASE | Room数据库 | 加密压缩 |
| JSON | 配置数据 | JSON |
| ATTACHMENTS | 图片附件 | 原始文件 |
| FULL | 完整备份 | 组合 |

### 4. 恢复操作

- 从备份恢复数据库
- 从备份恢复配置
- 从备份恢复附件
- 选择版本恢复

### 5. 增量同步

- 基于版本号同步
- 变更记录追踪
- 差异比较

### 6. 自动备份

- 可配置备份间隔
- 后台自动执行
- 备份历史管理

### 7. 冲突解决

| 策略 | 说明 |
|------|------|
| USE_LOCAL | 使用本地数据 |
| USE_REMOTE | 使用远程数据 |
| MERGE | 自动合并 |
| ASK_USER | 询问用户 |

### 8. 版本管理

- 版本历史查看
- 版本详情查看
- 回滚到指定版本

## 架构设计

### MVVM + Clean Architecture

```
┌─────────────────────────────────────────────┐
│                 Presentation Layer           │
│  ┌──────────┐    ┌──────────────┐          │
│  │   UI     │◄───│  ViewModel   │          │
│  │ (Compose)│    │  (StateFlow) │          │
│  └──────────┘    └──────┬───────┘          │
│                         │                   │
├─────────────────────────┼───────────────────┤
│                 Domain Layer                │
│  ┌──────────────┐    ┌──────────────┐      │
│  │   UseCase    │◄───│   Model      │      │
│  └──────┬───────┘    └──────────────┘      │
│         │                                   │
├─────────┼───────────────────────────────────┤
│                 Data Layer                   │
│  ┌──────────────┐    ┌──────────────┐      │
│  │ Repository   │───►│ Local/Remote │      │
│  │  Impl        │    │ DataSource   │      │
│  └──────────────┘    └──────────────┘      │
└─────────────────────────────────────────────┘
```

## 加密设计

### 加密流程

```
原始文件
    │
    ▼
读取文件
    │
    ▼
获取加密密钥 (Android Keystore)
    │
    ▼
AES-GCM 加密
    │
    ▼
Base64 编码
    │
    ▼
上传到 Git
```

### 解密流程

```
从 Git 下载
    │
    ▼
Base64 解码
    │
    ▼
AES-GCM 解密
    │
    ▼
写入文件
```

### 安全存储

- 使用 Android Keystore 管理密钥
- 使用 EncryptedSharedPreferences 存储 Token
- 敏感数据加密存储

## API 接口

### GitHub API

```kotlin
// OAuth
POST https://github.com/login/oauth/access_token

// 用户
GET https://api.github.com/user

// 仓库
GET https://api.github.com/user/repos
POST https://api.github.com/user/repos

// 文件
GET https://api.github.com/repos/{owner}/{repo}/contents/{path}
PUT https://api.github.com/repos/{owner}/{repo}/contents/{path}
DELETE https://api.github.com/repos/{owner}/{repo}/contents/{path}

// 提交
GET https://api.github.com/repos/{owner}/{repo}/commits
```

### Gitee API

```kotlin
// OAuth
POST https://gitee.com/oauth/token

// 用户
GET https://gitee.com/api/v5/user

// 仓库
GET https://gitee.com/api/v5/user/repos
POST https://gitee.com/api/v5/user/repos

// 文件
GET https://gitee.com/api/v5/repos/{owner}/{repo}/contents/{path}
POST https://gitee.com/api/v5/repos/{owner}/{repo}/contents/{path}
PUT https://gitee.com/api/v5/repos/{owner}/{repo}/contents/{path}
DELETE https://gitee.com/api/v5/repos/{owner}/{repo}/contents/{path}

// 提交
GET https://gitee.com/api/v5/repos/{owner}/{repo}/commits
```

## 数据模型

### BackupRecord

```kotlin
data class BackupRecord(
    val id: String,
    val type: BackupType,
    val provider: CloudProvider,
    val repositoryName: String,
    val branch: String,
    val commitSha: String?,
    val commitMessage: String?,
    val fileName: String,
    val fileSize: Long,
    val fileHash: String?,
    val status: SyncStatus,
    val backupTime: Instant?
)
```

### BackupConfig

```kotlin
data class BackupConfig(
    val provider: CloudProvider,
    val repositoryName: String,
    val branch: String,
    val backupType: BackupType,
    val autoBackup: Boolean,
    val autoBackupInterval: Long,
    val encryptBackup: Boolean,
    val includeAttachments: Boolean,
    val maxBackupCount: Int
)
```

## 导航

```kotlin
// 路由定义
object BackupRoutes {
    const val BACKUP_MAIN = "backup"
    const val BACKUP_LOGIN = "backup/login"
    const val BACKUP_REPOSITORY = "backup/repository"
    const val BACKUP_CREATE = "backup/create"
    const val BACKUP_RESTORE = "backup/restore"
    const val BACKUP_HISTORY = "backup/history"
    const val BACKUP_SETTINGS = "backup/settings"
}

// 导航扩展函数
fun NavController.navigateToBackup() {
    navigate(BackupRoutes.BACKUP_MAIN)
}

fun NavController.navigateToBackupLogin() {
    navigate(BackupRoutes.BACKUP_LOGIN)
}

fun NavController.navigateToBackupRepository() {
    navigate(BackupRoutes.BACKUP_REPOSITORY)
}
```

## 配置

### BuildConfig

在 `gradle.properties` 中配置:

```properties
GITHUB_CLIENT_ID=your_github_client_id
GITHUB_CLIENT_SECRET=your_github_client_secret
GITHUB_REDIRECT_URI=moeledger://oauth/callback/github

GITEE_CLIENT_ID=your_gitee_client_id
GITEE_CLIENT_SECRET=your_gitee_client_secret
GITEE_REDIRECT_URI=moeledger://oauth/callback/gitee
```

### AndroidManifest.xml

```xml
<activity
    android:name=".backup.OAuthCallbackActivity"
    android:exported="true">
    <intent-filter>
        <action android:name="android.intent.action.VIEW" />
        <category android:name="android.intent.category.DEFAULT" />
        <category android:name="android.intent.category.BROWSABLE" />
        <data
            android:scheme="moeledger"
            android:host="oauth"
            android:pathPrefix="/callback" />
    </intent-filter>
</activity>
```

## 测试

### 单元测试

```kotlin
class BackupRepositoryTest {
    private lateinit var repository: BackupRepository
    private lateinit var gitHubApi: GitHubApi
    private lateinit var tokenManager: TokenManager
    
    @Before
    fun setup() {
        gitHubApi = mock()
        tokenManager = mock()
        repository = BackupRepositoryImpl(mock(), gitHubApi, mock(), mock(), mock(), mock(), mock(), mock(), tokenManager, mock())
    }
    
    @Test
    fun `exchange code for token success`() = runTest {
        whenever(gitHubApi.getAccessToken(any(), any(), any(), any())).thenReturn(
            Response.success(GitHubTokenResponse(access_token = "test_token"))
        )
        whenever(tokenManager.saveToken(any(), any())).then { }
        
        val result = repository.exchangeCodeForToken(CloudProvider.GITHUB, "test_code")
        
        assertTrue(result is MoeResult.Success)
    }
}
```

## 注意事项

1. **Token 安全**: Token 使用 EncryptedSharedPreferences 存储
2. **密钥管理**: 使用 Android Keystore 管理加密密钥
3. **网络请求**: 使用协程异步处理网络请求
4. **错误处理**: 完善的错误处理和用户提示
5. **大文件**: 分块上传大文件
6. **重试机制**: 网络失败自动重试
