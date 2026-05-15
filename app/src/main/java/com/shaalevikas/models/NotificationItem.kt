package com.shaalevikas.models

data class NotificationItem(
    val id: String = "",
    val title: String = "",
    val message: String = "",
    val type: String = "Update",
    val timestamp: Long = System.currentTimeMillis(),
    val read: Boolean = false
)
