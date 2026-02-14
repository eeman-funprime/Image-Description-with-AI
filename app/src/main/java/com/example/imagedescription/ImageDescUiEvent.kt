package com.example.imagedescription

sealed interface ImageDescUiEvent {
    data class Error(
        val message: String,
    ) : ImageDescUiEvent
}