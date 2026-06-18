package com.moeteam.moeledger.backup.presentation

import com.moeteam.moeledger.backup.domain.model.*
import java.time.Instant

// ==========================================
// 主界面 UiState
// ==========================================

data class BackupMainUiState(
    val isLoggedIn: Boolean = false,
    val currentProvider: CloudProvider? = null,
    val currentUser: CloudUser? = null,
    val currentRepository: Repository? = null,
    val recentBackups: List<BackupRecord> = emptyList(),
    val statistics: BackupStatistics? = null,
    val syncState: SyncState? = null,
    val isSyncing: Boolean = false,
    val error: String? = null
)

// ==========================================
// OAuth 登录 UiState
// ==========================================

data class OAuthUiState(
    val isLoading: Boolean = false,
    val authorizationUrl: String? = null,
    val provider: CloudProvider? = null,
    val error: String? = null
)

// ==========================================
// 仓库选择 UiState
// ==========================================

data class RepositoryUiState(
    val isLoading: Boolean = false,
    val repositories: List<Repository> = emptyList(),
    val selectedRepository: Repository? = null,
    val showCreateDialog: Boolean = false,
    val newRepoName: String = "",
    val newRepoDescription: String = "",
    val newRepoIsPrivate: Boolean = false,
    val isCreating: Boolean = false,
    val error: String? = null
)

// ==========================================
// 备份 UiState
// ==========================================

data class BackupUiState(
    val isLoading: Boolean = false,
    val progress: BackupProgress? = null,
    val backupType: BackupType = BackupType.FULL,
    val encryptBackup: Boolean = true,
    val includeAttachments: Boolean = true,
    val lastBackupTime: Instant? = null,
    val lastBackupSize: Long = 0,
    val error: String? = null
)

// ==========================================
// 恢复 UiState
// ==========================================

data class RestoreUiState(
    val isLoading: Boolean = false,
    val progress: BackupProgress? = null,
    val availableVersions: List<VersionInfo> = emptyList(),
    val selectedVersion: VersionInfo? = null,
    val error: String? = null
)

// ==========================================
// 版本历史 UiState
// ==========================================

data class VersionHistoryUiState(
    val isLoading: Boolean = false,
    val versions: List<VersionInfo> = emptyList(),
    val selectedVersion: VersionInfo? = null,
    val error: String? = null
)

// ==========================================
// 设置 UiState
// ==========================================

data class BackupSettingsUiState(
    val autoBackupEnabled: Boolean = false,
    val autoBackupInterval: Long = 24 * 60 * 60 * 1000,
    val encryptBackup: Boolean = true,
    val includeAttachments: Boolean = true,
    val maxBackupCount: Int = 10,
    val lastAutoBackupTime: Instant? = null,
    val error: String? = null
)

// ==========================================
// 事件
// ==========================================

sealed interface BackupEvent {
    // 导航
    data object NavigateBack : BackupEvent
    data object NavigateToLogin : BackupEvent
    data object NavigateToRepository : BackupEvent
    data object NavigateToBackup : BackupEvent
    data object NavigateToRestore : BackupEvent
    data object NavigateToVersionHistory : BackupEvent
    data object NavigateToSettings : BackupEvent
    
    // 操作
    data class ShowToast(val message: String) : BackupEvent
    data class ShowError(val message: String) : BackupEvent
    data class ShowConfirmDialog(
        val title: String,
        val message: String,
        val onConfirm: () -> Unit
    ) : BackupEvent
    
    // OAuth
    data class OpenAuthorizationUrl(val url: String) : BackupEvent
    data object OAuthSuccess : BackupEvent
    data object OAuthCancelled : BackupEvent
    
    // 进度
    data class UpdateProgress(val progress: BackupProgress) : BackupEvent
}
