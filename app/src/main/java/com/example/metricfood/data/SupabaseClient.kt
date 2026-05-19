//package com.example.metricfood.data

//import io.github.jan.supabase.createSupabaseClient
//import io.github.jan.supabase.postgrest.Postgrest
//import io.ktor.client.engine.okhttp.OkHttp

//object SupabaseConfig {
    //const val URL = "https://xqjbdulxwxkvtkvepvqk.supabase.co"

    //const val API_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6InhxamJkdWx4d3hrdnRrdmVwdnFrIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NDMxODMzNTIsImV4cCI6MjA1ODc1OTM1Mn0.S2wHh_1eUxZs8B6f_x7ZJ0vX-Qh7fS_4g4R8e9k7m3I"

    //val client = createSupabaseClient(URL, API_KEY) {
        // CORREGIDO: Forzamos el uso del motor OkHttp para evitar el crash en el inicio
        //httpEngine = OkHttp.create()

        //install(Postgrest)
    //}
//}