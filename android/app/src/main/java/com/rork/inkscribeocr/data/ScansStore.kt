package com.rork.inkscribeocr.data

import com.rork.inkscribeocr.models.Scan
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

object ScansStore {
    private val _scans = MutableStateFlow<List<Scan>>(emptyList())
    val scans: StateFlow<List<Scan>> = _scans.asStateFlow()

    fun add(scan: Scan) {
        _scans.update { listOf(scan) + it }
    }

    fun get(id: String): Scan? = _scans.value.firstOrNull { it.id == id }

    fun remove(id: String) {
        _scans.update { list -> list.filterNot { it.id == id } }
    }
}
