package com.example.mymusicapp.data.model

data class Genre(
    val id: Long? = null,
    val name: String? = null,
    val picture: String? = null,
    val picture_small: String? = null,
    val picture_medium: String? = null,
    val picture_big: String? = null,
    val picture_xl: String? = null,
    val type: String? = null
)

data class GenreResponse(
    val data: List<Genre>? = emptyList()
)
