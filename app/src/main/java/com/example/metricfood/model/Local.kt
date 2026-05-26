package com.example.metricfood.model

// Este es el "molde" de datos que el ViewModel está buscando
data class Local(
    val id: String = "",
    val nombre: String = "",
    val categoria: String = "",
    val latitud: Double = 0.0,
    val longitud: Double = 0.0
)