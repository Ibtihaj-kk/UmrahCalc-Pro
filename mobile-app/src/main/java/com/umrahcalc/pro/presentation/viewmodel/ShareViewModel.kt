package com.umrahcalc.pro.presentation.viewmodel

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.umrahcalc.pro.data.model.Quote
import com.umrahcalc.pro.presentation.share.QuoteCardImageGenerator
import com.umrahcalc.pro.presentation.share.ShareHelper
import java.io.File
import java.io.FileOutputStream
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ShareViewModel : ViewModel() {

    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    fun shareQuote(quote: Quote, context: Context) {
        if (_isGenerating.value) return

        viewModelScope.launch {
            _isGenerating.value = true
            _errorMessage.value = null

            try {
                val bitmap = QuoteCardImageGenerator.generateImage(
                    context = context,
                    quote = quote,
                    widthPx = IMAGE_WIDTH_PX
                )

                val imageUri = saveBitmapToCache(context, bitmap)
                bitmap.recycle()

                ShareHelper.shareImage(
                    context = context,
                    imageUri = imageUri,
                    quoteId = quote.id.take(16)
                )
            } catch (exception: Exception) {
                _errorMessage.value = exception.message ?: "Failed to generate share image"
            } finally {
                _isGenerating.value = false
            }
        }
    }

    fun cancelShare() {
        _isGenerating.value = false
        _errorMessage.value = null
    }

    fun clearError() {
        _errorMessage.value = null
    }

    private fun saveBitmapToCache(context: Context, bitmap: Bitmap): Uri {
        val file = File(context.cacheDir, "quote_${System.currentTimeMillis()}.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
    }

    private companion object {
        private const val IMAGE_WIDTH_PX = 1080
    }
}
