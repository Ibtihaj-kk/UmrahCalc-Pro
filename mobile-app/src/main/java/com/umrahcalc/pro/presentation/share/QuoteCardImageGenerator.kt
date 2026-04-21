package com.umrahcalc.pro.presentation.share

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import android.view.ViewGroup
import android.view.ViewTreeObserver
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import com.umrahcalc.pro.data.model.Quote
import kotlin.coroutines.resume
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext

object QuoteCardImageGenerator {

    suspend fun generateImage(
        context: Context,
        quote: Quote,
        widthPx: Int = 1080
    ): Bitmap = withContext(Dispatchers.Main) {
        val activity = context.findActivity()
            ?: throw IllegalStateException("Unable to generate share image without an Activity context")
        val rootView = activity.findViewById<ViewGroup>(android.R.id.content)
            ?: throw IllegalStateException("Unable to find content root view for image generation")

        suspendCancellableCoroutine { continuation ->
            val composeView = ComposeView(activity).apply {
                setViewCompositionStrategy(
                    ViewCompositionStrategy.DisposeOnDetachedFromWindow
                )
                alpha = 0f
                layoutParams = ViewGroup.LayoutParams(
                    widthPx,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            }

            var isCleanedUp = false
            lateinit var preDrawListener: ViewTreeObserver.OnPreDrawListener

            fun cleanup() {
                if (isCleanedUp) return
                isCleanedUp = true
                if (composeView.viewTreeObserver.isAlive) {
                    composeView.viewTreeObserver.removeOnPreDrawListener(preDrawListener)
                }
                rootView.removeView(composeView)
            }

            preDrawListener = object : ViewTreeObserver.OnPreDrawListener {
                override fun onPreDraw(): Boolean {
                    val widthSpec = View.MeasureSpec.makeMeasureSpec(widthPx, View.MeasureSpec.EXACTLY)
                    val heightSpec = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)

                    composeView.measure(widthSpec, heightSpec)
                    val finalHeight = composeView.measuredHeight.coerceAtLeast(1)
                    composeView.layout(0, 0, widthPx, finalHeight)

                    val bitmap = Bitmap.createBitmap(
                        widthPx,
                        finalHeight,
                        Bitmap.Config.ARGB_8888
                    )
                    val canvas = Canvas(bitmap)
                    canvas.drawColor(android.graphics.Color.WHITE)
                    composeView.draw(canvas)

                    cleanup()
                    if (continuation.isActive) {
                        continuation.resume(bitmap)
                    }
                    return true
                }
            }

            rootView.addView(composeView)
            composeView.setContent { QuoteShareCard(quote = quote) }
            composeView.viewTreeObserver.addOnPreDrawListener(preDrawListener)
            composeView.invalidate()
            composeView.requestLayout()

            continuation.invokeOnCancellation {
                cleanup()
            }
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
