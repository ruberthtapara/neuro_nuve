package com.tecsup.neuromove.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "usuarios")
data class Usuario(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val nombre: String,
    val email: String,
    val password: String,       // En producción usar hash (bcrypt). Aquí SHA-256.
    val rol: String,            // "paciente", "fisioterapeuta", "familia", "investigador"
    val institucion: String = "",
    val fechaRegistro: Long = System.currentTimeMillis()
)
