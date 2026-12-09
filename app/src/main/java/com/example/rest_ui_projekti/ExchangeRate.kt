
package com.example.rest_ui_projekti

import com.google.gson.annotations.SerializedName

data class ExchangeRateInfo(
    @SerializedName("Currency")
    val currency: String,

    @SerializedName("CurrencyDenom")
    val currencyDenom: String,

    @SerializedName("CurrencyNameFi")
    val currencyNameFi: String?,

    @SerializedName("CurrencyNameEn")
    val currencyNameEn: String?,

    @SerializedName("ExchangeRates")
    val exchangeRates: List<RateObservation>
)

data class RateObservation(
    @SerializedName("ObservationDate")
    val observationDate: String,

    @SerializedName("Value")
    val value: String
) {
    fun asDouble(): Double? {
        return value.replace(',', '.').toDoubleOrNull()
    }
}
