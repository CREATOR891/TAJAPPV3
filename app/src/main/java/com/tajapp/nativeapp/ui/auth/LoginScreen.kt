package com.tajapp.nativeapp.ui.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tajapp.nativeapp.AppViewModel
import com.tajapp.nativeapp.core.BackBar
import com.tajapp.nativeapp.core.LocalTaj
import com.tajapp.nativeapp.core.OtpInput
import com.tajapp.nativeapp.core.Staggered
import com.tajapp.nativeapp.core.TajButton
import com.tajapp.nativeapp.core.TajField
import com.tajapp.nativeapp.core.TajLogo

@Composable
fun LoginScreen(vm: AppViewModel, onBack: () -> Unit, onSignedIn: () -> Unit) {
    val c = LocalTaj.current
    LaunchedEffect(vm.signedIn) { if (vm.signedIn) onSignedIn() }

    Column(Modifier.fillMaxSize().background(c.bg).navigationBarsPadding().imePadding()) {
        BackBar("TAJ APP", null, onBack)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 24.dp)) {
            Spacer(Modifier.height(8.dp))
            Staggered(0) { TajLogo(56.dp) }
            Spacer(Modifier.height(20.dp))
            Staggered(1) {
                Column {
                    Text("Вход", color = c.text, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        if (vm.authenticated) "Вы уже вошли. Осталось указать номер телефона."
                        else "Мы пришлём 6-значный код на вашу почту.",
                        color = c.sub, fontSize = 15.sp
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
            Staggered(2) {
                Column {
                    if (!vm.authenticated) {
                        TajField(vm.email, { vm.email = it }, "Электронная почта", keyboardType = KeyboardType.Email)
                        Spacer(Modifier.height(12.dp))
                    }
                    TajField(vm.phone, { vm.phone = it }, "Номер телефона (обязательно)", keyboardType = KeyboardType.Phone)
                }
            }
            Spacer(Modifier.height(14.dp))
            AnimatedVisibility(vm.error != null, enter = fadeIn() + expandVertically(), exit = fadeOut() + shrinkVertically()) {
                Text(vm.error.orEmpty(), color = androidx.compose.ui.graphics.Color(0xFFFF7A7A), fontSize = 14.sp, modifier = Modifier.padding(bottom = 12.dp))
            }

            if (vm.authenticated) {
                TajButton("Продолжить", { vm.finishWithoutCode() }, loading = vm.busy)
            } else {
                TajButton(
                    text = if (vm.codeSent) "Отправить код ещё раз" else "Получить код",
                    onClick = { vm.sendCode() },
                    enabled = vm.cooldown == 0,
                    loading = vm.busy && !vm.codeSent
                )
                AnimatedVisibility(vm.codeSent, enter = fadeIn() + expandVertically(), exit = fadeOut() + shrinkVertically()) {
                    Column(Modifier.padding(top = 24.dp)) {
                        Text("Код из письма", color = c.text, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(12.dp))
                        OtpInput(vm.code, { vm.code = it })
                        Spacer(Modifier.height(10.dp))
                        Text(
                            if (vm.cooldown > 0) "Повторная отправка через ${vm.cooldown} с" else "Можно отправить код ещё раз",
                            color = c.sub, fontSize = 13.sp
                        )
                        Spacer(Modifier.height(16.dp))
                        TajButton("Войти", { vm.verify() }, enabled = vm.code.length == 6, loading = vm.busy)
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
