package com.wizeline.placesproject.models

data class UiState(
    val id: String,
    val places: List<String> = emptyList(),
    var placeCount: Int = 0,
    var isDarkTheme: Boolean = false
)
