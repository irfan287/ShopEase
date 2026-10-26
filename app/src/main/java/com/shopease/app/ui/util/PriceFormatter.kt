package com.shopease.app.ui.util

import java.text.NumberFormat
import java.util.Locale

private val inrFormatter: NumberFormat =
    NumberFormat.getCurrencyInstance(Locale.forLanguageTag("en-IN")).apply {
        maximumFractionDigits = 0
    }

// Formats a number as Indian Rupees, e.g. 124999.0 -> "₹1,24,999"
fun formatInr(amount: Double): String = inrFormatter.format(amount)

// Converts an API slug to a readable name, e.g. "mens-shirts" -> "Mens Shirts"
fun String.toDisplayName(): String =
    split("-").joinToString(" ") { word ->
        word.replaceFirstChar { it.uppercase() }
    }
