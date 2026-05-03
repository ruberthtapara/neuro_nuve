package com.tecsup.neuromove.data.repository

import com.tecsup.neuromove.data.db.UsuarioDao
import com.tecsup.neuromove.data.model.Usuario
import com.tecsup.neuromove.utils.HashUtils

class UsuarioRepository(private val dao: UsuarioDao) {

    // Resultado tipado para login y registro
    sealed class AuthResult {
        data class Success(val usuario: Usuario) : AuthResult()
        data class Error(val mensaje: String)    : AuthResult()
    }

    // ── REGISTRO ────────────────────────────────────────────────────
    suspend fun registrar(
        nombre: String,
        email: String,
        password: String,
        rol: String,
        institucion: String
    ): AuthResult {

        // 1. Validar que el email no exista ya
        val existente = dao.buscarPorEmail(email.trim().lowercase())
        if (existente != null) {
            return AuthResult.Error("Ya existe una cuenta con ese correo.")
        }

        // 2. Hashear la contraseña antes de guardar
        val hash = HashUtils.sha256(password)

        // 3. Crear y guardar el usuario
        val nuevo = Usuario(
            nombre      = nombre.trim(),
            email       = email.trim().lowercase(),
            password    = hash,
            rol         = rol,
            institucion = institucion.trim()
        )

        val id = dao.insertar(nuevo)
        return if (id > 0) {
            AuthResult.Success(nuevo.copy(id = id.toInt()))
        } else {
            AuthResult.Error("No se pudo crear la cuenta. Intenta de nuevo.")
        }
    }

    // ── LOGIN ────────────────────────────────────────────────────────
    suspend fun login(email: String, password: String): AuthResult {
        val hash    = HashUtils.sha256(password)
        val usuario = dao.login(email.trim().lowercase(), hash)

        return if (usuario != null) {
            AuthResult.Success(usuario)
        } else {
            AuthResult.Error("Correo o contraseña incorrectos.")
        }
    }
}
