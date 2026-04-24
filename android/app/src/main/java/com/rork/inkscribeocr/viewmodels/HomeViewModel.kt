package com.rork.inkscribeocr.viewmodels

import androidx.lifecycle.ViewModel
import com.rork.inkscribeocr.data.ScansStore
import com.rork.inkscribeocr.models.Language
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class HomeUiState(
    val selectedLanguages: Set<Language> = setOf(Language.ENGLISH),
)

class HomeViewModel : ViewModel() {
    private val _state = MutableStateFlow(HomeUiState())
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    val scans = ScansStore.scans

    fun toggleLanguage(language: Language) {
        _state.update { current ->
            val next = current.selectedLanguages.toMutableSet()
            if (!next.add(language)) next.remove(language)
            if (next.isEmpty()) next.add(language)
            current.copy(selectedLanguages = next)
        }
    }

    fun deleteScan(id: String) = ScansStore.remove(id)
}
