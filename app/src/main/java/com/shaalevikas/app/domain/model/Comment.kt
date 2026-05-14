package com.shaalevikas.app.domain.model

data class Comment(
    val id: String,
    val needId: String,
    val author: String,
    val message: String,
    val timestamp: Long
)
