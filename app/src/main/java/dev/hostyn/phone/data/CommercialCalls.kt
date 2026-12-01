package dev.hostyn.phone.data

import android.content.Context

/**
 * Spain's numbers for commercial calls: nine digits starting with 400 (Ley de Servicios de Atención
 * a la Clientela; mandatory since 17 October 2026). Companies must use them for sales calls, they
 * can't be used for customer service, and they only make calls: calling them back doesn't work.
 *
 * Matches "+34 400 12 34 56", "0034400123456" and, when the phone is in Spain, "400 12 34 56".
 */
fun isCommercialNumber(number: String, countryIso: String?): Boolean {
    val digits = number.filter { it.isDigit() }
    // Without its country code: the number after +, or after the 00 international prefix.
    val international = when {
        number.trimStart().startsWith("+") -> digits
        digits.startsWith("00") -> digits.drop(2)
        else -> null
    }
    val national = when {
        international != null -> if (international.startsWith("34")) international.drop(2) else return false
        countryIso.equals("ES", ignoreCase = true) -> digits
        else -> return false
    }
    return national.length == 9 && national.startsWith("400")
}

fun isCommercialNumber(context: Context, number: String): Boolean =
    number.isNotBlank() && isCommercialNumber(number, countryIso(context))

/** "+34 400 12 34 56", or "400 12 34 56" when dialled without the country code, like other Spanish numbers. */
internal fun formatCommercial(number: String): String {
    val national = number.filter { it.isDigit() }.takeLast(9)
    val grouped = "${national.take(3)} ${national.substring(3, 5)} ${national.substring(5, 7)} ${national.substring(7)}"
    return if (number.filter { it.isDigit() }.length > 9) "+34 $grouped" else grouped
}
