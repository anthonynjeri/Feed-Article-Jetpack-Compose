package com.devid_cda.feedarticlecomposeversion.features.login

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devid_cda.feedarticlecomposeversion.R
import com.devid_cda.feedarticlecomposeversion.repository.ArticlesRepository
import com.devid_cda.feedarticlecomposeversion.screens.Screen
import com.devid_cda.feedarticlecomposeversion.utils.MyPrefs
import com.devid_cda.feedarticlecomposeversion.utils.DataResource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject


data class LoginUiState(
    val username: String = "",
    val password: String = "",
    @StringRes val usernameError: Int? = null,
    @StringRes val passwordError: Int? = null,
    @StringRes val loginError: Int? = null
)

sealed class LoginUiEvent {
    data class OnUsernameChange(val username: String) : LoginUiEvent()
    data class OnPasswordChange(val password: String) : LoginUiEvent()
    data object OnLogin : LoginUiEvent()
    data object OnRegisterClick : LoginUiEvent()
    data object ClearErrorMessages : LoginUiEvent()
}

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val repository: ArticlesRepository,
    private val myPrefs: MyPrefs
) : ViewModel() {
    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState = _uiState.asStateFlow()

    private val _goToOtherScreen = MutableSharedFlow<String>()
    val goToOtherScreen = _goToOtherScreen.asSharedFlow()

    fun eventHandler(event: LoginUiEvent) {
        when (event) {
            is LoginUiEvent.OnUsernameChange -> _uiState.update { it.copy(username = event.username) }
            is LoginUiEvent.OnPasswordChange -> _uiState.update { it.copy(password = event.password) }
            is LoginUiEvent.OnLogin -> onSubmit()
            is LoginUiEvent.OnRegisterClick -> viewModelScope.launch {
                _goToOtherScreen.emit(Screen.Register.route)
            }

            is LoginUiEvent.ClearErrorMessages -> _uiState.update {
                it.copy(
                    usernameError = null,
                    passwordError = null,
                    loginError = null
                )
            }
        }
    }

    private fun onSubmit() {
        if (_uiState.value.username.isBlank()) {
            _uiState.update { it.copy(usernameError = R.string.error_username_required) }
            return
        }
        if (_uiState.value.password.isBlank()) {
            _uiState.update { it.copy(passwordError = R.string.error_password_required) }
            return
        }

        viewModelScope.launch {
            when (val response = repository.loginUser(
                _uiState.value.username,
                _uiState.value.password
            )) {
                is DataResource.Success -> {
                    _goToOtherScreen.emit(Screen.Main.route)
                }

                is DataResource.OnError -> {
                    _uiState.update { it.copy(loginError = response.errorMessage) }
                }
            }
        }
    }
}