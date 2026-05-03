package com.tecsup.neuromove.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.tecsup.neuromove.data.db.NeuroMoveDatabase
import com.tecsup.neuromove.data.model.Usuario
import com.tecsup.neuromove.data.repository.UsuarioRepository
import kotlinx.coroutines.launch

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = UsuarioRepository(
        NeuroMoveDatabase.getInstance(application).usuarioDao()
    )

    // Estado de UI para Login
    private val _loginState = MutableLiveData<AuthUiState>()
    val loginState: LiveData<AuthUiState> = _loginState

    // Estado de UI para Register
    private val _registerState = MutableLiveData<AuthUiState>()
    val registerState: LiveData<AuthUiState> = _registerState

    // ── LOGIN ──────────────────────────────────────────────────────
    fun login(email: String, password: String) {
        if (!validarLoginCampos(email, password)) return
        _loginState.value = AuthUiState.Loading

        viewModelScope.launch {
            val result = repo.login(email, password)
            _loginState.value = when (result) {
                is UsuarioRepository.AuthResult.Success -> AuthUiState.Success(result.usuario)
                is UsuarioRepository.AuthResult.Error   -> AuthUiState.Error(result.mensaje)
            }
        }
    }

    // ── REGISTRO ───────────────────────────────────────────────────
    fun registrar(
        nombre: String,
        email: String,
        password: String,
        confirmar: String,
        rol: String,
        institucion: String
    ) {
        if (!validarRegistroCampos(nombre, email, password, confirmar, rol)) return
        _registerState.value = AuthUiState.Loading

        viewModelScope.launch {
            val result = repo.registrar(nombre, email, password, rol, institucion)
            _registerState.value = when (result) {
                is UsuarioRepository.AuthResult.Success -> AuthUiState.Success(result.usuario)
                is UsuarioRepository.AuthResult.Error   -> AuthUiState.Error(result.mensaje)
            }
        }
    }

    // ── Validaciones ───────────────────────────────────────────────
    private fun validarLoginCampos(email: String, password: String): Boolean {
        if (email.isBlank()) {
            _loginState.value = AuthUiState.Error("Ingresa tu correo electrónico.")
            return false
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            _loginState.value = AuthUiState.Error("El correo no tiene un formato válido.")
            return false
        }
        if (password.isBlank()) {
            _loginState.value = AuthUiState.Error("Ingresa tu contraseña.")
            return false
        }
        return true
    }

    private fun validarRegistroCampos(
        nombre: String, email: String,
        password: String, confirmar: String, rol: String
    ): Boolean {
        if (nombre.isBlank()) {
            _registerState.value = AuthUiState.Error("Ingresa tu nombre completo.")
            return false
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            _registerState.value = AuthUiState.Error("El correo no tiene un formato válido.")
            return false
        }
        if (password.length < 8) {
            _registerState.value = AuthUiState.Error("La contraseña debe tener al menos 8 caracteres.")
            return false
        }
        if (password != confirmar) {
            _registerState.value = AuthUiState.Error("Las contraseñas no coinciden.")
            return false
        }
        if (rol.isBlank()) {
            _registerState.value = AuthUiState.Error("Selecciona tu tipo de cuenta.")
            return false
        }
        return true
    }

    fun resetLoginState()    { _loginState.value    = AuthUiState.Idle }
    fun resetRegisterState() { _registerState.value = AuthUiState.Idle }
}

// Estados posibles de la UI
sealed class AuthUiState {
    object Idle                          : AuthUiState()
    object Loading                       : AuthUiState()
    data class Success(val user: Usuario): AuthUiState()
    data class Error(val msg: String)    : AuthUiState()
}
