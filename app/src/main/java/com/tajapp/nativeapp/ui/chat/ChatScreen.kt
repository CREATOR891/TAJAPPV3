package com.tajapp.nativeapp.ui.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tajapp.nativeapp.core.BackBar
import com.tajapp.nativeapp.core.LocalTaj
import com.tajapp.nativeapp.data.ChatMessage
import com.tajapp.nativeapp.data.ChatRepository
import com.tajapp.nativeapp.data.ChatSummary
import com.tajapp.nativeapp.data.PublicProfile
import com.tajapp.nativeapp.data.Supa
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.launch

@Composable
fun ChatScreen(
    conversationId: String?,
    title: String,
    onBack: () -> Unit,
    onOpenChat: (String, String) -> Unit
) {
    val c = LocalTaj.current
    val repository = remember { ChatRepository() }
    val scope = rememberCoroutineScope()
    val chats = remember { mutableStateListOf<ChatSummary>() }
    val messages = remember { mutableStateListOf<ChatMessage>() }
    var query by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<PublicProfile>>(emptyList()) }
    var draft by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var sending by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val userId = Supa.client.auth.currentUserOrNull()?.id
    val listState = rememberLazyListState()

    fun loadInbox() {
        scope.launch {
            loading = true
            error = null
            runCatching { repository.myChats() }
                .onSuccess { chats.clear(); chats.addAll(it) }
                .onFailure { error = "Не удалось загрузить чаты. Проверьте интернет." }
            loading = false
        }
    }

    fun loadMessages() {
        val id = conversationId ?: return
        scope.launch {
            loading = true
            error = null
            runCatching { repository.messages(id) }
                .onSuccess { messages.clear(); messages.addAll(it) }
                .onFailure { error = "Не удалось загрузить сообщения." }
            loading = false
        }
    }

    LaunchedEffect(conversationId) {
        if (conversationId == null) loadInbox() else loadMessages()
    }
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.lastIndex)
    }

    Column(Modifier.fillMaxSize().background(c.bg)) {
        BackBar(if (conversationId == null) "Сообщения" else title, if (conversationId == null) "Личные чаты TAJ APP" else "Личный чат", onBack)

        if (conversationId == null) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = query, onValueChange = { query = it },
                    modifier = Modifier.weight(1f),
                    label = { Text("Найти человека") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp)
                )
                TextButton(
                    onClick = {
                        if (query.trim().length >= 2) scope.launch {
                            loading = true; error = null
                            runCatching { repository.searchUsers(query) }
                                .onSuccess { results = it }
                                .onFailure { error = "Поиск временно недоступен." }
                            loading = false
                        }
                    }
                ) { Text("Найти", color = c.accentText, fontWeight = FontWeight.Bold) }
            }
            if (results.isNotEmpty()) {
                Text("Результаты поиска", color = c.sub, fontSize = 12.sp, modifier = Modifier.padding(start = 20.dp, top = 14.dp, bottom = 4.dp))
                LazyColumn(Modifier.height(190.dp).fillMaxWidth()) {
                    items(results, key = { it.id }) { person ->
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 5.dp)
                                .clip(RoundedCornerShape(16.dp)).background(c.card).padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(Modifier.size(40.dp).clip(CircleShape).background(c.accentSoft), contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.Chat, null, tint = c.accentText)
                            }
                            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                                Text(person.fullName ?: "Пользователь TAJ", color = c.text, fontWeight = FontWeight.Bold)
                                Text(person.profession ?: person.accountType, color = c.sub, fontSize = 12.sp)
                            }
                            TextButton(onClick = {
                                scope.launch {
                                    loading = true; error = null
                                    runCatching { repository.startDirectChat(person.id) }
                                        .onSuccess { onOpenChat(it, person.fullName ?: "Чат") }
                                        .onFailure { error = "Не удалось открыть чат. Попробуйте ещё раз." }
                                    loading = false
                                }
                            }) { Text("Написать", color = c.accentText) }
                        }
                    }
                }
            }
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Ваши чаты", color = c.text, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
                IconButton(onClick = { loadInbox() }) { Icon(Icons.Filled.Refresh, "Обновить", tint = c.accentText) }
            }
            if (loading && chats.isEmpty()) {
                Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = c.accent) }
            } else if (chats.isEmpty()) {
                Box(Modifier.fillMaxWidth().weight(1f).padding(28.dp), contentAlignment = Alignment.Center) {
                    Text("Пока нет сообщений. Найдите человека выше и начните беседу.", color = c.sub, fontSize = 14.sp)
                }
            } else {
                LazyColumn(Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(chats, key = { it.conversationId }) { chat ->
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 18.dp).clip(RoundedCornerShape(18.dp))
                                .background(c.card).padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(Modifier.size(44.dp).clip(CircleShape).background(c.accentSoft), contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.Chat, null, tint = c.accentText)
                            }
                            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                                Text(chat.peerName, color = c.text, fontWeight = FontWeight.Bold)
                                Text(chat.lastMessage ?: "Начните общение", color = c.sub, fontSize = 12.sp, maxLines = 1)
                            }
                            TextButton(onClick = { onOpenChat(chat.conversationId, chat.peerName) }) {
                                Text("Открыть", color = c.accentText)
                            }
                        }
                    }
                }
            }
        } else {
            Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Сообщения защищены доступом участников чата.", color = c.sub, fontSize = 11.sp, modifier = Modifier.weight(1f))
                IconButton(onClick = { loadMessages() }) { Icon(Icons.Filled.Refresh, "Обновить", tint = c.accentText) }
            }
            if (loading && messages.isEmpty()) {
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = c.accent) }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 14.dp),
                    state = listState,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(messages, key = { it.id ?: it.createdAt.orEmpty() + it.body }) { message ->
                        val mine = message.senderId == userId
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start) {
                            Text(
                                message.body,
                                color = c.text,
                                fontSize = 14.sp,
                                modifier = Modifier.clip(
                                    RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = if (mine) 16.dp else 4.dp, bottomEnd = if (mine) 4.dp else 16.dp)
                                ).background(if (mine) c.accentSoft else c.card).padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }
            Row(
                Modifier.fillMaxWidth().padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = draft, onValueChange = { if (it.length <= 4000) draft = it },
                    modifier = Modifier.weight(1f), placeholder = { Text("Сообщение…") },
                    shape = RoundedCornerShape(18.dp), maxLines = 4
                )
                IconButton(
                    enabled = draft.isNotBlank() && !sending,
                    onClick = {
                        val text = draft.trim()
                        val sender = userId
                        if (sender != null && text.isNotEmpty()) scope.launch {
                            sending = true; error = null
                            runCatching { repository.sendMessage(conversationId, sender, text) }
                                .onSuccess { draft = ""; loadMessages() }
                                .onFailure { error = "Сообщение не отправлено. Проверьте подключение." }
                            sending = false
                        }
                    }
                ) { Icon(Icons.Filled.Send, "Отправить", tint = c.accentText) }
            }
        }
        if (error != null) {
            Text(error.orEmpty(), color = MaterialTheme.colorScheme.error, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp))
        }
    }
}
