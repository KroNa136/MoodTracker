package com.example.moodtracker.components

import android.content.Context
import android.util.AttributeSet
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.example.moodtracker.R
import com.example.moodtracker.dataclasses.Entry
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

class EntryCard @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : LinearLayout(
    context,
    attrs,
    defStyleAttr
) {
    private val timeText: TextView
    private val moodImage: ImageView
    private val noteText: TextView
    private val editButton: ImageButton
    private val deleteButton: ImageButton

    init {
        orientation = VERTICAL

        inflate(context, R.layout.entry_card, this)

        timeText = findViewById(R.id.entry_card_time)
        moodImage = findViewById(R.id.entry_card_emotion)
        noteText = findViewById(R.id.entry_card_note)
        editButton = findViewById(R.id.entry_card_edit_button)
        deleteButton = findViewById(R.id.entry_card_delete_button)
    }

    fun setEntry(entry: Entry, onEditEntry: (String) -> Unit, onDeleteEntry: (String) -> Unit) {
        val time = Instant.parse(entry.publicationTimestamp).atZone(ZoneId.systemDefault()).toLocalTime()
        val formatter = DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT)
        val humanReadableTime = time.format(formatter)

        timeText.text = humanReadableTime

        moodImage.setImageResource(when (entry.mood) {
            1 -> R.drawable.crying
            2 -> R.drawable.sad
            3 -> R.drawable.neutral
            4 -> R.drawable.elated
            5 -> R.drawable.happy
            else -> R.drawable.neutral
        })

        moodImage.setColorFilter(ContextCompat.getColor(context, when (entry.mood) {
            1 -> R.color.mood_crying
            2 -> R.color.mood_sad
            3 -> R.color.mood_neutral
            4 -> R.color.mood_elated
            5 -> R.color.mood_happy
            else -> R.color.mood_neutral
        }))

        noteText.text = if (entry.note == null || entry.note.isBlank())
            context.getString(R.string.entry_card_no_note)
        else
            entry.note

        editButton.setOnClickListener {
            onEditEntry(entry.id)
        }

        deleteButton.setOnClickListener {
            onDeleteEntry(entry.id)
        }
    }
}