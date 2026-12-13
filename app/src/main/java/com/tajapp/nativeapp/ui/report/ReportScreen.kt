package com.tajapp.nativeapp.ui.report

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import com.tajapp.nativeapp.core.BackBar
import com.tajapp.nativeapp.core.LocalTaj
import com.tajapp.nativeapp.data.Supa
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.launch
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
private data class NewReport(
    @SerialName("reporter_id") val reporterId: String,
    @SerialName("target_type") val targetType: String,
    val reason: String,
    val details: String? = null
)

@Composable
fun ReportScreen(onBack: () -> Unit) {
    val c = LocalTaj.current
    val scope = rememberCoroutineScope()
    val userId = Supa.client.auth.currentUserOrNull()?.id
    val types = listOf("user" to "Пользователь", "listing" to "Объявление", "business" to "Компания или сервис", "driver" to "Водитель", "order" to "Заказ", "review" to "Отзыв")
    val reasons = listOf("Спам или мошенничество", "Оскорбления или травля", "Неподходящий контент", "Неверная информация", "Нарушение правил", "Другая проблема")
    var type by remember { mutableStateOf(types.first()) }
    var reason by remember { mutableStateOf(reasons.first()) }
    var details by remember { mutableStateOf("") }
    var menuType by remember { mutableStateOf(false) }
    var menuReason by remember { mutableStateOf(false) }
    var sending by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var success by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().background(c.bg)) {
        BackBar("Жалобы и поддержка", "Помогите сделать TAJ APP безопаснее", onBack)
        Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("На что хотите пожаловаться?", color = c.text, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
            Column {
                Text("Тип обращения", color = c.sub, fontSize = 12.sp)
                TextButton(onClick = { menuType = true }) { Text(type.second + "  ▾", color = c.accentText) }
                DropdownMenu(expanded = menuType, onDismissRequest = { menuType = false }) {
                    types.forEach { item -> DropdownMenuItem(text = { Text(item.second) }, onClick = { type = item; menuType = false }) }
                }
            }
            Column {
                Text("Причина", color = c.sub, fontSize = 12.sp)
                TextButton(onClick = { menuReason = true }) { Text(reason + "  ▾", color = c.accentText) }
                DropdownMenu(expanded = menuReason, onDismissRequest = { menuReason = false }) {
                    reasons.forEach { item -> DropdownMenuItem(text = { Text(item) }, onClick = { reason = item; menuReason = false }) }
                }
            }
            OutlinedTextField(
                value = details, onValueChange = { if (it.length <= 2000) details = it },
                modifier = Modifier.fillMaxWidth(), label = { Text("Подробности (необязательно)") },
                minLines = 4, maxLines = 6, shape = RoundedCornerShape(16.dp)
            )
            Text("Не указывайте пароли, коды подтверждения или банковские данные.", color = c.sub, fontSize = 12.sp)
            Button(
                onClick = {
                    val id = userId
                    if (id == null) { message = "Сначала войдите в аккаунт."; success = false }
                    else scope.launch {
                        sending = true; message = null
                        runCatching {
                            Supa.client.from("user_reports").insert(
                                NewReport(id, type.first, reason, details.trim().ifBlank { null })
                            )
                        }.onSuccess {
                            success = true
                            message = "Обращение отправлено. Спасибо за помощь!"
                            details = ""
                        }.onFailure {
                            success = false
                            message = "Не удалось отправить. Проверьте интернет и попробуйте позже."
                        }
                        sending = false
                    }
                },
                enabled = !sending,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = c.accent, contentColor = c.onAccent)
            ) { Text(if (sending) "Отправляем…" else "Отправить обращение", fontWeight = FontWeight.Bold) }
            if (message != null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(message.orEmpty(), color = if (success) c.accentText else c.sub, fontSize = 13.sp)
                }
            }
        }
    }
}
