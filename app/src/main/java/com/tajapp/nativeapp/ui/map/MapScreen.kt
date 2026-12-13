package com.tajapp.nativeapp.ui.map

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavHostController
import com.tajapp.nativeapp.AppViewModel
import com.tajapp.nativeapp.BuildConfig
import com.tajapp.nativeapp.core.LocalTaj
import com.tajapp.nativeapp.ui.home.TajBottomBar
import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style

/** City centres (latitude, longitude). Later these belong in the database. */
private val cityCenters = mapOf(
    "Куляб" to LatLng(37.9114, 69.7840),
    "Душанбе" to LatLng(38.5598, 68.7870),
    "Худжанд" to LatLng(40.2826, 69.6222),
    "Бохтар" to LatLng(37.8364, 68.7806),
    "Хорог" to LatLng(37.4899, 71.5531),
    "Истаравшан" to LatLng(39.9139, 69.0033)
)

/**
 * OpenStreetMap raster style used when MAP_STYLE_URL is not configured.
 * The public OSM tile server is meant for light use only: for a released app, set MAP_STYLE_URL
 * to a tile provider or your own tile server.
 */
private const val FALLBACK_STYLE = """
{"version":8,"sources":{"osm":{"type":"raster","tiles":["https://tile.openstreetmap.org/{z}/{x}/{y}.png"],"tileSize":256,"maxzoom":19,"attribution":"© OpenStreetMap contributors"}},"layers":[{"id":"osm","type":"raster","source":"osm"}]}
"""

@Composable
fun MapScreen(vm: AppViewModel, nav: NavHostController) {
    val c = LocalTaj.current
    val cityName = vm.cityName
    LaunchedEffect(Unit) { vm.loadHome() }
    val center = cityCenters[cityName] ?: cityCenters.getValue("Куляб")

    Column(Modifier.fillMaxSize().background(c.bg)) {
        Box(Modifier.weight(1f).fillMaxWidth()) {
            OsmMap(center, Modifier.fillMaxSize())
            Box(
                Modifier.align(Alignment.TopStart).statusBarsPadding().padding(16.dp)
                    .clip(RoundedCornerShape(16.dp)).background(c.nav.copy(alpha = 0.92f)).padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Text("Карта" + if (cityName.isNotBlank()) " · $cityName" else "", color = c.text, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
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
private fun OsmMap(center: LatLng, modifier: Modifier) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    var map by remember { mutableStateOf<MapLibreMap?>(null) }
    val mapView = remember {
        MapLibre.getInstance(context)
        MapView(context)
    }

    DisposableEffect(lifecycle, mapView) {
        // The map screen can be opened after the Activity has already received ON_CREATE.
        // Therefore MapView.onCreate() must be called directly, not only from an observer.
        mapView.onCreate(null)

        var started = false
        var resumed = false
        var destroyed = false

        fun pauseIfNeeded() {
            if (resumed) {
                mapView.onPause()
                resumed = false
            }
        }

        fun stopIfNeeded() {
            pauseIfNeeded()
            if (started) {
                mapView.onStop()
                started = false
            }
        }

        fun destroyIfNeeded() {
            stopIfNeeded()
            if (!destroyed) {
                mapView.onDestroy()
                destroyed = true
            }
        }

        // Catch up with the Activity lifecycle when this screen is entered later.
        if (lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) {
            mapView.onStart()
            started = true
        }
        if (lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
            if (!started) {
                mapView.onStart()
                started = true
            }
            mapView.onResume()
            resumed = true
        }

        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> {
                    if (!destroyed && !started) {
                        mapView.onStart()
                        started = true
                    }
                }
                Lifecycle.Event.ON_RESUME -> {
                    if (!destroyed && !resumed) {
                        if (!started) {
                            mapView.onStart()
                            started = true
                        }
                        mapView.onResume()
                        resumed = true
                    }
                }
                Lifecycle.Event.ON_PAUSE -> pauseIfNeeded()
                Lifecycle.Event.ON_STOP -> stopIfNeeded()
                Lifecycle.Event.ON_DESTROY -> destroyIfNeeded()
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
            destroyIfNeeded()
        }
    }

    LaunchedEffect(map, center) {
        map?.animateCamera(CameraUpdateFactory.newLatLngZoom(center, 12.0), 900)
    }

    AndroidView(factory = { mapView }, modifier = modifier)
}
