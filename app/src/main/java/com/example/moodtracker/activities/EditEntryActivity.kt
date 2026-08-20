package com.example.moodtracker.activities

import android.content.res.ColorStateList
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.moodtracker.R
import com.example.moodtracker.database.Api
import com.example.moodtracker.dialogs.CancelEditingEntryDialogFragment
import java.io.IOException

class EditEntryActivity : AppCompatActivity() {
    private lateinit var api: Api
    private var mood = 0
    private lateinit var publicationTimestamp: String
    private lateinit var moodButtons: Array<ImageButton>
    private lateinit var moodButtonTintList: ColorStateList
    private lateinit var checkedMoodButtonTintList: ColorStateList
    private lateinit var moodIconTints: Array<ColorStateList>
    private lateinit var checkedMoodIconTint: ColorStateList
    private lateinit var noteEditText: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_edit_entry)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.edit_entry)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val entryId = intent.getStringExtra("id")

        if (entryId == null || entryId.isEmpty()) {
            Toast.makeText(this, R.string.toast_could_not_load_entry_data_on_edit, Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        api = Api(this)

        moodButtons = arrayOf(
            findViewById(R.id.edit_entry_mood_1_button),
            findViewById(R.id.edit_entry_mood_2_button),
            findViewById(R.id.edit_entry_mood_3_button),
            findViewById(R.id.edit_entry_mood_4_button),
            findViewById(R.id.edit_entry_mood_5_button)
        )

        moodButtonTintList = ColorStateList.valueOf(ContextCompat.getColor(this, R.color.mood_button_background))
        checkedMoodButtonTintList = ColorStateList.valueOf(ContextCompat.getColor(this, R.color.mood_button_checked_background))

        moodIconTints = arrayOf(
            ColorStateList.valueOf(ContextCompat.getColor(this, R.color.mood_crying)),
            ColorStateList.valueOf(ContextCompat.getColor(this, R.color.mood_sad)),
            ColorStateList.valueOf(ContextCompat.getColor(this, R.color.mood_neutral)),
            ColorStateList.valueOf(ContextCompat.getColor(this, R.color.mood_elated)),
            ColorStateList.valueOf(ContextCompat.getColor(this, R.color.mood_happy)),
        )

        checkedMoodIconTint = ColorStateList.valueOf(ContextCompat.getColor(this, R.color.white))

        for (i in 0 until moodButtons.size) {
            moodButtons[i].setOnClickListener { setMood(i + 1) }
        }

        noteEditText = findViewById(R.id.edit_entry_note_edit_text)

        Thread {
            try {
                val entry = api.getEntry(entryId)

                runOnUiThread {
                    if (entry != null) {
                        publicationTimestamp = entry.publicationTimestamp
                        setMood(entry.mood)
                        noteEditText.setText(entry.note ?: "")
                    } else {
                        Toast.makeText(this, R.string.toast_could_not_load_entry_data_on_edit, Toast.LENGTH_SHORT).show()
                        finish()
                    }
                }
            } catch (e: IOException) {
                runOnUiThread {
                    Toast.makeText(this, R.string.toast_no_connection, Toast.LENGTH_SHORT).show()
                }
            }
        }.start()

        findViewById<Button>(R.id.edit_entry_cancel_button).setOnClickListener {
            val cancelEditingEntryDialogFragment = CancelEditingEntryDialogFragment()
            cancelEditingEntryDialogFragment.show(supportFragmentManager, "cancel_editing_entry_dialog_fragment")
        }

        findViewById<Button>(R.id.edit_entry_done_button).setOnClickListener {
            if (mood == 0) {
                Toast.makeText(this, R.string.toast_mood_not_checked, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            Thread {
                try {
                    if (api.editEntry(entryId, publicationTimestamp, mood, noteEditText.text.toString())) {
                        runOnUiThread {
                            Toast.makeText(this, R.string.toast_entry_saved, Toast.LENGTH_SHORT).show()
                            setResult(RESULT_OK)
                            finish()
                        }
                    } else {
                        runOnUiThread {
                            Toast.makeText(this, R.string.toast_entry_not_saved, Toast.LENGTH_SHORT).show()
                        }
                    }
                } catch (e: IOException) {
                    runOnUiThread {
                        Toast.makeText(this, R.string.toast_no_connection, Toast.LENGTH_SHORT).show()
                    }
                }
            }.start()
        }
    }

    private fun setMood(value: Int) {
        mood = value

        val checkedIndex = value - 1

        for (i in 0 until moodButtons.size) {
            moodButtons[i].backgroundTintList = if (i == checkedIndex) checkedMoodButtonTintList else moodButtonTintList
            moodButtons[i].foregroundTintList = if (i == checkedIndex) checkedMoodIconTint else moodIconTints[i]
        }
    }
}