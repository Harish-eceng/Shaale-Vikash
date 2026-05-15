package com.shaalevikas.models

data class Need(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val estimatedCost: Double = 0.0,
    val currentPledged: Double = 0.0,
    val progress: Int = 0,
    val imageUrl: String = "",
    val beforeImageUrl: String = "",
    val afterImageUrl: String = "",
    val category: String = "",
    val deadline: Long = 0L,
    val status: String = STATUS_ACTIVE,
    val pledgeCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
) {
    val pledgedPercentage: Int
        get() = if (estimatedCost <= 0.0) progress else ((currentPledged / estimatedCost) * 100).toInt().coerceIn(0, 100)

    companion object {
        const val STATUS_ACTIVE = "Active"
        const val STATUS_COMPLETED = "Completed"
    }
}
