package com.tajapp.nativeapp.ui.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.tajapp.nativeapp.AppViewModel
import com.tajapp.nativeapp.core.LocalTaj
import com.tajapp.nativeapp.core.Staggered
import com.tajapp.nativeapp.core.TajButton
import com.tajapp.nativeapp.data.AccountType
import com.tajapp.nativeapp.ui.home.TajBottomBar

@Composable
fun ProfileScreen(vm: AppViewModel, nav: NavHostController, onSignedOut: () -> Unit) {
    val c = LocalTaj.current
    LaunchedEffect(Unit) { vm.loadHome() }
    val p = vm.profile
    val type = AccountType.entries.firstOrNull { it.key == p?.accountType }?.label ?: AccountType.RESIDENT.label

    Column(Modifier.fillMaxSize().background(c.bg)) {
        Column(Modifier.weight(1f).statusBarsPadding().padding(horizontal = 20.dp, vertical = 16.dp)) {
            Text("Профиль", color = c.text, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(16.dp))
            Staggered(0) {
                Column(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(c.card)
                        .border(BorderStroke(1.dp, c.border), RoundedCornerShape(22.dp)).padding(18.dp)
                ) {
                    Row2("Почта", p?.email ?: vm.email.ifBlank { "—" })
                    Row2("Телефон", p?.phone ?: "—")
                    Row2("Город", vm.cityName.ifBlank { "—" })
                    Row2("Профессия", type)
                }
            }
            Spacer(Modifier.height(20.dp))
            Staggered(1) { TajButton("Выйти", { vm.signOut(onSignedOut) }) }
        }
        TajBottomBar("profile", nav)
    }
}

@Composable
private fun Row2(label: String, value: String) {
    val c = LocalTaj.current
    Column(Modifier.padding(vertical = 6.dp)) {
        Text(label, color = c.sub, fontSize = 12.sp)
        Text(value, color = c.text, fontSize = 16.sp, fontWeight = FontWeight.Bold)
    }
}
