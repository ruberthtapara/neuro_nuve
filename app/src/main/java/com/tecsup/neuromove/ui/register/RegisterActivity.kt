package com.tecsup.neuromove.ui.register

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.snackbar.Snackbar
import com.tecsup.neuromove.R
import com.tecsup.neuromove.databinding.ActivityRegisterBinding
import com.tecsup.neuromove.ui.AuthUiState
import com.tecsup.neuromove.ui.AuthViewModel
import com.tecsup.neuromove.ui.home.HomeActivity
import com.tecsup.neuromove.utils.SessionManager

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private val viewModel: AuthViewModel by viewModels()
    private lateinit var session: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        session = SessionManager(this)

        setupRolSpinner()
        setupListeners()
        observeViewModel()
    }

    private fun setupRolSpinner() {
        val roles = listOf(
            "Selecciona tu rol...",
            "Paciente",
            "Fisioterapeuta",
            "Familiar del paciente",
            "Investigador"
        )
        val adapter = ArrayAdapter(this, R.layout.item_spinner, roles)
        adapter.setDropDownViewResource(R.layout.item_spinner_dropdown)
        binding.spinnerRol.adapter = adapter
    }

    private fun setupListeners() {
        // Botón registrarse
        binding.btnRegistrar.setOnClickListener {
            val nombre      = binding.etNombre.text.toString()
            val email       = binding.etEmail.text.toString()
            val password    = binding.etPassword.text.toString()
            val confirmar   = binding.etConfirmar.text.toString()
            val rolPos      = binding.spinnerRol.selectedItemPosition
            val rol         = if (rolPos > 0) binding.spinnerRol.selectedItem.toString() else ""
            val institucion = binding.etInstitucion.text.toString()

            viewModel.registrar(nombre, email, password, confirmar, rol, institucion)
        }

        // Volver al login
        binding.tvYaTengocuenta.setOnClickListener { finish() }

        // Botón atrás
        binding.btnBack.setOnClickListener { finish() }
    }

    private fun observeViewModel() {
        viewModel.registerState.observe(this) { state ->
            when (state) {
                is AuthUiState.Loading -> {
                    binding.progressBar.visibility = View.VISIBLE
                    binding.btnRegistrar.isEnabled = false
                }
                is AuthUiState.Success -> {
                    binding.progressBar.visibility = View.GONE
                    session.guardarSesion(
                        id      = state.user.id,
                        nombre  = state.user.nombre,
                        email   = state.user.email,
                        rol     = state.user.rol
                    )
                    Snackbar.make(binding.root, "¡Cuenta creada! Bienvenido, ${state.user.nombre}", Snackbar.LENGTH_SHORT).show()
                    val intent = Intent(this, HomeActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    }
                    startActivity(intent)
                    finish()
                }
                is AuthUiState.Error -> {
                    binding.progressBar.visibility = View.GONE
                    binding.btnRegistrar.isEnabled = true
                    Snackbar.make(binding.root, state.msg, Snackbar.LENGTH_LONG).show()
                    viewModel.resetRegisterState()
                }
                is AuthUiState.Idle -> {
                    binding.progressBar.visibility = View.GONE
                    binding.btnRegistrar.isEnabled = true
                }
            }
        }
    }
}
