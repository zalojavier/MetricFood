package com.example.metricfood.data

import com.example.metricfood.model.Local
import kotlinx.coroutines.delay

class MetricFoodRepository {

    // Esta es la función que el ViewModel está intentando llamar
    suspend fun getLocales(): List<Local> {

        delay(1000)

        return listOf(
            Local("1", "Under Pizza", "Pizzería", -33.0458, -71.6156),
            Local("2", "Café del Poeta", "Cafetería", -33.0465, -71.6130)
        )
    }
}