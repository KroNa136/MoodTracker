package com.example.moodtracker.dialogs

import android.app.AlertDialog
import android.app.Dialog
import android.os.Bundle
import androidx.fragment.app.DialogFragment
import com.example.moodtracker.R

class DeleteAccountDialogFragment(private val positiveButtonListener: () -> Unit) : DialogFragment() {
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val builder = AlertDialog.Builder(activity)

        builder.setMessage(R.string.dialog_delete_account_text)
        builder.setTitle(R.string.dialog_delete_account_title)

        builder.setPositiveButton(R.string.dialog_answer_yes) { dialog, id ->
            positiveButtonListener()
            dialog.dismiss()
        }

        builder.setNegativeButton(R.string.dialog_answer_no) { dialog, id -> dialog.cancel() }

        return builder.create()
    }
}