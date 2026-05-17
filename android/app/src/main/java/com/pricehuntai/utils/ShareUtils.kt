package com.pricehuntai.utils

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import com.pricehuntai.data.remote.ProductDto

object ShareUtils {
    fun share(context: Context, product: ProductDto) {
        val text = "${product.title}\n${product.price} on ${product.platform}\n${product.link}"
        context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }, "Share deal"))
    }

    fun copyLink(context: Context, link: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("PriceHunt link", link))
        Toast.makeText(context, "Link copied", Toast.LENGTH_SHORT).show()
    }
}
