package com.example.moodtracker.activities

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.moodtracker.database.Api
import com.example.moodtracker.R
import java.io.IOException

class LoginActivity : AppCompatActivity() {
    private lateinit var api: Api

    private lateinit var emailEditText: EditText
    private lateinit var passwordEditText: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.login)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        api = Api(this)

        Thread {
            try {
                if (api.verifyAccessToken()) {
                    runOnUiThread {
                        startActivity(Intent(applicationContext, MainActivity::class.java))
                        finish()
                    }
                }
            } catch (e: IOException) {
                runOnUiThread {
                    Toast.makeText(this, R.string.toast_no_connection, Toast.LENGTH_SHORT).show()
                }
            }
        }.start()

        emailEditText = findViewById(R.id.login_email_edit_text)
        passwordEditText = findViewById(R.id.login_password_edit_text)

        findViewById<Button>(R.id.login_submit_button).setOnClickListener {
            if (emailEditText.text.isBlank() ||
                passwordEditText.text.isBlank()) {
                Toast.makeText(this, R.string.toast_some_of_required_fields_are_empty, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            Thread {
                try {
                    if (api.login(emailEditText.text.toString(), passwordEditText.text.toString())) {
                        runOnUiThread {
                            startActivity(Intent(applicationContext, MainActivity::class.java))
                            finish()
                        }
                    } else {
                        runOnUiThread {
                            Toast.makeText(this, R.string.toast_invalid_email_or_password, Toast.LENGTH_SHORT).show()
                        }
                    }
                } catch (e: IOException) {
                    runOnUiThread {
                        Toast.makeText(this, R.string.toast_no_connection, Toast.LENGTH_SHORT).show()
                    }
                }

            }.start()
        }

        findViewById<TextView>(R.id.login_go_to_sign_up_link).setOnClickListener {
            startActivity(Intent(applicationContext, SignUpActivity::class.java))
            finish()
        }
    }
}