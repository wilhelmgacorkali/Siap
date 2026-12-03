package id.go.riau.rsjtampan.siap.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import id.go.riau.rsjtampan.siap.data.model.LoginResponse
import id.go.riau.rsjtampan.siap.data.repository.SiapRepository
import id.go.riau.rsjtampan.siap.ui.state.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LoginViewModel(
    private val repository: SiapRepository
) : ViewModel() {

    private val _loginState = MutableStateFlow<UiState<LoginResponse>>(UiState.Idle)
    val loginState: StateFlow<UiState<LoginResponse>> = _loginState.asStateFlow()

    fun login(nip: String, password: String) {
        if (nip.isBlank() || password.isBlank()) {
            _loginState.value = UiState.Error("NIP dan kata sandi wajib diisi.")
            return
        }

        _loginState.value = UiState.Loading
        viewModelScope.launch {
            repository.login(nip, password)
                .onSuccess { response ->
                    _loginState.value = UiState.Success(response)
                }
                .onFailure { error ->
                    _loginState.value = UiState.Error(error.message ?: "Login gagal.")
                }
        }
    }

    fun resetState() {
        _loginState.value = UiState.Idle
    }

    class Factory(private val repository: SiapRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return LoginViewModel(repository) as T
        }
    }
}
