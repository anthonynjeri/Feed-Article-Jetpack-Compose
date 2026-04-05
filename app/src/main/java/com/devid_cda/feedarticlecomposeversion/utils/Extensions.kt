package com.devid_cda.feedarticlecomposeversion.utils

import android.icu.text.SimpleDateFormat
import java.util.Locale

fun String.isValidUsername(): Boolean = this.length >= 3
fun String.isValidPassword(): Boolean {
    return this.length >= 8 &&
            this.any { it.isUpperCase() } &&
            this.any { it.isLowerCase() } &&
            this.any { it.isDigit() } &&
            this.any { it in SPECIAL_CHARS }

}

fun String.isValidTitle(): Boolean = this.length <= 80

fun String.createdAtFormat(): String {
    return try {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
        val outputFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        val date = inputFormat.parse(this)
        date?.let { outputFormat.format(it) } ?: this
    } catch (e: Exception) {
        this
    }
}