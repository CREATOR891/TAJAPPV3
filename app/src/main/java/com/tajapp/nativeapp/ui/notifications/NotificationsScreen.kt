package com.tajapp.nativeapp.ui.notifications

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import com.tajapp.nativeapp.core.BackBar
import com.tajapp.nativeapp.core.LocalTaj
import com.tajapp.nativeapp.data.Supa
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.launch
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
private data class AppNotification(
    val id: String,
    val title: String,
    val body: String,
    val kind: String = "general",
    @SerialName("read_at") val readAt: String? = null,
    @SerialName("created_at") val createdAt: String
)

@Serializable
private data class NotificationReadUpdate(@SerialName("read_at") val readAt: String)

@Composable
fun NotificationsScreen(onBack: () -> Unit) {
    val c = LocalTaj.current
    val scope = rememberCoroutineScope()
    val itemsState = remember { mutableStateListOf<AppNotification>() }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    val userId = Supa.client.auth.currentUserOrNull()?.id

    fun reload() {
        scope.launch {
            loading = true
            error = null
            runCatching {
                check(userId != null) { "Сначала войдите в аккаунт." }
                Supa.client.from("notifications").select {
                    filter { eq("user_id", userId) }
                }.decodeList<AppNotification>().sortedByDescending { it.createdAt }
            }.onSuccess { itemsState.clear(); itemsState.addAll(it) }
                .onFailure { error = "Не удалось загрузить уведомления. Проверьте подключение." }
            loading = false
        }
    }

    LaunchedEffect(userId) { reload() }

    Column(Modifier.fillMaxSize().background(c.bg)) {
        BackBar("Уведомления", "Важные события и сообщения TAJ APP", onBack)
        when {
            loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = c.accent) }
            error != null -> Column(Modifier.padding(22.dp)) { Text(error.orEmpty(), color = c.sub); androidx.compose.material3.TextButton(onClick = { reload() }) { Text("Повторить") } }
            itemsState.isEmpty() -> Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Text("Пока нет уведомлений. Здесь появятся обновления по вашим сервисам.", color = c.sub)
            }
            else -> LazyColumn(
                Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                items(itemsState, key = { it.id }) { item ->
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
                            .background(c.card).padding(15.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(Icons.Filled.Notifications, null, tint = c.accentText, modifier = Modifier.padding(top = 2.dp))
                        Column(Modifier.weight(1f).padding(start = 12.dp)) {
                            Text(item.title, color = c.text, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text(item.body, color = c.sub, fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp))
                            if (item.readAt == null) {
                                androidx.compose.material3.TextButton(
                                    onClick = {
                                        scope.launch {
                                            runCatching {
                                                Supa.client.from("notifications").update(
                                                    NotificationReadUpdate(java.time.Instant.now().toString())
                                                ) { filter { eq("id", item.id) } }
                                            }.onSuccess {
                                                val index = itemsState.indexOfFirst { it.id == item.id }
                                                if (index >= 0) itemsState[index] = item.copy(readAt = "read")
                                            }
                                        }
                                    }
                                ) { Text("Отметить прочитанным", color = c.accentText, fontSize = 12.sp) }
                            } else {
                                Text("Прочитано", color = c.sub, fontSize = 11.sp, modifier = Modifier.padding(top = 6.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}
