package com.tajapp.nativeapp.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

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
    @SerialName("phone_number") val phone: String? = null,
    @SerialName("selected_city_id") val cityId: String? = null,
    @SerialName("account_type") val accountType: String = "resident",
    @SerialName("onboarding_completed") val onboardingCompleted: Boolean = false
)

@Serializable
data class Place(
    val id: String,
    val title: String,
    val module: String,
    val description: String? = null,
    val address: String? = null
)

enum class AccountType(val key: String, val label: String) {
    RESIDENT("resident", "Житель"),
    TAXI("taxi_driver", "Таксист"),
    COURIER("courier", "Курьер"),
    SELLER("seller", "Продавец"),
    MASTER("master", "Мастер")
}
