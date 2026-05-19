package com.example.metricfood.model

import kotlinx.serialization.Serializable

@Serializable
data class Local(
    val id: Int? = null,
    val nombre: String,
    val direccion: String,
    val latitud: Double,
    val longitud: Double,
    val categoria: String
)