package com.shotcheck.app.core.util

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

object Formatos {
    private val locale = Locale("es", "MX")

    fun fechaLarga(millis: Long): String = runCatching {
        val d = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()
        d.format(DateTimeFormatter.ofPattern("dd 'de' MMMM, yyyy", locale))
    }.getOrDefault("")

    fun fechaCorta(millis: Long): String = runCatching {
        val d = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()
        d.format(DateTimeFormatter.ofPattern("dd/MM/yy"))
    }.getOrDefault("")

    fun horaCorta(minutos: Int): String {
        val total = ((minutos % (24 * 60)) + (24 * 60)) % (24 * 60)
        val h24 = total / 60
        val m = total % 60
        val suf = if (h24 >= 12) "p. m." else "a. m."
        val h12 = when (val x = h24 % 12) { 0 -> 12; else -> x }
        return String.format(locale, "%d:%02d %s", h12, m, suf)
    }

    fun horaCortaMayus(minutos: Int): String = horaCorta(minutos).uppercase(locale)

    fun precio(valor: Int): String = "$$valor"

    fun hoyUtcMillis(): Long =
        LocalDate.now().atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
}
