package com.shaalevikas.models

data class Pledge(
    val id: String = "",
    val userId: String = "",
    val needId: String = "",
    val name: String = "",
    val supportType: String = "",
    val amount: Double = 0.0,
    val quantity: Int = 0,
    val timestamp: Long = System.currentTimeMillis()
)
