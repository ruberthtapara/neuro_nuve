package com.tecsup.neuromove.ui.login

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.snackbar.Snackbar
import com.tecsup.neuromove.databinding.ActivityLoginBinding
import com.tecsup.neuromove.ui.AuthUiState
import com.tecsup.neuromove.ui.AuthViewModel
import com.tecsup.neuromove.ui.home.HomeActivity
import com.tecsup.neuromove.ui.register.RegisterActivity
import com.tecsup.neuromove.utils.SessionManager

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val viewModel: AuthViewModel by viewModels()
    private lateinit var session: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        session = SessionManager(this)

        setupListeners()
        observeViewModel()
    }

    private fun setupListeners() {
        // Botón iniciar sesión
        binding.btnLogin.setOnClickListener {
            val email    = binding.etEmail.text.toString()
            val password = binding.etPassword.text.toString()
            viewModel.login(email, password)
        }

        // Ir a registro
        binding.tvIrRegistro.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        // Olvidé mi contraseña (placeholder)
        binding.tvOlvidePassword.setOnClickListener {
            Snackbar.make(binding.root, "Función próximamente disponible", Snackbar.LENGTH_SHORT).show()
        }
    }

    private fun observeViewModel() {
        viewModel.loginState.observe(this) { state ->
            when (state) {
                is AuthUiState.Loading -> {
                    binding.progressBar.visibility = View.VISIBLE
                    binding.btnLogin.isEnabled = false
                }
                is AuthUiState.Success -> {
                    binding.progressBar.visibility = View.GONE
                    // Guardar sesión
                    session.guardarSesion(
                        id      = state.user.id,
                        nombre  = state.user.nombre,
                        email   = state.user.email,
                        rol     = state.user.rol
                    )
                    // Ir a Home y limpiar el back stack
                    val intent = Intent(this, HomeActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    }
                    startActivity(intent)
                    finish()
                }
                is AuthUiState.Error -> {
                    binding.progressBar.visibility = View.GONE
                    binding.btnLogin.isEnabled = true
                    Snackbar.make(binding.root, state.msg, Snackbar.LENGTH_LONG).show()
                    viewModel.resetLoginState()
                }
                is AuthUiState.Idle -> {
                    binding.progressBar.visibility = View.GONE
                    binding.btnLogin.isEnabled = true
                }
            }
        }
    }
}
