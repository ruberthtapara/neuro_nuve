package com.tecsup.neuromove.ui.splash

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import com.tecsup.neuromove.ui.home.HomeActivity
import com.tecsup.neuromove.ui.login.LoginActivity
import com.tecsup.neuromove.utils.SessionManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@SuppressLint("CustomSplashScreen")
class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)

        val session = SessionManager(this)

        lifecycleScope.launch {
            delay(1200) // Mostrar splash 1.2 segundos
            val destino = if (session.estaLogueado()) {
                Intent(this@SplashActivity, HomeActivity::class.java)
            } else {
                Intent(this@SplashActivity, LoginActivity::class.java)
            }
            startActivity(destino)
            finish()
        }
    }
}
