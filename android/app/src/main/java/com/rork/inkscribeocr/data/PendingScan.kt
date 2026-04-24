package com.rork.inkscribeocr.data

import android.net.Uri
import com.rork.inkscribeocr.models.Language

data class PendingScanData(
    val uri: Uri,
    val languages: List<Language>,
)

object PendingScan {
    @Volatile
    var current: PendingScanData? = null
}
