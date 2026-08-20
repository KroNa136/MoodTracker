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

class SignUpActivity : AppCompatActivity() {
    private lateinit var api: Api

    private lateinit var usernameEditText: EditText
    private lateinit var emailEditText: EditText
    private lateinit var passwordEditText: EditText
    private lateinit var repeatPasswordEditText: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_signup)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.sign_up)) { v, insets ->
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

        usernameEditText = findViewById(R.id.sign_up_username_edit_text)
        emailEditText = findViewById(R.id.sign_up_email_edit_text)
        passwordEditText = findViewById(R.id.sign_up_password_edit_text)
        repeatPasswordEditText = findViewById(R.id.sign_up_repeat_password_edit_text)

        findViewById<Button>(R.id.sign_up_submit_button).setOnClickListener {
            if (usernameEditText.text.isBlank() ||
                emailEditText.text.isBlank() ||
                passwordEditText.text.isBlank() ||
                repeatPasswordEditText.text.isBlank()) {
                Toast.makeText(this, R.string.toast_some_of_required_fields_are_empty, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (passwordEditText.text.toString() != repeatPasswordEditText.text.toString()) {
                Toast.makeText(this, R.string.toast_passwords_do_not_match, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            Thread {
                try {
                    if (api.createUser(usernameEditText.text.toString(), emailEditText.text.toString(), passwordEditText.text.toString())) {
                        if (api.login(emailEditText.text.toString(), passwordEditText.text.toString())) {
                            runOnUiThread {
                                startActivity(Intent(applicationContext, MainActivity::class.java))
                                finish()
                            }
                        } else {
                            runOnUiThread {
                                Toast.makeText(this, R.string.toast_error_after_sign_up, Toast.LENGTH_SHORT).show()
                                startActivity(Intent(applicationContext, LoginActivity::class.java))
                                finish()
                            }
                        }
                    } else {
                        runOnUiThread {
                            Toast.makeText(this, R.string.toast_error_at_sign_up, Toast.LENGTH_SHORT).show()
                        }
                    }
                } catch (e: IOException) {
                    runOnUiThread {
                        Toast.makeText(this, R.string.toast_no_connection, Toast.LENGTH_SHORT).show()
                    }
                }
            }.start()
        }

        findViewById<TextView>(R.id.sign_up_go_to_login_link).setOnClickListener {
            startActivity(Intent(applicationContext, LoginActivity::class.java))
            this.finish()
        }
    }
}