package com.umrahcalc.pro.presentation.share

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri

object ShareHelper {

    fun shareImage(context: Context, imageUri: Uri, quoteId: String) {
        val shareText = "Umrah Quote #$quoteId from UmrahCalc Pro"
        val baseIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, imageUri)
            putExtra(Intent.EXTRA_TEXT, shareText)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        val whatsappIntent = Intent(baseIntent).apply {
            `package` = WHATSAPP_PACKAGE_NAME
        }

        val launchIntent = if (whatsappIntent.resolveActivity(context.packageManager) != null) {
            context.grantUriPermission(
                WHATSAPP_PACKAGE_NAME,
                imageUri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
            whatsappIntent
        } else {
            context.packageManager.queryIntentActivities(
                baseIntent,
                PackageManager.MATCH_DEFAULT_ONLY
            ).forEach { resolveInfo ->
                context.grantUriPermission(
                    resolveInfo.activityInfo.packageName,
                    imageUri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            Intent.createChooser(baseIntent, "Share Quote via")
        }

        context.startActivity(launchIntent)
    }

    private const val WHATSAPP_PACKAGE_NAME = "com.whatsapp"
}
