package com.memoneet.qbank.ui.components

import android.annotation.SuppressLint
import android.graphics.BitmapFactory
import android.graphics.Color as AndroidColor
import android.webkit.WebView
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView

@Composable
fun AssetQuestionImage(
    assetPath: String,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val cleanPath = assetPath.trimStart('/')
    val bitmap = remember(cleanPath) {
        try {
            context.assets.open(cleanPath).use { BitmapFactory.decodeStream(it) }
        } catch (_: Exception) {
            null
        }
    }
    if (bitmap != null) {
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = contentDescription,
            contentScale = ContentScale.FillWidth,
            modifier = modifier.fillMaxWidth()
        )
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun RichHtmlContent(
    html: String,
    fontSizePx: Int = 15,
    textColorHex: String = "#1F2937",
    modifier: Modifier = Modifier
) {
    val wrappedHtml = remember(html, fontSizePx, textColorHex) {
        """
        <!DOCTYPE html>
        <html>
        <head>
          <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
          <style>
            body {
              margin: 0;
              padding: 2px 0;
              font-family: Roboto, sans-serif;
              font-size: ${fontSizePx}px;
              line-height: 1.5;
              color: $textColorHex;
              background: transparent;
              word-wrap: break-word;
            }
            img { max-width: 100%; height: auto; display: block; margin: 6px 0; }
            table { border-collapse: collapse; width: 100%; margin: 6px 0; font-size: ${fontSizePx - 1}px; }
            th, td { border: 1px solid #CBD5E1; padding: 5px 8px; text-align: left; }
            sub, sup { font-size: 75%; line-height: 0; position: relative; vertical-align: baseline; }
            sup { top: -0.45em; }
            sub { bottom: -0.25em; }
          </style>
        </head>
        <body>$html</body>
        </html>
        """.trimIndent()
    }

    AndroidView(
        modifier = modifier.fillMaxWidth(),
        factory = { ctx ->
            WebView(ctx).apply {
                setBackgroundColor(AndroidColor.TRANSPARENT)
                isVerticalScrollBarEnabled = false
                isHorizontalScrollBarEnabled = false
                settings.javaScriptEnabled = false
                settings.allowFileAccess = true
            }
        },
        update = { webView ->
            webView.loadDataWithBaseURL(
                "file:///android_asset/",
                wrappedHtml,
                "text/html",
                "UTF-8",
                null
            )
        }
    )
}
