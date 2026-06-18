package com.moeteam.moeledger.backup.presentation

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.moeteam.moeledger.common.result.MoeResult
import com.moeteam.moeledger.common.dispatcher.MoeDispatcher
import com.moeteam.moeledger.backup.domain.model.*
import com.moeteam.moeledger.backup.domain.usecase.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

// ==========================================
// ViewModel
// ==========================================

@HiltViewModel
class BackupViewModel @Inject constructor(
    application: Application,
    private val getAuthorizationUrl: GetAuthorizationUrlUseCase,
    private val exchangeCodeForToken: ExchangeCodeForTokenUseCase,
    private val logout: LogoutUseCase,
    private val checkLoginStatus: CheckLoginStatusUseCase,
    private val getCurrentUser: GetCurrentUserUseCase,
    private val getRepositories: GetRepositoriesUseCase,
    private val createRepository: CreateRepositoryUseCase,
    private val backupDatabase: BackupDatabaseUseCase,
    private val restoreDatabase: RestoreDatabaseUseCase,
    private val getVersionHistory: GetVersionHistoryUseCase,
    private val restoreToVersion: RestoreToVersionUseCase,
    private val getBackupRecords: GetBackupRecordsUseCase,
    private val deleteBackupRecord: DeleteBackupRecordUseCase,
    private val getBackupConfig: GetBackupConfigUseCase,
    private val saveBackupConfig: SaveBackupConfigUseCase,
    private val getAutoBackupConfigs: GetAutoBackupConfigsUseCase,
    private val checkAutoBackup: CheckAutoBackupUseCase,
    private val performAutoBackup: PerformAutoBackupUseCase,
    private val getBackupStatistics: GetBackupStatisticsUseCase,
    private val getSyncState: GetSyncStateUseCase,
    private val resolveConflict: ResolveConflictUseCase,
    private val fullBackup: FullBackupUseCase,
    private val dispatchers: MoeDispatcher
) : AndroidViewModel(application) {

    private val context = application.applicationContext

    // ==========================================
    // 状态
    // ==========================================
    
    private val _mainUiState = MutableStateFlow(BackupMainUiState())
    val mainUiState: StateFlow<BackupMainUiState> = _mainUiState.asStateFlow()

    private val _oauthUiState = MutableStateFlow(OAuthUiState())
    val oauthUiState: StateFlow<OAuthUiState> = _oauthUiState.asStateFlow()

    private val _repositoryUiState = MutableStateFlow(RepositoryUiState())
    val repositoryUiState: StateFlow<RepositoryUiState> = _repositoryUiState.asStateFlow()

    private val _backupUiState = MutableStateFlow(BackupUiState())
    val backupUiState: StateFlow<BackupUiState> = _backupUiState.asStateFlow()

    private val _restoreUiState = MutableStateFlow(RestoreUiState())
    val restoreUiState: StateFlow<RestoreUiState> = _restoreUiState.asStateFlow()

    private val _versionHistoryUiState = MutableStateFlow(VersionHistoryUiState())
    val versionHistoryUiState: StateFlow<VersionHistoryUiState> = _versionHistoryUiState.asStateFlow()

    private val _settingsUiState = MutableStateFlow(BackupSettingsUiState())
    val settingsUiState: StateFlow<BackupSettingsUiState> = _settingsUiState.asStateFlow()

    // ==========================================
    // 事件
    // ==========================================
    
    private val _events = MutableSharedFlow<BackupEvent>()
    val events: SharedFlow<BackupEvent> = _events.asSharedFlow()

    // ==========================================
    // 初始化
    // ==========================================
    
    init {
        checkLoginStatus()
        loadBackupRecords()
        loadStatistics()
        checkAutoBackup()
    }

    // ==========================================
    // 登录状态检查
    // ==========================================
    
    private fun checkLoginStatus() {
        viewModelScope.launch(dispatchers.io) {
            val githubLoggedIn = checkLoginStatus(CloudProvider.GITHUB)
            val giteeLoggedIn = checkLoginStatus(CloudProvider.GITEE)
            
            val provider = when {
                githubLoggedIn -> CloudProvider.GITHUB
                giteeLoggedIn -> CloudProvider.GITEE
                else -> null
            }
            
            _mainUiState.update { it.copy(isLoggedIn = provider != null, currentProvider = provider) }
            
            if (provider != null) {
                loadCurrentUser(provider)
            }
        }
    }

    private fun loadCurrentUser(provider: CloudProvider) {
        viewModelScope.launch(dispatchers.io) {
            when (val result = getCurrentUser(provider)) {
                is MoeResult.Success -> {
                    _mainUiState.update { it.copy(currentUser = result.data) }
                }
                is MoeResult.Error -> {
                    _events.emit(BackupEvent.ShowError(result.message))
                }
            }
        }
    }

    // ==========================================
    // OAuth 操作
    // ==========================================
    
    fun startOAuthLogin(provider: CloudProvider) {
        viewModelScope.launch(dispatchers.io) {
            _oauthUiState.update { it.copy(isLoading = true, provider = provider) }
            
            when (val result = getAuthorizationUrl(provider)) {
                is MoeResult.Success -> {
                    _oauthUiState.update { it.copy(isLoading = false, authorizationUrl = result.data) }
                    _events.emit(BackupEvent.OpenAuthorizationUrl(result.data))
                }
                is MoeResult.Error -> {
                    _oauthUiState.update { it.copy(isLoading = false, error = result.message) }
                    _events.emit(BackupEvent.ShowError(result.message))
                }
            }
        }
    }

    fun handleOAuthCallback(code: String, provider: CloudProvider) {
        viewModelScope.launch(dispatchers.io) {
            _oauthUiState.update { it.copy(isLoading = true) }
            
            when (val result = exchangeCodeForToken(provider, code)) {
                is MoeResult.Success -> {
                    _oauthUiState.update { it.copy(isLoading = false) }
                    _mainUiState.update { 
                        it.copy(isLoggedIn = true, currentProvider = provider) 
                    }
                    _events.emit(BackupEvent.OAuthSuccess)
                    loadCurrentUser(provider)
                    loadBackupRecords()
                }
                is MoeResult.Error -> {
                    _oauthUiState.update { it.copy(isLoading = false, error = result.message) }
                    _events.emit(BackupEvent.ShowError(result.message))
                }
            }
        }
    }

    fun logout() {
        viewModelScope.launch(dispatchers.io) {
            val provider = _mainUiState.value.currentProvider ?: return@launch
            
            when (val result = logout(provider)) {
                is MoeResult.Success -> {
                    _mainUiState.update { 
                        it.copy(isLoggedIn = false, currentProvider = null, currentUser = null) 
                    }
                    _events.emit(BackupEvent.ShowToast("已退出登录"))
                }
                is MoeResult.Error -> {
                    _events.emit(BackupEvent.ShowError(result.message))
                }
            }
        }
    }

    // ==========================================
    // 仓库操作
    // ==========================================
    
    fun loadRepositories() {
        viewModelScope.launch(dispatchers.io) {
            val provider = _mainUiState.value.currentProvider ?: return@launch
            
            _repositoryUiState.update { it.copy(isLoading = true) }
            
            when (val result = getRepositories(provider)) {
                is MoeResult.Success -> {
                    _repositoryUiState.update { 
                        it.copy(isLoading = false, repositories = result.data) 
                    }
                }
                is MoeResult.Error -> {
                    _repositoryUiState.update { it.copy(isLoading = false, error = result.message) }
                    _events.emit(BackupEvent.ShowError(result.message))
                }
            }
        }
    }

    fun selectRepository(repository: Repository) {
        _repositoryUiState.update { it.copy(selectedRepository = repository) }
        _mainUiState.update { it.copy(currentRepository = repository) }
    }

    fun createNewRepository() {
        val state = _repositoryUiState.value
        if (state.newRepoName.isBlank()) {
            _repositoryUiState.update { it.copy(error = "仓库名称不能为空") }
            return
        }
        
        viewModelScope.launch(dispatchers.io) {
            val provider = _mainUiState.value.currentProvider ?: return@launch
            
            _repositoryUiState.update { it.copy(isCreating = true) }
            
            when (val result = createRepository(
                provider, 
                state.newRepoName, 
                state.newRepoDescription.ifBlank { null },
                state.newRepoIsPrivate
            )) {
                is MoeResult.Success -> {
                    _repositoryUiState.update { 
                        it.copy(
                            isCreating = false, 
                            showCreateDialog = false,
                            selectedRepository = result.data
                        ) 
                    }
                    _mainUiState.update { it.copy(currentRepository = result.data) }
                    _events.emit(BackupEvent.ShowToast("仓库创建成功"))
                }
                is MoeResult.Error -> {
                    _repositoryUiState.update { it.copy(isCreating = false, error = result.message) }
                    _events.emit(BackupEvent.ShowError(result.message))
                }
            }
        }
    }

    // ==========================================
    // 备份操作
    // ==========================================
    
    fun startBackup(databasePath: String) {
        val provider = _mainUiState.value.currentProvider ?: return
        val repository = _mainUiState.value.currentRepository ?: return
        val state = _backupUiState.value
        
        viewModelScope.launch(dispatchers.io) {
            _backupUiState.update { it.copy(isLoading = true) }
            
            val result = fullBackup(
                FullBackupUseCase.Params(
                    provider = provider,
                    repositoryName = repository.name,
                    databasePath = databasePath,
                    backupType = state.backupType,
                    encryptBackup = state.encryptBackup,
                    includeAttachments = state.includeAttachments
                ),
                onProgress = { progress ->
                    _backupUiState.update { it.copy(progress = progress) }
                    viewModelScope.launch {
                        _events.emit(BackupEvent.UpdateProgress(progress))
                    }
                }
            )
            
            _backupUiState.update { it.copy(isLoading = false, progress = null) }
            
            when (result) {
                is MoeResult.Success -> {
                    _events.emit(BackupEvent.ShowToast("备份成功"))
                    loadBackupRecords()
                    loadStatistics()
                }
                is MoeResult.Error -> {
                    _events.emit(BackupEvent.ShowError(result.message))
                }
            }
        }
    }

    // ==========================================
    // 恢复操作
    // ==========================================
    
    fun startRestore(backupRecord: BackupRecord, outputPath: String) {
        viewModelScope.launch(dispatchers.io) {
            val provider = _mainUiState.value.currentProvider ?: return@launch
            
            _restoreUiState.update { it.copy(isLoading = true) }
            
            val result = restoreDatabase(
                RestoreDatabaseUseCase.Params(
                    provider = provider,
                    repositoryName = backupRecord.repositoryName,
                    backupId = backupRecord.id
                ),
                onProgress = { progress ->
                    _restoreUiState.update { it.copy(progress = progress) }
                }
            )
            
            _restoreUiState.update { it.copy(isLoading = false, progress = null) }
            
            when (result) {
                is MoeResult.Success -> {
                    // 保存恢复的文件
                    val inputStream = result.data
                    // TODO: 写入到 outputPath
                    _events.emit(BackupEvent.ShowToast("恢复成功"))
                }
                is MoeResult.Error -> {
                    _events.emit(BackupEvent.ShowError(result.message))
                }
            }
        }
    }

    // ==========================================
    // 版本历史
    // ==========================================
    
    fun loadVersionHistory() {
        viewModelScope.launch(dispatchers.io) {
            val provider = _mainUiState.value.currentProvider ?: return@launch
            val repository = _mainUiState.value.currentRepository ?: return@launch
            
            _versionHistoryUiState.update { it.copy(isLoading = true) }
            
            when (val result = getVersionHistory(provider, repository.name)) {
                is MoeResult.Success -> {
                    _versionHistoryUiState.update { 
                        it.copy(isLoading = false, versions = result.data) 
                    }
                }
                is MoeResult.Error -> {
                    _versionHistoryUiState.update { it.copy(isLoading = false, error = result.message) }
                    _events.emit(BackupEvent.ShowError(result.message))
                }
            }
        }
    }

    fun restoreToVersion(version: VersionInfo) {
        viewModelScope.launch(dispatchers.io) {
            val provider = _mainUiState.value.currentProvider ?: return@launch
            val repository = _mainUiState.value.currentRepository ?: return@launch
            
            _restoreUiState.update { it.copy(isLoading = true) }
            
            when (val result = restoreToVersion(provider, repository.name, version.version)) {
                is MoeResult.Success -> {
                    _restoreUiState.update { it.copy(isLoading = false) }
                    _events.emit(BackupEvent.ShowToast("恢复到版本 ${version.version} 成功"))
                }
                is MoeResult.Error -> {
                    _restoreUiState.update { it.copy(isLoading = false) }
                    _events.emit(BackupEvent.ShowError(result.message))
                }
            }
        }
    }

    // ==========================================
    // 记录管理
    // ==========================================
    
    private fun loadBackupRecords() {
        viewModelScope.launch(dispatchers.io) {
            getBackupRecords().catch { e ->
                _events.emit(BackupEvent.ShowError(e.message ?: "加载记录失败"))
            }.onEach { records ->
                _mainUiState.update { it.copy(recentBackups = records.take(5)) }
            }.launchIn(viewModelScope)
        }
    }

    fun deleteBackupRecord(id: String) {
        viewModelScope.launch(dispatchers.io) {
            when (val result = deleteBackupRecord(id)) {
                is MoeResult.Success -> {
                    _events.emit(BackupEvent.ShowToast("删除成功"))
                    loadBackupRecords()
                    loadStatistics()
                }
                is MoeResult.Error -> {
                    _events.emit(BackupEvent.ShowError(result.message))
                }
            }
        }
    }

    // ==========================================
    // 统计
    // ==========================================
    
    private fun loadStatistics() {
        viewModelScope.launch(dispatchers.io) {
            when (val result = getBackupStatistics()) {
                is MoeResult.Success -> {
                    _mainUiState.update { it.copy(statistics = result.data) }
                }
                is MoeResult.Error -> { /* 忽略 */ }
            }
        }
    }

    // ==========================================
    // 自动备份
    // ==========================================
    
    private fun checkAutoBackup() {
        viewModelScope.launch(dispatchers.io) {
            when (val result = checkAutoBackup()) {
                is MoeResult.Success -> {
                    // 执行自动备份
                    result.data.forEach { record ->
                        performAutoBackupForConfig(record)
                    }
                }
                is MoeResult.Error -> { /* 忽略 */ }
            }
        }
    }

    private fun performAutoBackupForConfig(record: BackupRecord) {
        viewModelScope.launch(dispatchers.io) {
            // TODO: 执行自动备份
        }
    }

    // ==========================================
    // 设置
    // ==========================================
    
    fun updateSettings(
        autoBackupEnabled: Boolean? = null,
        autoBackupInterval: Long? = null,
        encryptBackup: Boolean? = null,
        includeAttachments: Boolean? = null,
        maxBackupCount: Int? = null
    ) {
        val current = _settingsUiState.value
        val provider = _mainUiState.value.currentProvider ?: return
        
        val config = BackupConfig(
            provider = provider,
            repositoryName = _mainUiState.value.currentRepository?.name ?: "",
            autoBackup = autoBackupEnabled ?: current.autoBackupEnabled,
            autoBackupInterval = autoBackupInterval ?: current.autoBackupInterval,
            encryptBackup = encryptBackup ?: current.encryptBackup,
            includeAttachments = includeAttachments ?: current.includeAttachments,
            maxBackupCount = maxBackupCount ?: current.maxBackupCount
        )
        
        viewModelScope.launch(dispatchers.io) {
            when (val result = saveBackupConfig(config)) {
                is MoeResult.Success -> {
                    _settingsUiState.update { state ->
                        state.copy(
                            autoBackupEnabled = config.autoBackup,
                            autoBackupInterval = config.autoBackupInterval,
                            encryptBackup = config.encryptBackup,
                            includeAttachments = config.includeAttachments,
                            maxBackupCount = config.maxBackupCount
                        )
                    }
                }
                is MoeResult.Error -> {
                    _events.emit(BackupEvent.ShowError(result.message))
                }
            }
        }
    }

    // ==========================================
    // 冲突解决
    // ==========================================
    
    fun resolveSyncConflict(strategy: ConflictStrategy) {
        viewModelScope.launch(dispatchers.io) {
            when (val result = resolveConflict(strategy, null, null)) {
                is MoeResult.Success -> {
                    _events.emit(BackupEvent.ShowToast("冲突解决成功"))
                    loadStatistics()
                }
                is MoeResult.Error -> {
                    _events.emit(BackupEvent.ShowError(result.message))
                }
            }
        }
    }
}
