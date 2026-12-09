package com.example.rest_ui_projekti

import okhttp3.ResponseBody
import retrofit2.Retrofit
import retrofit2.http.GET
import retrofit2.http.Query
import com.google.gson.Gson
import java.time.LocalDate
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

interface ReferenceRatesApi {

    @GET("api/V2")
    suspend fun getRates(
        @Query("startDate") startDate: String,
        @Query("endDate") endDate: String,
        @Query("currencies") currencies: String? = null
    ): ResponseBody

    @GET("api/V2")
    suspend fun getHistoricalRates(
        @Query("startDate") startDate: String,
        @Query("endDate") endDate: String,
        @Query("currencies") currencies: String
    ): ResponseBody
}




object RetrofitInstance {

    private const val BASE_URL =
        "https://api.boffsaopendata.fi/referencerates/v2/"

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    val api: ReferenceRatesApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .build()
            .create(ReferenceRatesApi::class.java)
    }

    suspend fun fetchRates(): List<ExchangeRateInfo> {
        val endDate = LocalDate.now()
        val startDate = endDate.minusDays(14)

        val response = api.getRates(
            startDate = startDate.toString(),
            endDate = endDate.toString()
        )

        val json = response.use {
            it.byteStream()
                .bufferedReader(Charsets.UTF_16LE)
                .use { reader -> reader.readText() }
        }

        return Gson().fromJson(
            json,
            Array<ExchangeRateInfo>::class.java
        ).toList()
    }

    suspend fun fetchHistoricalRates(
        currency: String,
        years: Long
    ): List<ExchangeRateInfo> {

        val endDate = LocalDate.now()
        val startDate = endDate.minusYears(years)

        val response = api.getHistoricalRates(
            startDate = startDate.toString(),
            endDate = endDate.toString(),
            currencies = currency
        )

        val json = response.use {
            it.byteStream()
                .bufferedReader(Charsets.UTF_16LE)
                .use { reader -> reader.readText() }
        }

        return Gson().fromJson(
            json,
            Array<ExchangeRateInfo>::class.java
        ).toList()
    }
}
