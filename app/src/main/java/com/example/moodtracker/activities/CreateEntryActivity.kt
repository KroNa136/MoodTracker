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
import com.example.moodtracker.dialogs.CancelCreatingEntryDialogFragment
import java.io.IOException

class CreateEntryActivity : AppCompatActivity() {
    private lateinit var api: Api
    private var mood = 0
    private lateinit var moodButtons: Array<ImageButton>
    private lateinit var moodButtonTint: ColorStateList
    private lateinit var checkedMoodButtonTint: ColorStateList
    private lateinit var moodIconTints: Array<ColorStateList>
    private lateinit var checkedMoodIconTint: ColorStateList
    private lateinit var noteEditText: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_create_entry)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.create_entry)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        api = Api(this)

        moodButtons = arrayOf(
            findViewById(R.id.create_entry_mood_1_button),
            findViewById(R.id.create_entry_mood_2_button),
            findViewById(R.id.create_entry_mood_3_button),
            findViewById(R.id.create_entry_mood_4_button),
            findViewById(R.id.create_entry_mood_5_button)
        )

        moodButtonTint = ColorStateList.valueOf(ContextCompat.getColor(this, R.color.mood_button_background))
        checkedMoodButtonTint = ColorStateList.valueOf(ContextCompat.getColor(this, R.color.mood_button_checked_background))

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

        noteEditText = findViewById(R.id.create_entry_note_edit_text)

        findViewById<Button>(R.id.create_entry_cancel_button).setOnClickListener {
            val cancelCreatingEntryDialogFragment = CancelCreatingEntryDialogFragment()
            cancelCreatingEntryDialogFragment.show(supportFragmentManager, "cancel_creating_entry_dialog_fragment")
        }

        findViewById<Button>(R.id.create_entry_done_button).setOnClickListener {
            if (mood == 0) {
                Toast.makeText(this, R.string.toast_mood_not_checked, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            Thread {
                try {
                    if (api.createEntry(mood, noteEditText.text.toString())) {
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
            moodButtons[i].backgroundTintList = if (i == checkedIndex) checkedMoodButtonTint else moodButtonTint
            moodButtons[i].foregroundTintList = if (i == checkedIndex) checkedMoodIconTint else moodIconTints[i]
        }
    }
}