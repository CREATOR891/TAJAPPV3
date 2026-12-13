package com.tajapp.nativeapp.ui.home

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeliveryDining
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Handyman
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalTaxi
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.tajapp.nativeapp.AppViewModel
import com.tajapp.nativeapp.core.LocalTaj
import com.tajapp.nativeapp.core.Staggered
import com.tajapp.nativeapp.core.TajPalettes
import com.tajapp.nativeapp.core.tajClickable
import com.tajapp.nativeapp.goTab
import com.tajapp.nativeapp.soonRoute
import kotlinx.coroutines.launch

private data class Module(val pre: String, val name: String, val icon: ImageVector)

private val modules = listOf(
    Module("TAJ", "TAXI", Icons.Filled.LocalTaxi),
    Module("TAJ", "FOOD", Icons.Filled.Restaurant),
    Module("TAJ", "DELIVERY", Icons.Filled.DeliveryDining),
    Module("TAJ", "MARKET", Icons.Filled.ShoppingBag),
    Module("TAJ", "SERVICES", Icons.Filled.Handyman),
    Module("TAJ", "FIT", Icons.Filled.FitnessCenter),
    Module("TAJ", "SHOPS", Icons.Filled.Storefront),
    Module("", "ЕЩЁ", Icons.Filled.MoreHoriz)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(vm: AppViewModel, nav: NavHostController, onOpenSection: (String) -> Unit) {
    val c = LocalTaj.current
    LaunchedEffect(Unit) { vm.loadHome() }
    var showSettings by remember { mutableStateOf(false) }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(drawerContainerColor = c.nav) {
                Column(Modifier.fillMaxWidth().padding(20.dp)) {
                    Text("TAJ APP", color = c.text, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp)
                    Text(vm.cityName.ifBlank { "Таджикистан" }, color = c.accentText, fontSize = 13.sp)
                }
                NavigationDrawerItem(
                    label = { Text("Сообщения TAJ", fontWeight = FontWeight.Bold) },
                    selected = false, icon = { Icon(Icons.Filled.Chat, null) },
                    onClick = { scope.launch { drawerState.close() }; nav.navigate("chats") }
                )
                NavigationDrawerItem(
                    label = { Text("Карта и поиск мест") },
                    selected = false, icon = { Icon(Icons.Filled.Map, null) },
                    onClick = { scope.launch { drawerState.close() }; nav.goTab("map") }
                )
                NavigationDrawerItem(
                    label = { Text("TAJ MARKET") },
                    selected = false, icon = { Icon(Icons.Filled.ShoppingBag, null) },
                    onClick = { scope.launch { drawerState.close() }; onOpenSection("TAJ MARKET") }
                )
                NavigationDrawerItem(
                    label = { Text("Жалобы и поддержка") },
                    selected = false, icon = { Icon(Icons.Filled.Flag, null) },
                    onClick = { scope.launch { drawerState.close() }; onOpenSection("Жалобы и поддержка") }
                )
                NavigationDrawerItem(
                    label = { Text("Уведомления") },
                    selected = false, icon = { Icon(Icons.Filled.Notifications, null) },
                    onClick = { scope.launch { drawerState.close() }; onOpenSection("Уведомления") }
                )
                NavigationDrawerItem(
                    label = { Text("Настройки оформления") },
                    selected = false, icon = { Icon(Icons.Filled.Settings, null) },
                    onClick = { scope.launch { drawerState.close() }; showSettings = true }
                )
                Spacer(Modifier.height(12.dp))
                Text("СЕРВИСЫ", color = c.sub, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp))
                modules.forEach { module ->
                    val label = if (module.pre.isEmpty()) module.name else module.pre + " " + module.name
                    NavigationDrawerItem(
                        label = { Text(label) }, selected = false, icon = { Icon(module.icon, null) },
                        onClick = { scope.launch { drawerState.close() }; onOpenSection(label) }
                    )
                }
            }
        }
    ) {
    Column(Modifier.fillMaxSize().background(c.bg)) {
        LazyColumn(Modifier.weight(1f).fillMaxWidth()) {
            item {
                Row(Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 20.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconSquare(Icons.Filled.Menu, "Открыть сервисы") { scope.launch { drawerState.open() } }
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text("TAJ APP", color = c.text, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 3.sp)
                        if (vm.cityName.isNotBlank()) Text(vm.cityName, color = c.accentText, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                    IconSquare(Icons.Filled.Search, "Поиск", filled = true) { onOpenSection("Поиск") }
                    Spacer(Modifier.width(8.dp))
                    IconSquare(Icons.Filled.Notifications, "Уведомления") { onOpenSection("Уведомления") }
                    Spacer(Modifier.width(8.dp))
                    IconSquare(Icons.Filled.Tune, "Оформление") { showSettings = true }
                }
            }
            item {
                Staggered(0) {
                    Column(Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                        Text("Здравствуйте!", color = c.text, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
                        Text("Что нужно сегодня?", color = c.accentText, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
            items(modules.chunked(4).size) { row ->
                Staggered(row + 1) {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 5.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        modules.chunked(4)[row].forEach { m ->
                            ModuleTile(m, Modifier.weight(1f)) {
                                onOpenSection(if (m.pre.isEmpty()) m.name else m.pre + " " + m.name)
                            }
                        }
                    }
                }
            }
            item {
                Staggered(3) {
                    Column(Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
                        Text("Места в вашем городе", color = c.text, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                        Spacer(Modifier.height(10.dp))
                        if (vm.placesList.isEmpty()) {
                            Box(
                                Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(c.card)
                                    .border(BorderStroke(1.dp, c.border), RoundedCornerShape(20.dp)).padding(18.dp)
                            ) {
                                Text(
                                    if (vm.placesLoaded) "Пока никто не добавил места. Откройте нужный раздел и добавьте первым."
                                    else "Загружаем…",
                                    color = c.sub, fontSize = 14.sp, lineHeight = 20.sp
                                )
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                vm.placesList.forEach { p ->
                                    Column(
                                        Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(c.card)
                                            .border(BorderStroke(1.dp, c.border), RoundedCornerShape(18.dp)).padding(16.dp)
                                    ) {
                                        Text(p.title, color = c.text, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                                        if (!p.address.isNullOrBlank()) Text(p.address, color = c.sub, fontSize = 13.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        TajBottomBar("home", nav)
    }
    }

    if (showSettings) {
        ModalBottomSheet(onDismissRequest = { showSettings = false }, containerColor = c.bg) {
            val settings by vm.settings.collectAsState()
            Column(Modifier.padding(horizontal = 20.dp).navigationBarsPadding().padding(bottom = 16.dp)) {
                Text("Оформление", color = c.text, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(14.dp))
                TajPalettes.all.forEachIndexed { i, p ->
                    val selected = !settings.followSystem && settings.paletteIndex == i
                    val border by animateColorAsState(if (selected) c.accent else c.border, tween(200), label = "palBorder")
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 4.dp).clip(RoundedCornerShape(16.dp)).background(c.card)
                            .border(BorderStroke(1.dp, border), RoundedCornerShape(16.dp))
                            .clickable { vm.setFollowSystem(false); vm.setPalette(i) }.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(Modifier.size(26.dp).clip(CircleShape).background(p.bg).border(BorderStroke(1.dp, c.border), CircleShape))
                        Box(Modifier.size(26.dp).padding(start = 0.dp).clip(CircleShape).background(p.accent))
                        Spacer(Modifier.width(14.dp))
                        Text(p.name, color = c.text, fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        if (selected) Icon(Icons.Filled.Check, null, tint = c.accentText)
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("Как в системе (светлая или тёмная)", color = c.text, fontSize = 15.sp, modifier = Modifier.weight(1f))
                    Switch(
                        checked = settings.followSystem, onCheckedChange = { vm.setFollowSystem(it) },
                        colors = SwitchDefaults.colors(checkedTrackColor = c.accent, checkedThumbColor = c.onAccent)
                    )
                }
            }
        }
    }
}

@Composable
private fun IconSquare(icon: ImageVector, description: String, filled: Boolean = false, onClick: () -> Unit) {
    val c = LocalTaj.current
    IconButton(
        onClick = onClick,
        modifier = Modifier.size(44.dp).clip(RoundedCornerShape(16.dp))
            .background(if (filled) c.accent else c.card)
            .border(BorderStroke(1.dp, if (filled) c.accent else c.border), RoundedCornerShape(16.dp))
    ) { Icon(icon, description, tint = if (filled) c.onAccent else c.text) }
}

@Composable
private fun ModuleTile(m: Module, modifier: Modifier, onClick: () -> Unit) {
    val c = LocalTaj.current
    Column(
        modifier.height(104.dp).clip(RoundedCornerShape(20.dp)).background(c.card)
            .border(BorderStroke(1.dp, c.border), RoundedCornerShape(20.dp))
            .tajClickable(onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(Modifier.size(40.dp).clip(RoundedCornerShape(14.dp)).background(c.accentSoft), contentAlignment = Alignment.Center) {
            Icon(m.icon, m.name, tint = c.accentText)
        }
        Spacer(Modifier.height(7.dp))
        if (m.pre.isNotEmpty()) Text(m.pre, color = c.accentText, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.5.sp)
        Text(m.name, color = c.text, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
    }
}

/** Bottom navigation used by the main tabs. */
@Composable
fun TajBottomBar(current: String, nav: NavHostController) {
    val c = LocalTaj.current
    data class Item(val route: String, val label: String, val icon: ImageVector)
    val items = listOf(
        Item("home", "Главная", Icons.Filled.Home),
        Item("map", "Карта", Icons.Filled.Map),
        Item(soonRoute("Избранное"), "Избранное", Icons.Filled.Favorite),
        Item(soonRoute("Заказы"), "Заказы", Icons.Filled.ReceiptLong),
        Item("profile", "Профиль", Icons.Filled.Person)
    )
    Row(
        Modifier.fillMaxWidth().background(c.nav).navigationBarsPadding().padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceAround
    ) {
        items.forEach { item ->
            val selected = item.route == current
            val pill by animateColorAsState(if (selected) c.accentSoft else androidx.compose.ui.graphics.Color.Transparent, tween(250), label = "pill")
            val tint by animateColorAsState(if (selected) c.accentText else c.sub, tween(250), label = "tint")
            Column(
                Modifier.width(66.dp).clip(RoundedCornerShape(16.dp)).clickable { if (!selected) nav.goTab(item.route) }.padding(vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(Modifier.width(52.dp).height(30.dp).clip(RoundedCornerShape(15.dp)).background(pill), contentAlignment = Alignment.Center) {
                    Icon(item.icon, item.label, tint = tint)
                }
                Text(item.label, color = tint, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            }
        }
    }
}
