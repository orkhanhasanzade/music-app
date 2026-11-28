package com.example.mymusicapp.data.model

data class MyData(
    val `data`: List<Data>? = emptyList(),
    val next: String? = null,
    val total: Int? = 0
)
