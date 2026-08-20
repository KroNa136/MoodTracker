package com.example.moodtracker.activities

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.moodtracker.database.Api
import com.example.moodtracker.R
import com.example.moodtracker.dialogs.DeleteAccountDialogFragment
import com.example.moodtracker.dialogs.LogoutDialogFragment
import java.io.IOException

class ProfileActivity : AppCompatActivity() {
    private lateinit var api: Api

    private lateinit var usernameEditText: EditText
    private lateinit var emailEditText: EditText
    private lateinit var passwordEditText: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_profile)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.profile)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        api = Api(this)

        Thread {
            try {
                if (!api.verifyAccessToken()) {
                    runOnUiThread {
                        startActivity(Intent(this, LoginActivity::class.java))
                        finish()
                    }
                }
            } catch (e: IOException) {
                runOnUiThread {
                    Toast.makeText(this, R.string.toast_no_connection, Toast.LENGTH_SHORT).show()
                }
            }
        }.start()

        val sharedPreferences = getSharedPreferences(getString(R.string.shared_preferences_name), MODE_PRIVATE)
        val username = sharedPreferences.getString(Api.USER_NAME_PREFS_KEY, "")
        val email = sharedPreferences.getString(Api.USER_EMAIL_PREFS_KEY, "")

        usernameEditText = findViewById(R.id.profile_username_edit_text)
        usernameEditText.setText(username)

        emailEditText = findViewById(R.id.profile_email_edit_text)
        emailEditText.setText(email)

        passwordEditText = findViewById(R.id.profile_password_edit_text)

        findViewById<Button>(R.id.profile_save_button).setOnClickListener {
            if (usernameEditText.text.isBlank() ||
                emailEditText.text.isBlank() ||
                passwordEditText.text.isBlank()) {
                Toast.makeText(this, R.string.toast_some_of_required_fields_are_empty, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            Thread {
                try {
                    if (api.editUser(usernameEditText.text.toString(), emailEditText.text.toString(), passwordEditText.text.toString())) {
                        runOnUiThread {
                            Toast.makeText(this, R.string.toast_profile_updated, Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        runOnUiThread {
                            Toast.makeText(this, R.string.toast_profile_not_updated, Toast.LENGTH_SHORT).show()
                        }
                    }
                } catch (e: IOException) {
                    runOnUiThread {
                        Toast.makeText(this, R.string.toast_no_connection, Toast.LENGTH_SHORT).show()
                    }
                }
            }.start()
        }

        findViewById<Button>(R.id.profile_logout_button).setOnClickListener {
            val logoutDialogFragment = LogoutDialogFragment({
                api.logout()
                startActivity(Intent(this, LoginActivity::class.java))
                finish()
            })

            logoutDialogFragment.show(supportFragmentManager, "logout_dialog_fragment")
        }

        findViewById<Button>(R.id.profile_delete_account_button).setOnClickListener {
            val deleteAccountDialogFragment = DeleteAccountDialogFragment({
                Thread {
                    try {
                        if (api.deleteUser()) {
                            api.logout()
                            runOnUiThread {
                                startActivity(Intent(this, LoginActivity::class.java))
                                finish()
                            }
                        } else {
                            runOnUiThread {
                                Toast.makeText(this, R.string.toast_account_not_deleted, Toast.LENGTH_SHORT).show()
                            }
                        }
                    } catch (e: IOException) {
                        runOnUiThread {
                            Toast.makeText(this, R.string.toast_no_connection, Toast.LENGTH_SHORT).show()
                        }
                    }
                }.start()
            })

            deleteAccountDialogFragment.show(supportFragmentManager, "delete_account_dialog_fragment")
        }
    }
}