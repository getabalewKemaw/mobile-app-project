package com.example.collagealert

import android.content.Context
import androidx.appcompat.app.AlertDialog

/**
 *  helper object for handling administrative access verification and displaying
 * access control dialogs.
 */
object AdminAccessHelper {

    /**
     * Displays a non-cancelable alert dialog informing the user that administrator
     * privileges are required, and executes [onDismiss] when acknowledged.
     */
    fun showAccessDeniedDialog(context: Context, onDismiss: () -> Unit) {
        AlertDialog.Builder(context)
            .setTitle("Access Denied")
            .setMessage(" You do not have permission to access the administrator panel.")
            .setCancelable(false)
            .setPositiveButton("OK") { dialog, _ ->
                dialog.dismiss()
                onDismiss()
            }
            .show()
    }
}
