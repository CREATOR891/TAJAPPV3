package com.tajapp.nativeapp.data

import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.rpc
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ChatSearchParams(@SerialName("search_text") val searchText: String)

@Serializable
data class StartChatParams(@SerialName("target_user_id") val targetUserId: String)

@Serializable
data class PublicProfile(
    val id: String,
    @SerialName("full_name") val fullName: String? = null,
    @SerialName("account_type") val accountType: String = "personal",
    val profession: String? = null,
    @SerialName("avatar_path") val avatarPath: String? = null
)

@Serializable
data class ChatSummary(
    @SerialName("conversation_id") val conversationId: String,
    @SerialName("peer_user_id") val peerUserId: String,
    @SerialName("peer_name") val peerName: String,
    @SerialName("peer_avatar") val peerAvatar: String? = null,
    @SerialName("last_message") val lastMessage: String? = null,
    @SerialName("last_message_at") val lastMessageAt: String? = null
)

@Serializable
data class NewChatMessage(
    @SerialName("conversation_id") val conversationId: String,
    @SerialName("sender_id") val senderId: String,
    val body: String
)

@Serializable
data class ChatMessage(
    val id: String? = null,
    @SerialName("conversation_id") val conversationId: String,
    @SerialName("sender_id") val senderId: String,
    val body: String,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("deleted_at") val deletedAt: String? = null
)

class ChatRepository {
    private val client get() = Supa.client

    suspend fun searchUsers(text: String): List<PublicProfile> =
        client.postgrest.rpc("search_public_profiles", ChatSearchParams(text.trim())).decodeList()

    suspend fun myChats(): List<ChatSummary> =
        client.postgrest.rpc("list_my_chats").decodeList()

    suspend fun startDirectChat(userId: String): String =
        client.postgrest.rpc("start_direct_chat", StartChatParams(userId)).decodeAs()

    suspend fun messages(conversationId: String): List<ChatMessage> =
        client.from("messages").select {
            filter { eq("conversation_id", conversationId) }
        }.decodeList<ChatMessage>().filter { it.deletedAt == null }.sortedBy { it.createdAt.orEmpty() }

    suspend fun sendMessage(conversationId: String, senderId: String, body: String) {
        client.from("messages").insert(
            NewChatMessage(conversationId = conversationId, senderId = senderId, body = body.trim())
        )
    }
}
