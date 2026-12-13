package com.example.dogapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dogapp.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _authSuccess = MutableLiveData(false)
    val authSuccess: LiveData<Boolean> = _authSuccess

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    fun areCredentialsValid(email: String, password: String): Boolean {
        val cleanEmail = email.trim()
        val cleanPassword = password.trim()
        return cleanEmail.isNotEmpty() &&
            cleanEmail.length <= MAX_EMAIL_LENGTH &&
            cleanPassword.isNotEmpty() &&
            cleanPassword.length <= MAX_PASSWORD_LENGTH &&
            cleanPassword.all { it.isDigit() }
    }

    fun login(email: String, password: String) {
        if (_isLoading.value == true) return
        if (!areCredentialsValid(email, password)) {
            _errorMessage.value = ERROR_LOGIN
            return
        }

        _isLoading.value = true
        _errorMessage.value = null

        viewModelScope.launch {
            try {
                val result = authRepository.login(email.trim(), password.trim())
                if (result.isSuccess) {
                    _authSuccess.value = true
                } else {
                    _errorMessage.value = ERROR_LOGIN
                }
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun register(email: String, password: String) {
        if (_isLoading.value == true) return
        if (!areCredentialsValid(email, password)) {
            _errorMessage.value = ERROR_REGISTER
            return
        }

        _isLoading.value = true
        _errorMessage.value = null

        viewModelScope.launch {
            try {
                val result = authRepository.register(email.trim(), password.trim())
                if (result.isSuccess) {
                    _authSuccess.value = true
                } else {
                    _errorMessage.value = ERROR_REGISTER
                }
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun onNavigationHandled() {
        _authSuccess.value = false
    }

    fun onErrorHandled() {
        _errorMessage.value = null
    }

    companion object {
        private const val MAX_EMAIL_LENGTH = 40
        private const val MAX_PASSWORD_LENGTH = 6
        private const val ERROR_LOGIN = "Login incorrecto"
        private const val ERROR_REGISTER = "Error en el registro"
    }
}
