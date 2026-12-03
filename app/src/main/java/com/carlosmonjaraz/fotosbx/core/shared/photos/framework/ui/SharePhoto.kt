package com.carlosmonjaraz.fotosbx.core.shared.photos.framework.ui

import android.content.Context
import android.content.Intent
import com.carlosmonjaraz.fotosbx.R

fun Context.sharePhoto(title: String, imageUrl: String) {
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, title)
        putExtra(Intent.EXTRA_TEXT, "$title\n$imageUrl")
    }
    startActivity(Intent.createChooser(sendIntent, getString(R.string.share_chooser_title)))
}
