package com.tajapp.nativeapp.data

import io.github.jan.supabase.auth.OtpType
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.OTP
import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.json.JsonObject

class AuthRepository {
    private val auth get() = Supa.client.auth

    suspend fun awaitReady() { auth.awaitInitialization() }

    fun userId(): String? = auth.currentUserOrNull()?.id
    fun email(): String? = auth.currentUserOrNull()?.email

    /** Sends a one-time code to the e-mail (the Supabase mail template must contain {{ .Token }}). */
    suspend fun sendCode(email: String) {
        auth.signInWith(OTP) {
            this.email = email
            createUser = true
        }
    }

    suspend fun verifyCode(email: String, code: String) {
        auth.verifyEmailOtp(type = OtpType.Email.EMAIL, email = email, token = code)
    }

    suspend fun signOut() { auth.signOut() }
}

class ProfileRepository {
    private val client get() = Supa.client

    suspend fun cities(): List<City> =
        client.from("cities").select().decodeList<City>()

    suspend fun profile(userId: String): Profile? =
        client.from("profiles").select { filter { eq("id", userId) } }.decodeSingleOrNull<Profile>()

    suspend fun updateAccountDetails(userId: String, fullName: String, accountType: String, details: JsonObject) {
        client.from("profiles").update({
            set("full_name", fullName)
            set("account_type", accountType)
            set("onboarding_details", details)
        }) { filter { eq("id", userId) } }
    }

    suspend fun saveOnboarding(userId: String, phone: String, cityId: String, accountType: String, details: JsonObject) {
        client.from("profiles").update({
            set("phone_number", phone)
            set("selected_city_id", cityId)
            set("account_type", accountType)
            set("onboarding_details", details)
            set("onboarding_completed", true)
        }) { filter { eq("id", userId) } }
    }
}

class PlacesRepository {
    /** Real, published places of the city. Returns an empty list when nobody has added anything yet. */
    suspend fun inCity(cityId: String): List<Place> =
        Supa.client.from("places_and_services").select {
            filter { eq("city_id", cityId) }
            limit(10)
        }.decodeList<Place>()
}
