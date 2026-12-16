package com.example.util

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import com.example.R
import com.example.model.Quote

object QuoteSharing {
  fun formatQuote(quote: Quote): String = "\"${quote.text}\" — ${quote.author}"

  fun copyToClipboard(context: Context, quote: Quote): Boolean {
    return try {
      val clipboard =
        context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return false
      val clip = ClipData.newPlainText(context.getString(R.string.app_name), formatQuote(quote))
      clipboard.setPrimaryClip(clip)
      true
    } catch (_: Exception) {
      false
    }
  }

  fun shareQuote(context: Context, quote: Quote): Boolean {
    return try {
      val sendIntent =
        Intent(Intent.ACTION_SEND).apply {
          type = "text/plain"
          putExtra(Intent.EXTRA_TEXT, formatQuote(quote))
          putExtra(Intent.EXTRA_SUBJECT, context.getString(R.string.app_name))
        }
      val chooser =
        Intent.createChooser(sendIntent, context.getString(R.string.share_chooser_title))
      if (context !is Activity) {
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
      context.startActivity(chooser)
      true
    } catch (_: Exception) {
      false
    }
  }
}
