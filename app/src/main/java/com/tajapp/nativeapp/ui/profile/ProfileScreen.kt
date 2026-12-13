package com.tajapp.nativeapp.ui.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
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
import com.tajapp.nativeapp.data.Supa
import coil.compose.AsyncImage
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.launch
import java.util.UUID
import com.tajapp.nativeapp.ui.home.TajBottomBar
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.contentOrNull

@Composable
fun ProfileScreen(vm: AppViewModel, nav: NavHostController, onSignedOut: () -> Unit) {
    val c = LocalTaj.current
    LaunchedEffect(Unit) { vm.loadHome() }
    val p = vm.profile
    val type = AccountType.entries.firstOrNull { it.key == p?.accountType } ?: AccountType.RESIDENT
    val status = p?.onboardingDetails?.get("status_text")?.jsonPrimitive?.contentOrNull.orEmpty()
    var editOpen by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var avatarBusy by remember { mutableStateOf(false) }
    var avatarMessage by remember { mutableStateOf<String?>(null) }
    val avatarPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) scope.launch {
            val uid = Supa.client.auth.currentUserOrNull()?.id
            if (uid == null) { avatarMessage = "Войдите в аккаунт."; return@launch }
            avatarBusy = true
            runCatching {
                val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                    ?: throw IllegalStateException("Не удалось прочитать фото.")
                require(bytes.size <= 8 * 1024 * 1024) { "Фото должно быть меньше 8 МБ." }
                val mime = context.contentResolver.getType(uri) ?: "image/jpeg"
                val ext = if (mime == "image/png") "png" else if (mime == "image/webp") "webp" else "jpg"
                val path = "$uid/avatar_${UUID.randomUUID()}.$ext"
                Supa.client.storage.from("avatars").upload(path, bytes)
                Supa.client.from("profiles").update({ set("avatar_path", path) }) { filter { eq("id", uid) } }
                vm.loadHome()
                path
            }.onSuccess { avatarMessage = "Фото профиля обновлено." }
                .onFailure { avatarMessage = it.message?.take(150) ?: "Не удалось обновить фото." }
            avatarBusy = false
        }
    }

    Column(Modifier.fillMaxSize().background(c.bg)) {
        Column(Modifier.weight(1f).statusBarsPadding().padding(horizontal = 20.dp, vertical = 16.dp)) {
            Text("Профиль", color = c.text, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (!p?.avatarPath.isNullOrBlank()) {
                    AsyncImage(model = Supa.client.storage.from("avatars").publicUrl(p!!.avatarPath!!), contentDescription = "Фото профиля", modifier = Modifier.size(76.dp).clip(RoundedCornerShape(24.dp)))
                } else {
                    Column(Modifier.size(76.dp).clip(RoundedCornerShape(24.dp)).background(c.card), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center) {
                        Text((p?.fullName?.firstOrNull()?.uppercase() ?: "T"), color = c.accentText, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
                Column(Modifier.weight(1f).padding(start = 12.dp)) {
                    Text(p?.fullName ?: "Ваш профиль", color = c.text, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    Text("Фото видно другим пользователям", color = c.sub, fontSize = 11.sp)
                }
                Button(onClick = { avatarPicker.launch("image/*") }, enabled = !avatarBusy) { Text(if (avatarBusy) "…" else "Фото") }
            }
            avatarMessage?.let { Text(it, color = c.sub, fontSize = 12.sp) }
            Staggered(0) {
                Column(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(c.card)
                        .border(BorderStroke(1.dp, c.border), RoundedCornerShape(22.dp)).padding(18.dp)
                ) {
                    Row2("Почта", p?.email ?: vm.email.ifBlank { "—" })
                    Row2("Телефон", p?.phone ?: "—")
                    Row2("Город", vm.cityName.ifBlank { "—" })
                    Row2("Тип аккаунта", type.label)
                    Row2("Статус", status.ifBlank { "Пока не указан" })
                }
            }
            Spacer(Modifier.height(14.dp))
            Staggered(1) {
                TajButton("Изменить профиль", { editOpen = true })
            }
            if (vm.profileEditSaved) {
                Spacer(Modifier.height(8.dp))
                Text("Изменения сохранены", color = c.sub, fontSize = 13.sp)
            }
            vm.profileEditError?.let {
                Spacer(Modifier.height(8.dp))
                Text(it, color = c.text, fontSize = 13.sp)
            }
            Spacer(Modifier.height(16.dp))
            Staggered(2) { TajButton("Выйти", { vm.signOut(onSignedOut) }) }
        }
        TajBottomBar("profile", nav)
    }

    if (editOpen) {
        EditProfileDialog(
            initialType = type,
            initialStatus = status,
            initialName = p?.fullName.orEmpty(),
            busy = vm.profileEditBusy,
            onDismiss = { if (!vm.profileEditBusy) editOpen = false },
            onSave = { selectedType, newStatus, newName ->
                vm.updateProfileRoleAndStatus(selectedType, newStatus, newName)
                editOpen = false
            }
        )
    }
}

@Composable
private fun EditProfileDialog(
    initialType: AccountType,
    initialStatus: String,
    initialName: String,
    busy: Boolean,
    onDismiss: () -> Unit,
    onSave: (AccountType, String, String) -> Unit
) {
    val c = LocalTaj.current
    var selectedType by remember(initialType) { mutableStateOf(initialType) }
    var status by remember(initialStatus) { mutableStateOf(initialStatus) }
    var fullName by remember(initialName) { mutableStateOf(initialName) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Изменить профиль", color = c.text, fontWeight = FontWeight.Bold) },
        text = {
            Column {
                OutlinedTextField(value = fullName, onValueChange = { if (it.length <= 100) fullName = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Имя и фамилия") }, singleLine = true)
                Spacer(Modifier.height(10.dp))
                Text("Тип аккаунта", color = c.sub, fontSize = 13.sp)
                AccountType.entries.forEach { option ->
                    Row(
                        Modifier.fillMaxWidth().clickable { selectedType = option }.padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = selectedType == option, onClick = { selectedType = option })
                        Text(option.label, color = c.text)
                    }
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = status,
                    onValueChange = { if (it.length <= 180) status = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Чем вы занимаетесь?") },
                    placeholder = { Text("Например: доставляю заказы по Душанбе") },
                    supportingText = { Text("${status.length}/180") },
                    minLines = 2,
                    maxLines = 3
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(selectedType, status, fullName) }, enabled = !busy) {
                if (busy) CircularProgressIndicator() else Text("Сохранить")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss, enabled = !busy) { Text("Отмена") } },
        containerColor = c.card
    )
}

@Composable
private fun Row2(label: String, value: String) {
    val c = LocalTaj.current
    Column(Modifier.padding(vertical = 6.dp)) {
        Text(label, color = c.sub, fontSize = 12.sp)
        Text(value, color = c.text, fontSize = 16.sp, fontWeight = FontWeight.Bold)
    }
}
