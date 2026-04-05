package com.devid_cda.feedarticlecomposeversion.features.register

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devid_cda.feedarticlecomposeversion.R
import com.devid_cda.feedarticlecomposeversion.repository.ArticlesRepository
import com.devid_cda.feedarticlecomposeversion.screens.Screen
import com.devid_cda.feedarticlecomposeversion.utils.DataResource
import com.devid_cda.feedarticlecomposeversion.utils.isValidPassword
import com.devid_cda.feedarticlecomposeversion.utils.isValidUsername
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RegisterUiState(
    val login: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    @StringRes val loginError: Int? = null,
    @StringRes val passwordError: Int? = null,
    @StringRes val confirmPasswordError: Int? = null,
    @StringRes val registrationError: Int? = null
)

sealed class RegisterUiEvent {
    data class OnLoginInput(val login: String) : RegisterUiEvent()
    data class PasswordInput(val password: String) : RegisterUiEvent()
    data class ConfirmMdpInput(val confirmPassword: String) : RegisterUiEvent()
    data object OnRegister : RegisterUiEvent()
    data object ClearErrorMessages : RegisterUiEvent()
}

@HiltViewModel
class RegisterViewModel @Inject constructor(private val repository: ArticlesRepository) :
    ViewModel() {
    private var _uiState = MutableStateFlow(RegisterUiState())
    val uiState = _uiState.asStateFlow()

    private var _goToOtherScreen = MutableSharedFlow<Screen>()
    val goToOtherScreen = _goToOtherScreen.asSharedFlow()

    fun eventHandler(event: RegisterUiEvent) {
        when (event) {
            is RegisterUiEvent.OnLoginInput -> {
                _uiState.update {
                    it.copy(login = event.login)
                }
            }

            is RegisterUiEvent.PasswordInput -> {
                _uiState.update {
                    it.copy(password = event.password)
                }
            }

            is RegisterUiEvent.ConfirmMdpInput -> {
                _uiState.update {
                    it.copy(confirmPassword = event.confirmPassword)
                }
            }

            is RegisterUiEvent.OnRegister -> {
                register()
            }

            is RegisterUiEvent.ClearErrorMessages -> {
                _uiState.update {
                    it.copy(
                        loginError = null,
                        passwordError = null,
                        confirmPasswordError = null,
                        registrationError = null
                    )
                }
            }
        }
    }

    private fun register() {
        if (_uiState.value.login.isBlank()) {
            _uiState.update { it.copy(loginError = R.string.error_username_required) }
            return
        }
        if (_uiState.value.password.isBlank()) {
            _uiState.update { it.copy(passwordError = R.string.error_password_required) }
            return
        }
        if (_uiState.value.confirmPassword.isBlank()) {
            _uiState.update { it.copy(confirmPasswordError = R.string.error_confirm_password_required) }
            return
        }
        if (!_uiState.value.login.isValidUsername()) {
            _uiState.update { it.copy(loginError = R.string.error_invalid_username) }
            return
        }
        if (!_uiState.value.password.isValidPassword()) {
            _uiState.update { it.copy(passwordError = R.string.error_invalid_password) }
            return
        }
        if (_uiState.value.password != _uiState.value.confirmPassword) {
            _uiState.update { it.copy(confirmPasswordError = R.string.error_passwords_do_not_match) }
            return
        }

        viewModelScope.launch {
            val response = repository.createUser(_uiState.value.login, _uiState.value.password)

            when (response) {
                is DataResource.OnError -> {
                    _uiState.update {
                        it.copy(registrationError = response.errorMessage)
                    }
                }

                is DataResource.Success -> {
                    _goToOtherScreen.emit(Screen.Main)
                }
            }
        }
    }
}