package com.tecsup.neuromove.ui.home

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.tecsup.neuromove.databinding.ActivityHomeBinding
import com.tecsup.neuromove.ui.login.LoginActivity
import com.tecsup.neuromove.utils.SessionManager

class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding
    private lateinit var session: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        session = SessionManager(this)

        // Mostrar datos del usuario
        binding.tvBienvenida.text  = "¡Hola, ${session.getNombre()}! 👋"
        binding.tvEmail.text       = session.getEmail()
        binding.tvRol.text         = session.getRol()

        // Rol icon
        val rolIcon = when (session.getRol().lowercase()) {
            "fisioterapeuta"        -> "👨‍⚕️"
            "paciente"              -> "👶"
            "familiar del paciente" -> "👪"
            "investigador"          -> "🔬"
            else                    -> "👤"
        }
        binding.tvRolIcon.text = rolIcon

        // Cerrar sesión
        binding.btnLogout.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Cerrar sesión")
                .setMessage("¿Seguro que quieres salir?")
                .setPositiveButton("Sí, salir") { _, _ ->
                    session.cerrarSesion()
                    val intent = Intent(this, LoginActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    }
                    startActivity(intent)
                    finish()
                }
                .setNegativeButton("Cancelar", null)
                .show()
        }
    }
}
