package com.example.rest_ui_projekti

import java.time.LocalDate
import java.time.format.DateTimeFormatter

data class RateResult(
    val value: Double,
    val date: String
)

fun calculateRate(
    rates: List<ExchangeRateInfo>,
    base: String,
    quote: String
): RateResult? {

    val formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")

    // Saman valuutan vaihtokurssi on aina 1
    if (base == quote) {
        return RateResult(
            value = 1.0,
            date = if (base == "EUR") "—" else {
                rates.firstOrNull { it.currency == base }
                    ?.exchangeRates
                    ?.maxByOrNull {
                        LocalDate.parse(it.observationDate, formatter)
                    }
                    ?.observationDate ?: "—"
            }
        )
    }

    // Haetaan valuuttojen kurssit valuuttatunnuksen perusteella
    val latestRates = rates.associate { currency ->
        currency.currency to currency.exchangeRates
    }

    // Selvitetään molempien valuuttojen yhteiset kurssipäivät
    val baseDates = if (base == "EUR") {
        null
    } else {
        latestRates[base]?.mapNotNull {
            runCatching { LocalDate.parse(it.observationDate, formatter) }.getOrNull()
        } ?: return null
    }

    val quoteDates = if (quote == "EUR") {
        null
    } else {
        latestRates[quote]?.mapNotNull {
            runCatching { LocalDate.parse(it.observationDate, formatter) }.getOrNull()
        } ?: return null
    }

    val commonDates = when {
        baseDates == null -> quoteDates ?: return null
        quoteDates == null -> baseDates
        else -> baseDates.intersect(quoteDates.toSet())
    }

    val latestDate = commonDates.maxOrNull() ?: return null

    // Haetaan kurssi valitulta päivältä
    fun getRate(currency: String): Double? {
        if (currency == "EUR") return 1.0

        val observation = latestRates[currency]?.firstOrNull {
            runCatching {
                LocalDate.parse(it.observationDate, formatter) == latestDate
            }.getOrDefault(false)
        }

        return observation?.asDouble()
    }

    val baseRate = getRate(base) ?: return null
    val quoteRate = getRate(quote) ?: return null

    return RateResult(
        value = quoteRate / baseRate,
        date = latestDate.format(formatter)
    )
}
