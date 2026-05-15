package com.shaalevikas.models

data class Supporter(
    val id: String = "",
    val name: String = "",
    val profileImage: String = "",
    val contributionDetails: String = "",
    val totalContribution: Double = 0.0,
    val badge: String = "Supporter"
)
