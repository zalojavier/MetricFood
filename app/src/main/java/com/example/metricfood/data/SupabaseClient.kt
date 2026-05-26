package com.example.metricfood.data

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.gotrue.Auth
import io.ktor.client.engine.okhttp.OkHttp

object SupabaseConfig {
    const val URL = "https://xqjbdulxwxkvtkvepvqk.supabase.co"


    const val API_KEY = "sb_publishable_hQqIQVJb9f3lMg0Kkm2mHw_1eUxZs8B"

    val client = createSupabaseClient(URL, API_KEY) {
        httpEngine = OkHttp.create()
        install(Postgrest)
        install(Auth)
    }
}