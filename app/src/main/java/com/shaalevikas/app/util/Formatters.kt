package com.shaalevikas.app.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object Formatters {
    private val indiaLocale = Locale("en", "IN")
    private val currencyFormatter = NumberFormat.getCurrencyInstance(indiaLocale).apply {
        maximumFractionDigits = 0
    }
    private val shortDate = SimpleDateFormat("dd MMM", indiaLocale)
    private val longDate = SimpleDateFormat("dd MMM yyyy, hh:mm a", indiaLocale)

    fun currency(amount: Long): String = currencyFormatter.format(amount)

    fun compactCurrency(amount: Long): String {
        return when {
            amount >= 100_000L -> "Rs ${amount / 100_000f}".trimDecimal() + "L"
            amount >= 1_000L -> "Rs ${amount / 1_000f}".trimDecimal() + "K"
            else -> "Rs $amount"
        }
    }

    fun shortDate(timestamp: Long): String = shortDate.format(Date(timestamp))

    fun longDate(timestamp: Long): String = longDate.format(Date(timestamp))

    private fun String.trimDecimal(): String = replace(".0", "")
}
