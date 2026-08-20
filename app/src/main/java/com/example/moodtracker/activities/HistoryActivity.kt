package com.example.moodtracker.activities

import android.content.Intent
import android.os.Bundle
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import com.example.moodtracker.R
import com.example.moodtracker.components.EntryCardBlock
import com.example.moodtracker.database.Api
import com.example.moodtracker.dialogs.DeleteEntryDialogFragment
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.io.IOException
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class HistoryActivity : AppCompatActivity() {
    private lateinit var api: Api
    private lateinit var noEntriesText: TextView
    private lateinit var linearLayout: LinearLayout

    private val changeEntryLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            loadEntries()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_history)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.history)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        api = Api(this)

        noEntriesText = findViewById(R.id.history_no_entries_text)
        linearLayout = findViewById(R.id.history_linear_layout)

        Thread {
            try {
                val tokenIsValid = api.verifyAccessToken()

                if (!tokenIsValid) {
                    runOnUiThread {
                        startActivity(Intent(this, LoginActivity::class.java))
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

        findViewById<FloatingActionButton>(R.id.history_create_entry_fab).setOnClickListener {
            changeEntryLauncher.launch(Intent(applicationContext, CreateEntryActivity::class.java))
        }
    }

    private fun loadEntries() {
        Thread {
            try {
                val entries = api.getAllEntriesFromUser()

                runOnUiThread {
                    noEntriesText.isVisible = entries.isEmpty()
                }

                val entryGroups = entries
                    .groupBy { entry ->
                        LocalDate.parse(entry.publicationTimestamp, DateTimeFormatter.ISO_ZONED_DATE_TIME)
                    }
                    .toSortedMap()
                    .values
                    .reversed()
                    .toTypedArray()

                runOnUiThread {
                    linearLayout.removeAllViews()

                    for (i in 0 until entryGroups.size) {
                        val entryCardBlock = EntryCardBlock(this)

                        entryCardBlock.setDate(entryGroups[i][0].publicationTimestamp)

                        entryCardBlock.setItems(
                            this,
                            entryGroups[i].toTypedArray(),
                            { id ->
                                changeEntryLauncher.launch(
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

                        entryCardBlock.layoutParams = LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                        )

                        linearLayout.addView(entryCardBlock)
                    }
                }
            } catch (e: IOException) {
                runOnUiThread {
                    Toast.makeText(this, R.string.app_name, Toast.LENGTH_SHORT).show()
                }
            }
        }.start()
    }
}