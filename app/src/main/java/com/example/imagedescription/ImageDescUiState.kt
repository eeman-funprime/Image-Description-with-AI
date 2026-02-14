package com.example.imagedescription

import android.net.Uri

data class ImageDescUiState(
    val imageUri: Uri?,
    val description: String? = null,
    val isLoading: Boolean = false,
)