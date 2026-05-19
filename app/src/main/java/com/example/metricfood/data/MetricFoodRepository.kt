//package com.example.metricfood.data

//import com.example.metricfood.model.Local
//import io.github.jan.supabase.postgrest.postgrest
//import kotlinx.coroutines.Dispatchers
//import kotlinx.coroutines.withContext

//class MetricFoodRepository {
    //private val client = SupabaseConfig.client

    //suspend fun getLocales(): List<Local> {
        //return withContext(Dispatchers.IO) {
            //client.postgrest["locales"].select().decodeList<Local>()
        //}
    //}
//}