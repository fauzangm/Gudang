package id.nocturne.offlinefirst.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val indonesia = Locale.forLanguageTag("id-ID")

fun Long.toDateTimeText(): String = SimpleDateFormat("dd MMM yyyy, HH:mm:ss", indonesia).format(Date(this))

fun Long.toTimeText(): String = SimpleDateFormat("HH:mm:ss", indonesia).format(Date(this))

/** Potong hash panjang untuk tampilan: "a1b2c3…f9e8". */
fun String.shortHash(): String = if (length <= 12) this else "${take(6)}…${takeLast(4)}"
