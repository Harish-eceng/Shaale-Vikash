package com.shaalevikas.models

data class GalleryItem(
    val id: String = "",
    val beforeImage: String = "",
    val afterImage: String = "",
    val description: String = "",
    val completedAt: Long = System.currentTimeMillis()
)
