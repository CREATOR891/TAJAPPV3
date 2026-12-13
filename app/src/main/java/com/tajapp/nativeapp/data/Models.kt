package com.tajapp.nativeapp.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

@Serializable
data class City(
    val id: String,
    val slug: String,
    @SerialName("name_ru") val nameRu: String
)

@Serializable
data class Profile(
    val id: String,
    val email: String? = null,
    @SerialName("full_name") val fullName: String? = null,
    @SerialName("avatar_path") val avatarPath: String? = null,
    @SerialName("phone_number") val phone: String? = null,
    @SerialName("selected_city_id") val cityId: String? = null,
    @SerialName("account_type") val accountType: String = "personal",
    @SerialName("onboarding_completed") val onboardingCompleted: Boolean = false,
    @SerialName("onboarding_details") val onboardingDetails: JsonObject? = null
)

@Serializable
data class Place(
    val id: String,
    val title: String,
    val module: String,
    val description: String? = null,
    val address: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null
)

enum class AccountType(val key: String, val label: String) {
    RESIDENT("personal", "Житель"),
    TAXI("driver", "Таксист"),
    COURIER("courier", "Курьер"),
    SELLER("seller", "Продавец"),
    MASTER("specialist", "Мастер")
}
