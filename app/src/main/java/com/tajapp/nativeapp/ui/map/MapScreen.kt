package com.tajapp.nativeapp.ui.map

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavHostController
import com.tajapp.nativeapp.AppViewModel
import com.tajapp.nativeapp.BuildConfig
import com.tajapp.nativeapp.core.LocalTaj
import com.tajapp.nativeapp.data.Place
import com.tajapp.nativeapp.ui.home.TajBottomBar
import org.maplibre.android.MapLibre
import org.maplibre.android.annotations.MarkerOptions
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style

private val cityCenters = mapOf(
    "Куляб" to LatLng(37.9114, 69.7840),
    "Душанбе" to LatLng(38.5598, 68.7870),
    "Худжанд" to LatLng(40.2826, 69.6222),
    "Бохтар" to LatLng(37.8364, 68.7806),
    "Хорог" to LatLng(37.4899, 71.5531),
    "Истаравшан" to LatLng(39.9139, 69.0033)
)

private const val FALLBACK_STYLE = """
{"version":8,"sources":{"osm":{"type":"raster","tiles":["https://tile.openstreetmap.org/{z}/{x}/{y}.png"],"tileSize":256,"maxzoom":19,"attribution":"© OpenStreetMap contributors"}},"layers":[{"id":"osm","type":"raster","source":"osm"}]}
"""

@Composable
fun MapScreen(vm: AppViewModel, nav: NavHostController) {
    val c = LocalTaj.current
    val cityName = vm.cityName
    LaunchedEffect(Unit) { vm.loadHome() }
    val defaultCenter = cityCenters[cityName] ?: cityCenters.getValue("Куляб")
    var query by remember { mutableStateOf("") }
    var selectedPlace by remember { mutableStateOf<Place?>(null) }
    val results = remember(query, vm.placesList) {
        if (query.isBlank()) emptyList()
        else vm.placesList.filter {
            it.title.contains(query, true) || it.address.orEmpty().contains(query, true) ||
                it.module.contains(query, true) || it.description.orEmpty().contains(query, true)
        }.take(6)
    }
    val center = selectedPlace?.let { p ->
        if (p.latitude != null && p.longitude != null) LatLng(p.latitude, p.longitude) else defaultCenter
    } ?: defaultCenter

    Column(Modifier.fillMaxSize().background(c.bg)) {
        Box(Modifier.weight(1f).fillMaxWidth()) {
            OsmMap(center, vm.placesList, Modifier.fillMaxSize())
            Column(
                Modifier.align(Alignment.TopCenter).statusBarsPadding().padding(12.dp)
                    .fillMaxWidth().clip(RoundedCornerShape(18.dp))
                    .background(c.nav.copy(alpha = 0.96f)).padding(12.dp)
            ) {
                Text("Карта · ${cityName.ifBlank { "Таджикистан" }}", color = c.text, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                OutlinedTextField(
                    value = query, onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                    label = { Text("Поиск мест и услуг") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )
                if (query.isNotBlank()) {
                    if (results.isEmpty()) Text("Ничего не найдено среди добавленных мест.", color = c.sub, fontSize = 12.sp, modifier = Modifier.padding(8.dp))
                    results.forEach { place ->
                        Column(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                                .clickable { selectedPlace = place; query = place.title }
                                .padding(horizontal = 8.dp, vertical = 7.dp)
                        ) {
                            Text(place.title, color = c.text, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(place.address ?: place.module, color = c.sub, fontSize = 11.sp)
                        }
                    }
                } else {
                    Text(
                        if (vm.placesList.isEmpty()) "Места появятся здесь после добавления в каталог."
                        else "На карте отмечено мест: ${vm.placesList.count { it.latitude != null && it.longitude != null }}",
                        color = c.sub, fontSize = 11.sp, modifier = Modifier.padding(top = 5.dp)
                    )
                }
            }
            Text(
                "© OpenStreetMap contributors",
                color = Color(0xFF333333), fontSize = 10.sp,
                modifier = Modifier.align(Alignment.BottomStart).padding(8.dp).clip(RoundedCornerShape(6.dp))
                    .background(Color(0xCCFFFFFF)).padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }
        TajBottomBar("map", nav)
    }
}

@Composable
private fun OsmMap(center: LatLng, places: List<Place>, modifier: Modifier) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    var map by remember { mutableStateOf<MapLibreMap?>(null) }
    val mapView = remember {
        MapLibre.getInstance(context)
        MapView(context)
    }

    DisposableEffect(lifecycle, mapView) {
        mapView.onCreate(null)
        var destroyed = false
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> if (!destroyed) mapView.onStart()
                Lifecycle.Event.ON_RESUME -> if (!destroyed) mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> if (!destroyed) mapView.onPause()
                Lifecycle.Event.ON_STOP -> if (!destroyed) mapView.onStop()
                else -> Unit
            }
        }
        lifecycle.addObserver(observer)
        mapView.getMapAsync { m ->
            val builder = Style.Builder().let {
                if (BuildConfig.MAP_STYLE_URL.isNotBlank()) it.fromUri(BuildConfig.MAP_STYLE_URL) else it.fromJson(FALLBACK_STYLE)
            }
            m.setStyle(builder)
            m.cameraPosition = CameraPosition.Builder().target(center).zoom(12.0).build()
            map = m
        }
        onDispose {
            lifecycle.removeObserver(observer)
            if (!destroyed) {
                destroyed = true
                mapView.onDestroy()
            }
        }
    }

    LaunchedEffect(map, center) {
        map?.animateCamera(CameraUpdateFactory.newLatLngZoom(center, if (center == LatLng(37.9114, 69.7840)) 12.0 else 15.0), 900)
    }
    LaunchedEffect(map, places) {
        val activeMap = map ?: return@LaunchedEffect
        activeMap.clear()
        places.forEach { place ->
            val lat = place.latitude
            val lon = place.longitude
            if (lat != null && lon != null) {
                activeMap.addMarker(
                    MarkerOptions().position(LatLng(lat, lon)).title(place.title)
                        .snippet(place.address ?: place.module)
                )
            }
        }
    }
    AndroidView(factory = { mapView }, modifier = modifier)
}
