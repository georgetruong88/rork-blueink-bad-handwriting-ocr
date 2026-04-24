package com.rork.inkscribeocr.viewmodels

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.rork.inkscribeocr.data.OcrException
import com.rork.inkscribeocr.data.OcrService
import com.rork.inkscribeocr.data.PendingScan
import com.rork.inkscribeocr.data.ScansStore
import com.rork.inkscribeocr.models.Confidence
import com.rork.inkscribeocr.models.Language
import com.rork.inkscribeocr.models.Scan
import com.rork.inkscribeocr.utils.ImageUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

sealed interface ScanStatus {
    data object Idle : ScanStatus
    data object Preparing : ScanStatus
    data object Reading : ScanStatus
    data class Success(val text: String, val detectedLanguage: String?, val confidence: Confidence) : ScanStatus
    data class Error(val message: String) : ScanStatus
}

data class ScanUiState(
    val imageUri: Uri? = null,
    val languages: List<Language> = emptyList(),
    val status: ScanStatus = ScanStatus.Idle,
    val saved: Boolean = false,
)

class ScanViewModel(application: Application) : AndroidViewModel(application) {

    private val service = OcrService()
    private val _state = MutableStateFlow(ScanUiState())
    val state: StateFlow<ScanUiState> = _state.asStateFlow()

    init {
        val pending = PendingScan.current
        if (pending != null) {
            _state.update { it.copy(imageUri = pending.uri, languages = pending.languages) }
            start(pending.uri, pending.languages)
        }
    }

    fun retry() {
        val current = _state.value
        val uri = current.imageUri ?: return
        start(uri, current.languages)
    }

    private fun start(uri: Uri, languages: List<Language>) {
        viewModelScope.launch {
            _state.update { it.copy(status = ScanStatus.Preparing) }
            val context = getApplication<Application>()
            val base64 = withContext(Dispatchers.IO) {
                runCatching { ImageUtils.loadAndEncodeForUpload(context, uri) }.getOrNull()
            }
            if (base64 == null) {
                _state.update { it.copy(status = ScanStatus.Error("Couldn't read that image. Try another.")) }
                return@launch
            }
            _state.update { it.copy(status = ScanStatus.Reading) }
            val result = withContext(Dispatchers.IO) {
                runCatching { service.recognize(base64, languages) }
            }
            result.fold(
                onSuccess = { ocr ->
                    _state.update {
                        it.copy(
                            status = ScanStatus.Success(
                                text = ocr.text,
                                detectedLanguage = ocr.detectedLanguage,
                                confidence = ocr.confidence,
                            )
                        )
                    }
                },
                onFailure = { err ->
                    val msg = (err as? OcrException)?.message ?: "Network hiccup. Tap retry."
                    _state.update { it.copy(status = ScanStatus.Error(msg)) }
                }
            )
        }
    }

    fun save(): Boolean {
        val current = _state.value
        val uri = current.imageUri ?: return false
        val success = current.status as? ScanStatus.Success ?: return false
        val scan = Scan(
            id = UUID.randomUUID().toString(),
            imageUri = uri,
            languages = current.languages,
            text = success.text,
            detectedLanguage = success.detectedLanguage,
            confidence = success.confidence,
            createdAt = System.currentTimeMillis(),
        )
        ScansStore.add(scan)
        _state.update { it.copy(saved = true) }
        PendingScan.current = null
        return true
    }

    fun discard() {
        PendingScan.current = null
    }
}
