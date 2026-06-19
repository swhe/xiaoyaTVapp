package com.xiaoya.alisttv.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.xiaoya.alisttv.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LoginUiState(
    val serverUrl: String = "",
    val username: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private val _loginSuccess = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val loginSuccess: SharedFlow<Unit> = _loginSuccess.asSharedFlow()

    init {
        viewModelScope.launch {
            val savedUrl = authRepository.getServerUrl()
            val savedUsername = authRepository.getUsername()
            val savedPassword = authRepository.getPassword()
            _uiState.update {
                it.copy(
                    serverUrl = savedUrl.orEmpty(),
                    username = savedUsername.orEmpty(),
                    password = savedPassword.orEmpty()
                )
            }
        }
    }

    fun onServerUrlChange(value: String) {
        _uiState.update { it.copy(serverUrl = value, error = null) }
        viewModelScope.launch { authRepository.saveServerUrl(value.trim()) }
    }

    fun onUsernameChange(value: String) {
        _uiState.update { it.copy(username = value, error = null) }
        viewModelScope.launch { authRepository.saveCredentials(value, _uiState.value.password) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, error = null) }
        viewModelScope.launch { authRepository.saveCredentials(_uiState.value.username, value) }
    }

    fun login() {
        val state = _uiState.value
        if (state.serverUrl.isBlank() || state.username.isBlank() || state.password.isBlank()) {
            _uiState.update { it.copy(error = "请填写所有字段") }
            return
        }
        _uiState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            val result = authRepository.login(
                serverUrl = state.serverUrl,
                username = state.username.trim(),
                password = state.password
            )
            result.onSuccess {
                _uiState.update { it.copy(isLoading = false) }
                _loginSuccess.tryEmit(Unit)
            }.onFailure { e ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "登录失败"
                    )
                }
            }
        }
    }
}