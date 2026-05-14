package com.shaalevikas.app.domain.model

data class School(
    val id: String,
    val name: String,
    val village: String,
    val district: String,
    val story: String,
    val students: Int,
    val teachers: Int,
    val impactScore: Int
) {
    val location: String
        get() = "$village, $district"
}
