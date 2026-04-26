package com.example.gallery

sealed class GalleryEvent {
    object ExportSuccess : GalleryEvent()
    data class ExportError(val message: String) : GalleryEvent()
}
