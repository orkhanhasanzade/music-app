package com.example.mymusicapp.data.model

data class Data(
    val album: Album? = null,
    val artist: Artist? = null,
    val duration: Int? = null,
    val explicit_content_cover: Int? = null,
    val explicit_content_lyrics: Int? = null,
    val explicit_lyrics: Boolean? = null,
    val id: Long? = null,
    val isrc: String? = null,
    val link: String? = null,
    val md5_image: String? = null,
    val preview: String? = null,
    val rank: Int? = null,
    val readable: Boolean? = null,
    val title: String? = null,
    val title_short: String? = null,
    val title_version: String? = null,
    val type: String? = null
)
