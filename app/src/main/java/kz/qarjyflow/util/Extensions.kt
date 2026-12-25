package kz.qarjyflow.util

import kz.qarjyflow.domain.model.Currencies
import kz.qarjyflow.domain.model.TransactionType
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs

private val dateFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")

private val moneySymbols: DecimalFormatSymbols = DecimalFormatSymbols(Locale.US).apply {
    groupingSeparator = ' '
    decimalSeparator = '.'
}

/**
 * Пайдаланушы енгізген соманы Double-ға айналдырады.
 * Бос орындар мен үтірді түсінеді: мысалы "1 000,50" -> 1000.5.
 */
fun String.toAmountOrNull(): Double? {
    val normalized = replace(" ", "")
        .replace("\u00A0", "")
        .replace(',', '.')
        .trim()
    if (normalized.isEmpty()) return null
    val value = normalized.toDoubleOrNull() ?: return null
    return if (value.isFinite()) value else null
}

/** Валюта кодына сәйкес қысқа белгіні қайтарады (KZT -> ₸). */
fun String.currencySymbol(): String = when (trim().uppercase(Locale.US)) {
    "KZT" -> "₸"
    "USD" -> "$"
    "EUR" -> "€"
    "RUB" -> "₽"
    "GBP" -> "£"
    else -> trim().uppercase(Locale.US)
}

/** Соманы оқылымды түрде пішімдейді: мысалы 15000.0 -> "15 000 ₸", 12.5 -> "12.50 $". */
fun Double.formatMoney(currency: String): String {
    val isWhole = abs(this - this.toLong()) < 0.005
    val pattern = if (isWhole) "#,##0" else "#,##0.00"
    val formatter = DecimalFormat(pattern, moneySymbols)
    return "${formatter.format(this)} ${currency.currencySymbol()}"
}

/** Кіріс не шығыс таңбасымен бірге пішімдеу: "+15 000 ₸" немесе "-2 500 ₸". */
fun Double.formatSignedMoney(type: TransactionType, currency: String): String {
    val sign = if (type == TransactionType.INCOME) "+" else "-"
    return "$sign${abs(this).formatMoney(currency)}"
}

/** Миллисекундты "dd.MM.yyyy" күніне айналдыру. */
fun Long.toDateText(zoneId: ZoneId = ZoneId.systemDefault()): String =
    Instant.ofEpochMilli(this).atZone(zoneId).format(dateFormatter)

/** Валюта коды қолдау көрсетілетін тізімде бар ма екенін тексеру. */
fun String.isValidCurrencyCode(): Boolean =
    trim().uppercase(Locale.US) in Currencies.supported

/** Ескертпе мәтінін артық бос орыннан тазалап, ұзындығын шектеу. */
fun String.cleanNote(maxLength: Int = 120): String =
    trim().replace(Regex("\\s+"), " ").take(maxLength)
