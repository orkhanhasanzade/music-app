package com.example.mymusicapp.data.model

import java.util.UUID

data class Playlist(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val description: String = "",
    val songs: List<Data> = emptyList(),
    val createdAt: Long = System.currentTimeMillis()
)
