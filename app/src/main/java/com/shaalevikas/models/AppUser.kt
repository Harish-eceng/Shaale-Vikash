package com.shaalevikas.models

data class AppUser(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val role: String = Role.ALUMNI.value,
    val profileImage: String = ""
)

enum class Role(val value: String) {
    ADMIN("Admin"),
    ALUMNI("Alumni/User")
}
