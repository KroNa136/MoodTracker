package com.example.moodtracker.activities

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.moodtracker.database.Api
import com.example.moodtracker.components.EntryCardBlock
import com.example.moodtracker.R
import com.example.moodtracker.dialogs.DeleteEntryDialogFragment
import com.example.moodtracker.workers.DailyCheckWork
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.io.IOException
import java.time.Instant

class MainActivity : AppCompatActivity() {
    companion object {
        const val NOTIFICATION_CHANNEL_ID = "mood_channel"
    }

    private lateinit var api: Api
    private val notificationsPermissionRequestCode = 100

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        requestNotificationPermission()

        api = Api(this)

        Thread {
            try {
                val tokenIsValid = api.verifyAccessToken()

                if (!tokenIsValid) {
                    runOnUiThread {
                        startActivity(Intent(applicationContext, LoginActivity::class.java))
                        finish()
                    }
                    return@Thread
                }

                loadEntries()
            } catch (e: IOException) {
                runOnUiThread {
                    Toast.makeText(this, R.string.toast_no_connection, Toast.LENGTH_SHORT).show()
                }
            }
        }.start()

        findViewById<Button>(R.id.main_history_button).setOnClickListener {
            startActivity(Intent(applicationContext, HistoryActivity::class.java))
        }

        findViewById<Button>(R.id.main_profile_button).setOnClickListener {
            startActivity(Intent(applicationContext, ProfileActivity::class.java))
        }

        findViewById<FloatingActionButton>(R.id.main_test_notifications_fab).setOnClickListener {
            DailyCheckWork(api, applicationContext).perform()
        }

        findViewById<FloatingActionButton>(R.id.main_create_entry_fab).setOnClickListener {
            startActivity(Intent(applicationContext, CreateEntryActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()

        Thread {
            try {
                val tokenIsValid = api.verifyAccessToken()

                if (!tokenIsValid) {
                    runOnUiThread {
                        startActivity(Intent(applicationContext, LoginActivity::class.java))
                        finish()
                    }
                    return@Thread
                }

                loadEntries()
            } catch (e: IOException) {
                runOnUiThread {
                    Toast.makeText(this, R.string.toast_no_connection, Toast.LENGTH_SHORT).show()
                }
            }
        }.start()
    }

    private fun loadEntries() {
        Thread {
            try {
                val recommendationType = api.getRecommendationType()

                val recommendationText = when (recommendationType) {
                    "crying" -> getString(R.string.recommendation_crying)
                    "sad" -> getString(R.string.recommendation_sad)
                    "neutral" -> getString(R.string.recommendation_neutral)
                    "elated" -> getString(R.string.recommendation_elated)
                    "happy" -> getString(R.string.recommendation_happy)
                    "got_worse" -> getString(R.string.recommendation_got_worse)
                    "got_better" -> getString(R.string.recommendation_got_better)
                    "full_day_crying" -> getString(R.string.recommendation_full_day_crying)
                    "full_day_sad" -> getString(R.string.recommendation_full_day_sad)
                    "full_day_neutral" -> getString(R.string.recommendation_full_day_neutral)
                    "full_day_elated" -> getString(R.string.recommendation_full_day_elated)
                    "full_day_happy" -> getString(R.string.recommendation_full_day_happy)
                    else -> getString(R.string.recommendation_no_mood_entries)
                }

                runOnUiThread {
                    findViewById<TextView>(R.id.main_recommendation_text).text = recommendationText
                }

                val entriesForToday = api.getAllEntriesFromUserForToday()

                runOnUiThread {
                    val entryCardBlock: EntryCardBlock = findViewById(R.id.main_entry_card_block)
                    entryCardBlock.setDate(Instant.now().toString())
                    entryCardBlock.setItems(
                        this,
                        entriesForToday,
                        { id ->
                            startActivity(
                                Intent(applicationContext, EditEntryActivity::class.java).apply { putExtra("id", id) }
                            )
                        },
                        { id ->
                            val deleteEntryDialogFragment = DeleteEntryDialogFragment({
                                Thread {
                                    try {
                                        if (api.deleteEntry(id)) {
                                            runOnUiThread {
                                                Toast.makeText(this, R.string.toast_entry_deleted, Toast.LENGTH_SHORT).show()
                                                loadEntries()
                                            }
                                        } else {
                                            runOnUiThread {
                                                Toast.makeText(this, R.string.toast_entry_not_deleted, Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    }
                                    catch (e: IOException) {
                                        runOnUiThread {
                                            Toast.makeText(this, R.string.toast_no_connection, Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                }.start()
                            })

                            deleteEntryDialogFragment.show(supportFragmentManager, "delete_entry_dialog_fragment")
                        }
                    )
                }
            } catch (e: IOException) {
                runOnUiThread {
                    Toast.makeText(this, R.string.toast_no_connection, Toast.LENGTH_SHORT).show()
                }
            }
        }.start()
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), notificationsPermissionRequestCode)
        }
    }
}