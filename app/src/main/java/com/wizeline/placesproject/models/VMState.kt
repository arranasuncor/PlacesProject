package com.wizeline.placesproject.models

data class VMState(
    val id: String = "",
    val places: List<String> = emptyList(),
    var filterQuery: String = "",

    )
