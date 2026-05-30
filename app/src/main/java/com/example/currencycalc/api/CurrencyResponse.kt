package com.example.currencycalc.api

import android.icu.util.CurrencyAmount

data class CurrencyResponse(
    val amount: Double,
    val base: String,
    val data: String,
    val rates: Map<String, Double>
)