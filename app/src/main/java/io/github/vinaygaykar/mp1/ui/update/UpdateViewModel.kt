package io.github.vinaygaykar.mp1.ui.update

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.vinaygaykar.mp1.data.network.GitHubReleaseService
import io.github.vinaygaykar.mp1.utils.VersionUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface UpdateUiState {
    object Idle : UpdateUiState
    data class UpdateAvailable(
        val tagName: String,
        val downloadUrl: String,
    ) : UpdateUiState
}

@HiltViewModel
class UpdateViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val gitHubReleaseService: GitHubReleaseService,
) : ViewModel() {

    private val _updateState = MutableStateFlow<UpdateUiState>(UpdateUiState.Idle)
    val updateState: StateFlow<UpdateUiState> = _updateState.asStateFlow()

    private val _availableUpdate = MutableStateFlow<UpdateUiState.UpdateAvailable?>(null)
    val availableUpdate: StateFlow<UpdateUiState.UpdateAvailable?> = _availableUpdate.asStateFlow()

    private val _isDialogVisible = MutableStateFlow(false)
    val isDialogVisible: StateFlow<Boolean> = _isDialogVisible.asStateFlow()

    init {
        checkForUpdate()
    }

    fun checkForUpdate() {
        viewModelScope.launch {
            runCatching {
                gitHubReleaseService.getLatestRelease()
            }.onSuccess { (tagName, htmlUrl) ->
                val currentVersion = getCurrentVersionName()
                if (VersionUtils.isUpdateAvailable(currentVersion, tagName)) {
                    val info = UpdateUiState.UpdateAvailable(
                        tagName = tagName,
                        downloadUrl = htmlUrl,
                    )
                    _updateState.value = info
                    _availableUpdate.value = info
                    _isDialogVisible.value = true
                }
            }
        }
    }

    fun dismissUpdate() {
        _isDialogVisible.value = false
        _updateState.value = UpdateUiState.Idle
    }

    fun showUpdateDialog() {
        val current = _availableUpdate.value
        if (current != null) {
            _updateState.value = current
            _isDialogVisible.value = true
        }
    }

    private fun getCurrentVersionName(): String {
        return runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName
        }.getOrNull() ?: "1.0"
    }
}
