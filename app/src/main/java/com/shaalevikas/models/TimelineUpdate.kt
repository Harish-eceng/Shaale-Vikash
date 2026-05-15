package com.shaalevikas.models

data class TimelineUpdate(
    val title: String = "",
    val message: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
