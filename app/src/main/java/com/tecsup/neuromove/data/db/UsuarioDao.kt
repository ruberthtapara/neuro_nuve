package com.tecsup.neuromove.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.tecsup.neuromove.data.model.Usuario

@Dao
interface UsuarioDao {

    // Insertar usuario nuevo. Devuelve el ID generado, o -1 si falla.
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertar(usuario: Usuario): Long

    // Buscar por email (para verificar si ya existe al registrarse)
    @Query("SELECT * FROM usuarios WHERE email = :email LIMIT 1")
    suspend fun buscarPorEmail(email: String): Usuario?

    // Login: buscar por email Y contraseña (hash SHA-256)
    @Query("SELECT * FROM usuarios WHERE email = :email AND password = :passwordHash LIMIT 1")
    suspend fun login(email: String, passwordHash: String): Usuario?

    // Traer todos (útil para debug)
    @Query("SELECT * FROM usuarios ORDER BY fechaRegistro DESC")
    suspend fun todos(): List<Usuario>
}
