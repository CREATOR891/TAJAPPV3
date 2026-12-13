package com.tajapp.nativeapp.data

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.storage.Storage

/**
 * Supabase client. Only the public URL and the publishable (anon) key live in the app.
 * The service_role key must never be placed here.
 */
object Supa {
    private const val URL = "https://fitgnxasgqezbffwibcg.supabase.co"
    private const val PUBLISHABLE_KEY = "sb_publishable_Zv9PYiSYIwwLzStYoCk2wA_0Yockep5"

    val client: SupabaseClient by lazy {
        createSupabaseClient(supabaseUrl = URL, supabaseKey = PUBLISHABLE_KEY) {
            install(Auth)
            install(Postgrest)
            install(Storage)
        }
    }
}
