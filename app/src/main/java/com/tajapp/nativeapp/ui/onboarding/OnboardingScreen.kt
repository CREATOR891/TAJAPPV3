package com.tajapp.nativeapp.ui.onboarding

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tajapp.nativeapp.AppViewModel
import com.tajapp.nativeapp.core.LocalTaj
import com.tajapp.nativeapp.core.TajButton
import com.tajapp.nativeapp.core.TajChip
import com.tajapp.nativeapp.core.TajField
import com.tajapp.nativeapp.core.TajLogo
import com.tajapp.nativeapp.core.tajClickable
import com.tajapp.nativeapp.data.AccountType

/** One question per screen. The list of questions depends on the chosen occupation. */
private sealed interface Step {
    data object City : Step
    data object Role : Step
    data object Works : Step
    data class Text(val key: String, val title: String, val hint: String, val label: String) : Step
}

private fun stepsFor(role: AccountType): List<Step> = buildList {
    add(Step.City)
    add(Step.Role)
    when (role) {
        AccountType.RESIDENT -> Unit
        AccountType.TAXI -> {
            add(Step.Text("car_number", "Номер вашей машины", "Он будет виден пассажирам.", "Государственный номер, например 01 123 AB"))
            add(Step.Works)
        }
        AccountType.COURIER -> {
            add(Step.Text("delivers", "Что вы доставляете?", "Например: с базара, из магазинов, посылки.", "Что доставляете"))
            add(Step.Text("menu", "Ваше меню услуг", "Опишите, что и за сколько делаете. Цену вы согласуете с клиентом сами.", "Меню и условия"))
        }
        AccountType.SELLER -> add(Step.Text("sells", "Что вы продаёте?", "Например: домашнее печенье, лепёшки, одежда.", "Что продаёте"))
        AccountType.MASTER -> add(Step.Text("services", "Какие услуги вы оказываете?", "Например: ремонт, уборка, стрижка.", "Ваши услуги"))
    }
}

@Composable
fun OnboardingScreen(vm: AppViewModel, onDone: () -> Unit, onLogin: () -> Unit) {
    val c = LocalTaj.current
    LaunchedEffect(Unit) { vm.loadCities() }
    val steps = stepsFor(vm.accountType)
    var index by rememberSaveable { mutableStateOf(0) }
    if (index > steps.lastIndex) index = steps.lastIndex
    val step = steps[index]

    val valid = when (step) {
        Step.City -> vm.cityId != null
        Step.Role -> true
        Step.Works -> !vm.details["works_at"].isNullOrBlank()
        is Step.Text -> !vm.details[step.key].isNullOrBlank()
    }
    BackHandler(enabled = index > 0) { index -= 1 }

    Column(Modifier.fillMaxSize().background(c.bg).statusBarsPadding().navigationBarsPadding().imePadding()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            if (index > 0) {
                IconButton(
                    onClick = { index -= 1 },
                    modifier = Modifier.size(44.dp).clip(RoundedCornerShape(16.dp)).background(c.card).border(BorderStroke(1.dp, c.border), RoundedCornerShape(16.dp))
                ) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Назад", tint = c.text) }
            } else {
                TajLogo(40.dp, Modifier.padding(start = 2.dp))
            }
            Spacer(Modifier.size(14.dp))
            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                steps.forEachIndexed { i, _ ->
                    val color by animateColorAsState(if (i <= index) c.accent else c.border, tween(300), label = "bar")
                    Box(Modifier.weight(1f).height(5.dp).clip(RoundedCornerShape(3.dp)).background(color))
                }
            }
            Spacer(Modifier.size(12.dp))
            Text("${index + 1} из ${steps.size}", color = c.sub, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }

        AnimatedContent(
            targetState = step,
            modifier = Modifier.weight(1f),
            transitionSpec = {
                val forward = steps.indexOf(targetState) >= steps.indexOf(initialState)
                val dir = if (forward) 1 else -1
                (fadeIn(tween(350)) + slideInHorizontally(tween(350)) { it / 8 * dir })
                    .togetherWith(fadeOut(tween(200)) + slideOutHorizontally(tween(300)) { -it / 8 * dir })
            },
            label = "step"
        ) { s ->
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp)) {
                Spacer(Modifier.height(24.dp))
                when (s) {
                    Step.City -> CityStep(vm)
                    Step.Role -> RoleStep(vm)
                    Step.Works -> WorksStep(vm)
                    is Step.Text -> TextStep(vm, s)
                }
                Spacer(Modifier.height(24.dp))
            }
        }

        Column(
            Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TajButton(
                text = if (index == steps.lastIndex) "Продолжить к входу" else "Далее",
                onClick = { if (index == steps.lastIndex) onDone() else index += 1 },
                enabled = valid
            )
            TextButton(onClick = onLogin) {
                Text("Уже есть аккаунт? Войти", color = c.accentText, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun Title(title: String, hint: String) {
    val c = LocalTaj.current
    Text(title, color = c.text, fontSize = 30.sp, lineHeight = 34.sp, fontWeight = FontWeight.ExtraBold)
    Spacer(Modifier.height(10.dp))
    Text(hint, color = c.sub, fontSize = 15.sp, lineHeight = 22.sp)
    Spacer(Modifier.height(24.dp))
}

@Composable
private fun OptionRow(title: String, subtitle: String? = null, selected: Boolean, onClick: () -> Unit) {
    val c = LocalTaj.current
    val border by animateColorAsState(if (selected) c.accent else c.border, tween(200), label = "optBorder")
    val bg by animateColorAsState(if (selected) c.accentSoft else c.card, tween(200), label = "optBg")
    val dot by animateFloatAsState(if (selected) 1f else 0f, tween(200), label = "optDot")
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(bg)
            .border(BorderStroke(1.dp, border), RoundedCornerShape(18.dp))
            .tajClickable(onClick).padding(horizontal = 18.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, color = c.text, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
            if (subtitle != null) Text(subtitle, color = c.sub, fontSize = 13.sp)
        }
        Box(Modifier.size(22.dp).border(BorderStroke(2.dp, border), CircleShape).padding(4.dp)) {
            Box(Modifier.fillMaxSize().clip(CircleShape).background(c.accent.copy(alpha = dot)))
        }
    }
}

@Composable
private fun CityStep(vm: AppViewModel) {
    val c = LocalTaj.current
    Title("В каком вы городе?", "Это нужно, чтобы показывать места и людей рядом с вами.")
    when {
        vm.cities.isNotEmpty() -> Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            vm.cities.forEach { city -> OptionRow(city.nameRu, null, vm.cityId == city.id) { vm.cityId = city.id } }
        }
        vm.citiesError != null -> Column {
            Text(vm.citiesError.orEmpty(), color = c.text, fontSize = 15.sp)
            TextButton(onClick = { vm.loadCities() }) { Text("Повторить", color = c.accentText, fontWeight = FontWeight.Bold) }
        }
        else -> Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = c.accent)
        }
    }
}

@Composable
private fun RoleStep(vm: AppViewModel) {
    Title("Чем вы занимаетесь?", "От этого зависит, какие вопросы будут дальше и что вы увидите в приложении.")
    val hints = mapOf(
        AccountType.RESIDENT to "Хочу заказывать и покупать",
        AccountType.TAXI to "Вожу людей",
        AccountType.COURIER to "Доставляю с базара и из магазинов",
        AccountType.SELLER to "Продаю товары или выпечку",
        AccountType.MASTER to "Оказываю услуги"
    )
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        AccountType.entries.forEach { t ->
            OptionRow(t.label, hints[t], vm.accountType == t) { vm.accountType = t }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WorksStep(vm: AppViewModel) {
    Title("Где вы работаете?", "Пассажиры будут звонить на этот номер. Выберите диспетчерскую или укажите свой.")
    val options = listOf("Диспетчерская 1010", "Диспетчерская 9090", "Работаю сам")
    var choice by remember { mutableStateOf<String?>(null) }
    var custom by remember { mutableStateOf("") }
    fun push() { vm.details["works_at"] = listOfNotNull(choice, custom.trim().ifBlank { null }).joinToString(", ") }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { o -> TajChip(o, choice == o) { choice = o; push() } }
    }
    Spacer(Modifier.height(16.dp))
    TajField(custom, { custom = it; push() }, "Другой номер или адрес стоянки")
}

@Composable
private fun TextStep(vm: AppViewModel, s: Step.Text) {
    Title(s.title, s.hint)
    TajField(
        value = vm.details[s.key].orEmpty(),
        onChange = { vm.details[s.key] = it },
        label = s.label,
        keyboardType = KeyboardType.Text
    )
    Spacer(Modifier.height(12.dp))
    if (vm.accountType == AccountType.TAXI && s.key == "car_number") {
        Text("Фото машины и прав вы добавите в профиле после входа. Без них профиль водителя не проверят.", color = LocalTaj.current.sub, fontSize = 13.sp, lineHeight = 19.sp)
    }
}
