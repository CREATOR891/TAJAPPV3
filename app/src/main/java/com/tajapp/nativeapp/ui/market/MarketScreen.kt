package com.tajapp.nativeapp.ui.market

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import androidx.navigation.NavHostController
import com.tajapp.nativeapp.AppViewModel
import com.tajapp.nativeapp.core.BackBar
import com.tajapp.nativeapp.core.LocalTaj
import com.tajapp.nativeapp.data.Supa
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.launch
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
private data class MarketListing(
    val id: String,
    val title: String,
    val description: String,
    val category: String,
    val price: Double,
    val currency: String = "TJS",
    val status: String,
    @SerialName("image_paths") val imagePaths: List<String> = emptyList()
)

@Serializable
private data class NewMarketListing(
    @SerialName("seller_id") val sellerId: String,
    @SerialName("city_id") val cityId: String,
    val category: String,
    val title: String,
    val description: String,
    val price: Double,
    val currency: String = "TJS",
    val phone: String,
    @SerialName("image_paths") val imagePaths: List<String>
)

@Composable
fun MarketScreen(vm: AppViewModel, nav: NavHostController) {
    val c = LocalTaj.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val listings = remember { mutableStateListOf<MarketListing>() }
    val categories = listOf("Электроника", "Одежда", "Дом и быт", "Авто и запчасти", "Услуги", "Другое")
    var category by remember { mutableStateOf(categories.first()) }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var selectedPhotos by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var menu by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(true) }
    var sending by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var info by remember { mutableStateOf<String?>(null) }
    val userId = Supa.client.auth.currentUserOrNull()?.id
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris ->
        selectedPhotos = uris.filter { context.contentResolver.getType(it)?.startsWith("image/") == true }.take(4)
    }

    fun loadListings() {
        scope.launch {
            loading = true
            runCatching { Supa.client.from("market_listings").select().decodeList<MarketListing>() }
                .onSuccess { rows -> listings.clear(); listings.addAll(rows.filter { it.status == "approved" || it.status == "pending" }.sortedByDescending { it.status == "approved" }) }
                .onFailure { error = "Не удалось загрузить объявления." }
            loading = false
        }
    }

    LaunchedEffect(Unit) {
        vm.loadHome()
        loadListings()
    }

    Column(Modifier.fillMaxSize().background(c.bg)) {
        BackBar("TAJ MARKET", "Покупка и продажа в вашем городе", onBack = { nav.popBackStack() })
        LazyColumn(
            Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Column(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(c.card).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Разместить объявление", color = c.text, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                    OutlinedTextField(value = title, onValueChange = { if (it.length <= 120) title = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Название") }, singleLine = true)
                    TextButton(onClick = { menu = true }) { Text("Категория: $category  ▾", color = c.accentText) }
                    DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                        categories.forEach { value -> DropdownMenuItem(text = { Text(value) }, onClick = { category = value; menu = false }) }
                    }
                    OutlinedTextField(value = description, onValueChange = { if (it.length <= 3000) description = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Описание (от 5 символов)") }, minLines = 3, maxLines = 5)
                    OutlinedTextField(value = price, onValueChange = { if (it.length <= 12 && it.all { ch -> ch.isDigit() || ch == '.' }) price = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Цена в сомони (TJS)") }, singleLine = true)
                    TextButton(onClick = { picker.launch("image/*") }) { Text("Добавить фотографии (${selectedPhotos.size}/4)", color = c.accentText) }
                    Text("Для публикации нужно хотя бы 1 фото. Объявление сначала проверяется модерацией.", color = c.sub, fontSize = 12.sp)
                    Button(
                        onClick = {
                            val uid = userId
                            val profile = vm.profile
                            val amount = price.toDoubleOrNull()
                            if (uid == null) { error = "Войдите в аккаунт."; return@Button }
                            if (profile?.cityId.isNullOrBlank()) { error = "Сначала выберите город в профиле."; return@Button }
                            if (profile?.phone.isNullOrBlank()) { error = "Добавьте номер телефона в профиль."; return@Button }
                            if (title.trim().length < 2 || description.trim().length < 5 || amount == null || amount < 0.0 || selectedPhotos.isEmpty()) {
                                error = "Проверьте название, описание, цену и добавьте хотя бы одно фото."; return@Button
                            }
                            scope.launch {
                                sending = true; error = null; info = null
                                runCatching {
                                    val paths = selectedPhotos.mapIndexed { index, uri ->
                                        val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                                            ?: throw IllegalStateException("Не удалось прочитать фотографию.")
                                        require(bytes.size <= 8 * 1024 * 1024) { "Каждое фото должно быть меньше 8 МБ." }
                                        val mime = context.contentResolver.getType(uri) ?: "image/jpeg"
                                        val ext = if (mime == "image/png") "png" else if (mime == "image/webp") "webp" else "jpg"
                                        val path = "$uid/market_${UUID.randomUUID()}_${index}.$ext"
                                        Supa.client.storage.from("place-images").upload(path, bytes)
                                        path
                                    }
                                    Supa.client.from("market_listings").insert(
                                        NewMarketListing(
                                            sellerId = uid,
                                            cityId = profile!!.cityId!!,
                                            category = category,
                                            title = title.trim(),
                                            description = description.trim(),
                                            price = amount,
                                            phone = profile.phone!!,
                                            imagePaths = paths
                                        )
                                    )
                                }.onSuccess {
                                    title = ""; description = ""; price = ""; selectedPhotos = emptyList()
                                    info = "Объявление отправлено на проверку модератору."
                                    loadListings()
                                }.onFailure {
                                    error = it.message?.take(180) ?: "Не удалось опубликовать объявление."
                                }
                                sending = false
                            }
                        },
                        enabled = !sending,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = c.accent, contentColor = c.onAccent)
                    ) { Text(if (sending) "Публикуем…" else "Отправить на проверку", fontWeight = FontWeight.Bold) }
                    if (sending) CircularProgressIndicator(color = c.accent)
                    error?.let { Text(it, color = c.sub, fontSize = 12.sp) }
                    info?.let { Text(it, color = c.accentText, fontSize = 12.sp) }
                }
            }
            item { Text("Объявления", color = c.text, fontWeight = FontWeight.ExtraBold, fontSize = 19.sp, modifier = Modifier.padding(top = 8.dp)) }
            if (loading) {
                item { Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = c.accent) } }
            } else if (listings.isEmpty()) {
                item { Text("Пока нет опубликованных объявлений. Добавьте первое!", color = c.sub, modifier = Modifier.padding(12.dp)) }
            } else {
                items(listings, key = { it.id }) { item ->
                    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(c.card).padding(15.dp)) {
                        if (item.imagePaths.isNotEmpty()) {
                            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                item.imagePaths.take(4).forEach { path ->
                                    AsyncImage(model = Supa.client.storage.from("place-images").publicUrl(path), contentDescription = "Фото объявления", modifier = Modifier.size(112.dp).clip(RoundedCornerShape(12.dp)))
                                }
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(item.title, color = c.text, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            Text(if (item.status == "pending") "На проверке" else "Опубликовано", color = c.accentText, fontSize = 11.sp)
                        }
                        Text(item.description, color = c.sub, fontSize = 13.sp, modifier = Modifier.padding(top = 5.dp))
                        Text("${item.price} сомони", color = c.accentText, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(top = 7.dp))
                        Text("Фото: ${item.imagePaths.size} · ${item.category}", color = c.sub, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
                    }
                }
            }
        }
    }
}
