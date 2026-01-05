package com.dailybox.management.util

/**
 * Capitalizes the first letter of the string.
 * Example: "coca cola" -> "Coca cola"
 */
fun String.capitalizeFirstLetter(): String {
    return this.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
}

/**
 * Converts the string to Title Case (capitalizes the first letter of each word).
 * Example: "junior de la rocha" -> "Junior De La Rocha"
 */
fun String.toTitleCase(): String {
    return this.lowercase().split(" ").joinToString(" ") { 
        it.replaceFirstChar { char -> if (char.isLowerCase()) char.titlecase() else char.toString() } 
    }
}
