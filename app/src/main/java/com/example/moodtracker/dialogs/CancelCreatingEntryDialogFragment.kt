package com.example.moodtracker.dialogs

import android.app.AlertDialog
import android.app.Dialog
import android.os.Bundle
import androidx.fragment.app.DialogFragment
import com.example.moodtracker.R

class CancelCreatingEntryDialogFragment: DialogFragment() {
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val builder = AlertDialog.Builder(activity)

        builder.setMessage(R.string.dialog_cancel_creating_entry_text)
        builder.setTitle(R.string.dialog_cancel_creating_entry_title)

        builder.setPositiveButton(R.string.dialog_answer_yes) { dialog, id -> activity?.finish() }
        builder.setNegativeButton(R.string.dialog_answer_no) { dialog, id -> dialog.cancel() }

        return builder.create()
    }
}