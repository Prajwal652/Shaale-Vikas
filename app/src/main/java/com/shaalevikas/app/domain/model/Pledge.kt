package com.shaalevikas.app.domain.model

data class Pledge(
    val id: String,
    val needId: String,
    val supporterName: String,
    val type: PledgeType,
    val amount: Long,
    val note: String,
    val timestamp: Long,
    val fulfilled: Boolean
)
