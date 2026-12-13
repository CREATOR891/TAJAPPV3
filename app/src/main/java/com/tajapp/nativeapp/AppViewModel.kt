package com.tajapp.nativeapp

import android.app.Application
import android.util.Patterns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.tajapp.nativeapp.core.AppPrefs
import com.tajapp.nativeapp.core.AppSettings
import com.tajapp.nativeapp.data.AccountType
import com.tajapp.nativeapp.data.AuthRepository
import com.tajapp.nativeapp.data.City
import com.tajapp.nativeapp.data.Place
import com.tajapp.nativeapp.data.PlacesRepository
import com.tajapp.nativeapp.data.Profile
import com.tajapp.nativeapp.data.ProfileRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class AppViewModel(app: Application) : AndroidViewModel(app) {
    private val prefs = AppPrefs(app)
    private val auth = AuthRepository()
    private val profiles = ProfileRepository()
    private val places = PlacesRepository()

    val settings: StateFlow<AppSettings> =
        prefs.settings.stateIn(viewModelScope, SharingStarted.Eagerly, AppSettings())

    fun setPalette(i: Int) { viewModelScope.launch { prefs.setPalette(i) } }
    fun setFollowSystem(v: Boolean) { viewModelScope.launch { prefs.setFollowSystem(v) } }

    // ---- start-up: where to go after the intro ----
    var startRoute by mutableStateOf<String?>(null)
        private set

    // ---- onboarding draft ----
    var cities by mutableStateOf<List<City>>(emptyList())
        private set
    var citiesError by mutableStateOf<String?>(null)
        private set
    var cityId by mutableStateOf<String?>(null)
    var accountType by mutableStateOf(AccountType.RESIDENT)
    val details = mutableStateMapOf<String, String>()

    fun loadCities() {
        if (cities.isNotEmpty()) return
        viewModelScope.launch {
            citiesError = null
            runCatching { profiles.cities() }
                .onSuccess { cities = it.sortedBy { c -> c.nameRu } }
                .onFailure { citiesError = "Не удалось загрузить города. Проверьте интернет." }
        }
    }

    fun onboardingValid(): Boolean {
        if (cityId == null) return false
        fun has(vararg keys: String) = keys.all { !details[it].isNullOrBlank() }
        return when (accountType) {
            AccountType.RESIDENT -> true
            AccountType.TAXI -> has("car_number", "works_at")
            AccountType.COURIER -> has("delivers", "menu")
            AccountType.SELLER -> has("sells")
            AccountType.MASTER -> has("services")
        }
    }

    // ---- sign-in ----
    var authenticated by mutableStateOf(false)
        private set
    var email by mutableStateOf("")
    var phone by mutableStateOf("")
    var code by mutableStateOf("")
    var codeSent by mutableStateOf(false)
        private set
    var cooldown by mutableIntStateOf(0)
        private set
    var busy by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var signedIn by mutableStateOf(false)
        private set

    private fun phoneValid() = phone.count { it.isDigit() } in 9..15

    fun sendCode() {
        if (busy || cooldown > 0) return
        val e = email.trim()
        if (!Patterns.EMAIL_ADDRESS.matcher(e).matches()) { error = "Введите правильную почту"; return }
        if (!phoneValid()) { error = "Введите номер телефона"; return }
        viewModelScope.launch {
            busy = true; error = null
            runCatching { auth.sendCode(e) }
                .onSuccess { codeSent = true; code = ""; startCooldown() }
                .onFailure { error = friendly(it) }
            busy = false
        }
    }

    private fun startCooldown() {
        viewModelScope.launch {
            cooldown = 60
            while (cooldown > 0) { delay(1000); cooldown -= 1 }
        }
    }

    fun verify() {
        if (busy) return
        if (code.length != 6) { error = "Введите 6 цифр из письма"; return }
        viewModelScope.launch {
            busy = true; error = null
            runCatching { auth.verifyCode(email.trim(), code) }
                .onSuccess { authenticated = true; saveProfileAndFinish() }
                .onFailure { error = friendly(it); busy = false }
        }
    }

    /** For a user who is already signed in but never finished onboarding. */
    fun finishWithoutCode() {
        if (busy) return
        if (!phoneValid()) { error = "Введите номер телефона"; return }
        viewModelScope.launch { busy = true; error = null; saveProfileAndFinish() }
    }

    private suspend fun saveProfileAndFinish() {
        val id = auth.userId()
        if (id == null) {
            error = "Не удалось определить аккаунт. Войдите ещё раз."
            busy = false
            return
        }
        runCatching {
            // A returning user may open Login directly. Restore the city already saved
            // in their profile instead of relying only on the onboarding screen state.
            val existingProfile = profiles.profile(id)
            val city = cityId ?: existingProfile?.cityId
            check(!city.isNullOrBlank()) {
                "Не выбран город. Нажмите стрелку назад и выберите свой город."
            }
            val json = buildJsonObject { details.forEach { (k, v) -> put(k, v.trim()) } }
            profiles.saveOnboarding(id, phone.trim(), city, accountType.key, json)
            val savedProfile = profiles.profile(id)
            check(savedProfile?.onboardingCompleted == true) {
                "Не удалось подтвердить сохранение профиля."
            }
            profile = savedProfile
        }.onSuccess { signedIn = true }
            .onFailure { error = it.message ?: "Не удалось сохранить профиль. Попробуйте ещё раз." }
        busy = false
    }

    private fun friendly(t: Throwable): String {
        val m = t.message.orEmpty().lowercase()
        return when {
            "expired" in m || "invalid" in m || "token" in m -> "Неверный или просроченный код"
            "rate" in m || "too many" in m || "seconds" in m -> "Слишком часто. Подождите минуту."
            else -> "Не получилось. Проверьте интернет и попробуйте ещё раз."
        }
    }

    fun signOut(onDone: () -> Unit) {
        viewModelScope.launch {
            runCatching { auth.signOut() }
            profile = null; authenticated = false; signedIn = false
            codeSent = false; code = ""; cityId = null; details.clear()
            onDone()
        }
    }

    // ---- home / profile data ----
    var profile by mutableStateOf<Profile?>(null)
        private set
    var profileEditBusy by mutableStateOf(false)
        private set
    var profileEditError by mutableStateOf<String?>(null)
        private set
    var profileEditSaved by mutableStateOf(false)
        private set

    fun updateProfileRoleAndStatus(type: AccountType, status: String, fullName: String) {
        if (profileEditBusy) return
        viewModelScope.launch {
            profileEditBusy = true
            profileEditError = null
            profileEditSaved = false
            val id = auth.userId()
            if (id == null) {
                profileEditError = "Сессия завершилась. Войдите в аккаунт ещё раз."
                profileEditBusy = false
                return@launch
            }
            runCatching {
                val current = profile ?: profiles.profile(id)
                val merged = buildJsonObject {
                    current?.onboardingDetails?.forEach { (key, value) -> put(key, value) }
                    put("status_text", status.trim())
                }
                profiles.updateAccountDetails(id, fullName.trim(), type.key, merged)
                profiles.profile(id) ?: error("Не удалось загрузить обновлённый профиль")
            }.onSuccess {
                profile = it
                profileEditSaved = true
            }.onFailure {
                profileEditError = it.message ?: "Не удалось сохранить изменения. Попробуйте ещё раз."
            }
            profileEditBusy = false
        }
    }
    var placesList by mutableStateOf<List<Place>>(emptyList())
        private set
    var placesLoaded by mutableStateOf(false)
        private set

    val cityName: String
        get() = cities.firstOrNull { it.id == (profile?.cityId ?: cityId) }?.nameRu ?: ""

    fun loadHome() {
        viewModelScope.launch {
            if (cities.isEmpty()) runCatching { profiles.cities() }.onSuccess { cities = it.sortedBy { c -> c.nameRu } }
            val id = auth.userId()
            if (profile == null && id != null) runCatching { profiles.profile(id) }.onSuccess { profile = it }
            val city = profile?.cityId ?: cityId
            if (city != null) {
                runCatching { places.inCity(city) }.onSuccess { placesList = it; placesLoaded = true }
            }
        }
    }

    init {
        viewModelScope.launch {
            startRoute = runCatching {
                auth.awaitReady()
                val id = auth.userId()
                if (id == null) "onboarding"
                else {
                    val p = profiles.profile(id)
                    profile = p
                    authenticated = true
                    email = auth.email().orEmpty()
                    if (p?.onboardingCompleted == true) "home" else "onboarding"
                }
            }.getOrDefault("onboarding")
        }
    }
}
