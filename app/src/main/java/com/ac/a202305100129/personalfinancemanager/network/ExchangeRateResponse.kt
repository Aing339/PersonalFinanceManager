package com.ac.a202305100129.personalfinancemanager.network

import com.google.gson.annotations.SerializedName

data class ExchangeRateResponse(
    @SerializedName("result")
    val result: String,

    @SerializedName("base")
    val baseCurrency: String,

    @SerializedName("rates")
    val rates: Map<String, Double>
)
