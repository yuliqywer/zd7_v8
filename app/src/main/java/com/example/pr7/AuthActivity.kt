package com.example.pr7

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class AuthActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_auth)

        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etLogin = findViewById<EditText>(R.id.etLogin)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val rgRole = findViewById<RadioGroup>(R.id.rgRole)
        val btnLogin = findViewById<Button>(R.id.btnLogin)

        btnLogin.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val login = etLogin.text.toString().trim()
            val pass = etPassword.text.toString()

            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                Toast.makeText(this, "Неверный email", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (login.length < 3) {
                Toast.makeText(this, "Логин короткий", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (pass.length < 5) {
                Toast.makeText(this, "Пароль < 5 символов", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val role = when (rgRole.checkedRadioButtonId) {
                R.id.rbClient -> "CLIENT"
                R.id.rbSupplier -> "SUPPLIER"
                else -> "WORKER"
            }

            getSharedPreferences("auth", MODE_PRIVATE).edit()
                .putBoolean("isLoggedIn", true)
                .putString("role", role)
                .apply()

            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
    }
}