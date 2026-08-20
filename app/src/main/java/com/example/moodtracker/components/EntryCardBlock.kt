package com.example.moodtracker.components

import android.content.Context
import android.util.AttributeSet
import android.view.Gravity
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.view.isVisible
import com.example.moodtracker.R
import com.example.moodtracker.dataclasses.Entry
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

class EntryCardBlock @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : LinearLayout(
    context,
    attrs,
    defStyleAttr
) {
    private val dateText: TextView
    private val noItemsText: TextView
    private val cardsLayout: LinearLayout

    init {
        orientation = VERTICAL
        gravity = Gravity.CENTER

        inflate(context, R.layout.entry_card_block, this)

        dateText = findViewById(R.id.entry_card_block_date)
        noItemsText = findViewById(R.id.entry_card_block_no_items_text)
        cardsLayout = findViewById(R.id.entry_card_block_cards)
    }

    fun setDate(isoDate: String) {
        val instant = Instant.parse(isoDate)
        val zonedDate = instant.atZone(ZoneId.systemDefault())
        val date = zonedDate.toLocalDate()

        val formatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)
        val humanReadableDate = date.format(formatter)

        dateText.text = humanReadableDate
    }

    fun setItems(context: Context, items: Array<Entry>, onEditEntry: (String) -> Unit, onDeleteEntry: (String) -> Unit) {
        noItemsText.isVisible = items.isEmpty()

        cardsLayout.removeAllViews()

        for (i in 0 until items.size) {
            val entryCard = EntryCard(context)
            entryCard.setEntry(items[i], onEditEntry, onDeleteEntry)

            entryCard.layoutParams = LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )

            cardsLayout.addView(entryCard)
        }
    }
}