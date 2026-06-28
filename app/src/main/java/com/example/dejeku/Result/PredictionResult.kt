package com.example.dejeku.Result

data class PredictionResult(
    val label: String,
    val confidence: Float,
    val recommendation: String,
    val index: Int
)