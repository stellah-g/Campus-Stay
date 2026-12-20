package com.campusstay.newcampusstay.ui.nearme

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.os.Looper
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateContentSize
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.TravelExplore
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.campusstay.newcampusstay.data.Geo
import com.campusstay.newcampusstay.data.LatLng
import com.campusstay.newcampusstay.data.Room
import com.campusstay.newcampusstay.data.SampleData
import com.campusstay.newcampusstay.ui.components.PillButton
import com.campusstay.newcampusstay.ui.components.RoomPhoto
import com.campusstay.newcampusstay.ui.components.kes
import com.campusstay.newcampusstay.ui.theme.CS
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.CopyrightOverlay
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polygon
import org.osmdroid.views.overlay.Polyline
import org.osmdroid.views.overlay.TilesOverlay
import java.io.File

private data class Essential(val label: String, val icon: ImageVector, val color: Color, val metres: Double, val bearing: Double)

private val essentials = listOf(
    Essential("Supermarket", Icons.Rounded.ShoppingCart, CS.Sun, 420.0, 60.0),
    Essential("Matatu stage", Icons.Rounded.DirectionsBus, CS.Sky, 260.0, 180.0),
    Essential("M-Pesa agent", Icons.Rounded.Payments, CS.Mint, 180.0, 100.0),
    Essential("Food kiosk", Icons.Rounded.Restaurant, CS.CoralSoft, 300.0, 280.0),
    Essential("Clinic", Icons.Rounded.LocalHospital, Color(0xFFFF5C7A), 520.0, 20.0),
    Essential("Cyber & print", Icons.Rounded.Print, CS.VioletSoft, 350.0, 230.0),
)

private enum class Mode { Intro, Gps, Campus }

@Composable
fun NearMeScreen(onOpenRoom: (Int) -> Unit, toast: (String) -> Unit) {
    val ctx = LocalContext.current
    var mode by rememberSaveable { mutableStateOf(Mode.Intro) }
    fun granted() = listOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
        .any { ContextCompat.checkSelfPermission(ctx, it) == PackageManager.PERMISSION_GRANTED }
    val askPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        if (result.values.any { it }) { mode = Mode.Gps; toast("Finding you…") }
        else { mode = Mode.Campus; toast("Location is off, so we're showing Moi University") }
    }
    fun useGps() {
        if (granted()) mode = Mode.Gps
        else askPermission.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
    }
    when (mode) {
        Mode.Intro -> Intro(onGps = ::useGps, onCampus = { mode = Mode.Campus })
        else -> NearMap(
            useGps = mode == Mode.Gps,
            onSwitch = { if (mode == Mode.Gps) mode = Mode.Campus else useGps() },
            onOpenRoom = onOpenRoom, toast = toast,
        )
    }
}

@Composable
private fun Intro(onGps: () -> Unit, onCampus: () -> Unit) {
    Column(Modifier.fillMaxSize().background(CS.Night).statusBarsPadding().padding(20.dp)) {
        Box(Modifier.fillMaxWidth().height(250.dp).clip(RoundedCornerShape(28.dp)).border(1.dp, CS.Line, RoundedCornerShape(28.dp))) {
            OsmMap(Modifier.fillMaxSize(), center = Geo.campus, zoom = 15.5, ringMetres = Geo.metresFor(10), interactive = false)
        }
        Spacer(Modifier.height(22.dp))
        Text("See rooms within walking distance", color = CS.Cream, fontSize = 24.sp, fontWeight = FontWeight.SemiBold, lineHeight = 28.sp)
        Spacer(Modifier.height(8.dp))
        Text("Campus Stay uses your location only while this page is open, to show rooms and essentials around you. It's never shared with landlords.", color = CS.Soft, fontSize = 13.sp, lineHeight = 20.sp)
        Spacer(Modifier.weight(1f))
        PillButton("Use my location", icon = Icons.Rounded.MyLocation, onClick = onGps)
        Spacer(Modifier.height(10.dp))
        PillButton("Use Moi University instead", icon = Icons.Rounded.School, bg = CS.Card, fg = CS.Cream, onClick = onCampus)
    }
}

/** Inverts brightness, then turns hues back round 180°, so the map is dark but parks stay green and water stays blue. */
private fun darkMapFilter(): android.graphics.ColorMatrixColorFilter {
    val invert = android.graphics.ColorMatrix(floatArrayOf(
        -1f, 0f, 0f, 0f, 255f,
        0f, -1f, 0f, 0f, 255f,
        0f, 0f, -1f, 0f, 255f,
        0f, 0f, 0f, 1f, 0f,
    ))
    val hue180 = android.graphics.ColorMatrix(floatArrayOf(
        -0.574f, 1.430f, 0.144f, 0f, 0f,
        0.426f, 0.430f, 0.144f, 0f, 0f,
        0.426f, 1.430f, -0.856f, 0f, 0f,
        0f, 0f, 0f, 1f, 0f,
    ))
    val dim = android.graphics.ColorMatrix().apply { setScale(0.82f, 0.85f, 0.9f, 1f) }
    invert.postConcat(hue180); invert.postConcat(dim)
    return android.graphics.ColorMatrixColorFilter(invert)
}

/** Remembers what the camera last moved to, so GPS updates don't keep yanking the map. */
private class CameraMemo { var key: String = "" }

/** Dark OpenStreetMap (free, no API key). Tiles are cached on the phone. */
@Composable
private fun OsmMap(
    modifier: Modifier,
    center: LatLng,
    zoom: Double,
    ringMetres: Double,
    interactive: Boolean = true,
    cameraKey: String = "",
    me: LatLng? = null,
    pins: List<Pair<Room, Boolean>> = emptyList(),
    route: Pair<LatLng, LatLng>? = null,
    showEssentials: Boolean = false,
    onPin: (Int) -> Unit = {},
) {
    val ctx = LocalContext.current
    val memo = remember { CameraMemo() }
    AndroidView(
        modifier = modifier,
        factory = { c ->
            Configuration.getInstance().apply {
                userAgentValue = c.packageName
                osmdroidBasePath = File(c.cacheDir, "osmdroid")
                osmdroidTileCache = File(osmdroidBasePath, "tiles")
            }
            MapView(c).apply {
                setTileSource(TileSourceFactory.MAPNIK)
                setMultiTouchControls(interactive)
                isClickable = interactive
                if (!interactive) setOnTouchListener { _, _ -> true }
                zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
                overlayManager.tilesOverlay.setColorFilter(darkMapFilter())
                minZoomLevel = 4.0; maxZoomLevel = 19.0
                controller.setZoom(zoom)
                controller.setCenter(center.geo())
                onResume()
            }
        },
        onRelease = { it.onDetach() },
        update = { map ->
            map.overlays.clear()
            val lime = CS.Lime.toArgb()
            map.overlays.add(Polygon(map).apply {
                points = Polygon.pointsAsCircle(center.geo(), ringMetres)
                fillPaint.color = CS.Lime.copy(alpha = 0.08f).toArgb()
                outlinePaint.color = lime
                outlinePaint.strokeWidth = 4f
                outlinePaint.pathEffect = DashPathEffect(floatArrayOf(18f, 14f), 0f)
                infoWindow = null
                setOnClickListener { _, _, _ -> false }
            })
            if (route != null) map.overlays.add(Polyline(map).apply {
                setPoints(listOf(route.first.geo(), route.second.geo()))
                outlinePaint.color = lime
                outlinePaint.strokeWidth = 10f
                outlinePaint.strokeCap = Paint.Cap.ROUND
                outlinePaint.pathEffect = DashPathEffect(floatArrayOf(24f, 20f), 0f)
                infoWindow = null
                setOnClickListener { _, _, _ -> false }
            })
            map.overlays.add(Marker(map).apply {
                position = Geo.campus.geo(); icon = dot(ctx, CS.Lime, 16f, 4f); setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                infoWindow = null; setOnMarkerClickListener { _, _ -> true }
            })
            if (showEssentials) essentials.forEach { e ->
                map.overlays.add(Marker(map).apply {
                    position = Geo.offset(Geo.campus, e.metres, e.bearing).geo(); icon = dot(ctx, e.color, 18f, 3f)
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER); infoWindow = null
                    setOnMarkerClickListener { _, _ -> true }
                })
            }
            pins.forEach { (r, sel) ->
                map.overlays.add(Marker(map).apply {
                    position = Geo.roomLocation(r).geo()
                    icon = pricePin(ctx, "${"%.1f".format(r.rent / 1000f).removeSuffix(".0")}k", if (sel) CS.Lime else CS.Cream, CS.Ink)
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER); infoWindow = null
                    setOnMarkerClickListener { _, _ -> onPin(r.id); true }
                })
            }
            if (me != null) map.overlays.add(Marker(map).apply {
                position = me.geo(); icon = dot(ctx, CS.Sky, 18f, 3.5f, halo = true); setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                infoWindow = null; setOnMarkerClickListener { _, _ -> true }
            })
            map.overlays.add(CopyrightOverlay(ctx))
            if (cameraKey.isNotEmpty() && memo.key != cameraKey) {
                memo.key = cameraKey
                map.controller.animateTo(center.geo(), zoom, 700L)
            }
            map.invalidate()
        },
    )
}

@SuppressLint("MissingPermission")
@Composable
private fun NearMap(useGps: Boolean, onSwitch: () -> Unit, onOpenRoom: (Int) -> Unit, toast: (String) -> Unit) {
    val ctx = LocalContext.current
    var radius by rememberSaveable { mutableIntStateOf(10) }
    var essentialsOn by rememberSaveable { mutableStateOf(false) }
    var selected by rememberSaveable { mutableIntStateOf(-1) }
    var expanded by remember { mutableStateOf(false) }
    var recentre by remember { mutableIntStateOf(0) }
    var me by remember { mutableStateOf<LatLng?>(null) }

    // Live location: updates every few seconds while this page is open, stops when you leave.
    if (useGps) DisposableEffect(Unit) {
        val client = LocationServices.getFusedLocationProviderClient(ctx)
        val callback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) { result.lastLocation?.let { me = LatLng(it.latitude, it.longitude) } }
        }
        try {
            client.lastLocation.addOnSuccessListener { l -> if (l != null && me == null) me = LatLng(l.latitude, l.longitude) }
            client.requestLocationUpdates(
                LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 4_000L).setMinUpdateDistanceMeters(5f).build(),
                callback, Looper.getMainLooper(),
            )
        } catch (_: SecurityException) { toast("Location permission is off") }
        onDispose { client.removeLocationUpdates(callback) }
    }

    val myPos = me
    val distToCampus = myPos?.let { Geo.distance(it, Geo.campus) }
    val far = useGps && distToCampus != null && distToCampus > Geo.FAR_METRES
    val center = if (useGps && myPos != null && !far) myPos else Geo.campus
    val inRange = SampleData.rooms.map { it to Geo.walkMinutes(center, Geo.roomLocation(it)) }
        .filter { it.second <= radius }.sortedBy { it.second }
    val sel = inRange.firstOrNull { it.first.id == selected }
    val zoom = when (radius) { 5 -> 16.6; 10 -> 15.9; else -> 15.3 }

    Box(Modifier.fillMaxSize().background(Color(0xFF14161C))) {
        OsmMap(
            Modifier.fillMaxSize(), center = center, zoom = zoom, ringMetres = Geo.metresFor(radius),
            cameraKey = "$useGps|$far|${myPos != null}|$radius|$recentre",
            me = if (useGps) myPos else null,
            pins = inRange.map { it.first to (it.first.id == selected) },
            route = sel?.let { center to Geo.roomLocation(it.first) },
            showEssentials = essentialsOn,
            onPin = { selected = it; expanded = false },
        )

        Column(Modifier.statusBarsPadding().padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(
                    Modifier.weight(1f).background(Color(0xEB15171D), RoundedCornerShape(16.dp)).border(1.dp, CS.GlassEdge, RoundedCornerShape(16.dp))
                        .clickable(onClick = onSwitch).padding(horizontal = 12.dp, vertical = 8.dp),
                ) {
                    Text(
                        when { !useGps -> "Centred on campus · tap for GPS"; myPos == null -> "Live location"; far -> "You're far from campus"; else -> "Live location · tap for campus" },
                        color = CS.Soft, fontSize = 11.sp,
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(if (!useGps || far) Icons.Rounded.School else Icons.Rounded.MyLocation, null, tint = CS.Sky, modifier = Modifier.size(14.dp))
                        Text(
                            when {
                                !useGps -> " Moi University · Main"
                                myPos == null -> " Finding you…"
                                far -> " ${Geo.distanceLabel(distToCampus!!)} from Moi University"
                                else -> " ${Geo.distanceLabel(distToCampus!!)} from campus"
                            },
                            color = CS.Cream, fontSize = 13.sp, fontWeight = FontWeight.Medium, maxLines = 1,
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                Row(
                    Modifier.height(40.dp).clip(CircleShape).background(if (essentialsOn) CS.Lime else Color(0xEB15171D)).border(1.dp, if (essentialsOn) CS.Lime else CS.GlassEdge, CircleShape)
                        .clickable { essentialsOn = !essentialsOn }.padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.Storefront, null, tint = if (essentialsOn) CS.Ink else CS.Cream, modifier = Modifier.size(16.dp))
                    Text(" Essentials", color = if (essentialsOn) CS.Ink else CS.Cream, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }
                Spacer(Modifier.width(7.dp))
                Box(
                    Modifier.size(40.dp).clip(CircleShape).background(Color(0xEB15171D)).border(1.dp, CS.GlassEdge, CircleShape)
                        .clickable { selected = -1; expanded = false; recentre++ }.semantics { contentDescription = "Recentre map" },
                    contentAlignment = Alignment.Center,
                ) { Icon(Icons.Rounded.CenterFocusStrong, null, tint = CS.Sky, modifier = Modifier.size(18.dp)) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Row(Modifier.background(Color(0xEB15171D), CircleShape).padding(horizontal = 9.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.AutoMirrored.Rounded.DirectionsWalk, null, tint = CS.Soft, modifier = Modifier.size(12.dp)); Text(" Walk", color = CS.Soft, fontSize = 11.sp)
                }
                listOf(5, 10, 15).forEach { m ->
                    Text(
                        "$m min", color = if (radius == m) CS.Ink else CS.Cream, fontSize = 12.sp, fontWeight = FontWeight.Medium,
                        modifier = Modifier.clip(CircleShape).background(if (radius == m) CS.Lime else Color(0xEB15171D)).border(1.dp, if (radius == m) CS.Lime else CS.GlassEdge, CircleShape)
                            .clickable { radius = m; if (sel != null && sel.second > m) selected = -1 }.padding(horizontal = 11.dp, vertical = 6.dp),
                    )
                }
            }
            if (far) Row(
                Modifier.background(CS.LimeDeep, RoundedCornerShape(14.dp)).border(1.dp, CS.Lime.copy(alpha = 0.4f), RoundedCornerShape(14.dp)).padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Rounded.TravelExplore, null, tint = CS.Lime, modifier = Modifier.size(18.dp))
                Text("  You're far from campus, so we're showing rooms around Moi University.", color = CS.Cream, fontSize = 12.sp, lineHeight = 16.sp)
            }
            if (essentialsOn) Column(
                Modifier.background(Color(0xEB15171D), RoundedCornerShape(14.dp)).border(1.dp, CS.GlassEdge, RoundedCornerShape(14.dp)).padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                essentials.forEach { e ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(16.dp).background(e.color, CircleShape), contentAlignment = Alignment.Center) { Icon(e.icon, null, tint = CS.Ink, modifier = Modifier.size(10.dp)) }
                        Text("  ${e.label}", color = CS.Cream, fontSize = 11.sp)
                    }
                }
            }
        }

        // Pull-up sheet
        Column(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().background(CS.Card, RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp))
                .border(1.dp, CS.Line, RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)).animateContentSize(),
        ) {
            Column(Modifier.fillMaxWidth().clickable { expanded = !expanded }.padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(width = 38.dp, height = 5.dp).background(Color(0xFF3A3D46), CircleShape))
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("${inRange.size} rooms within $radius min", color = CS.Cream, fontSize = 15.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                    Text(if (expanded) "Show map" else "See list", color = CS.Lime, fontSize = 12.sp)
                    Icon(if (expanded) Icons.Rounded.ExpandMore else Icons.Rounded.ExpandLess, null, tint = CS.Lime, modifier = Modifier.size(16.dp))
                }
            }
            if (expanded) {
                LazyColumn(Modifier.fillMaxWidth().height(330.dp).padding(horizontal = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(inRange, key = { it.first.id }) { (r, mins) -> NearRow(r, mins, r.id == selected) { selected = r.id; expanded = false } }
                }
                Spacer(Modifier.height(12.dp))
            } else if (sel != null) {
                val (r, mins) = sel
                Row(
                    Modifier.padding(start = 12.dp, end = 12.dp, bottom = 12.dp).fillMaxWidth().background(CS.Night, RoundedCornerShape(18.dp)).border(1.dp, CS.Line, RoundedCornerShape(18.dp)).padding(7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RoomPhoto(r.photos.first(), null, Modifier.size(58.dp).clip(RoundedCornerShape(12.dp)))
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(r.name, color = CS.Cream, fontSize = 14.sp, fontWeight = FontWeight.Medium, maxLines = 1)
                        Text("${r.type.label} · $mins min walk", color = CS.Soft, fontSize = 11.sp)
                        Text("KES ${kes(r.rent)}/mo", color = CS.Cream, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Go", color = CS.Ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.clip(CircleShape).background(CS.Lime).clickable { toast("Turn-by-turn walking directions come in a later update") }.padding(horizontal = 16.dp, vertical = 6.dp))
                        Text("View", color = CS.Cream, fontSize = 12.sp, modifier = Modifier.clip(CircleShape).border(1.dp, CS.Line, CircleShape).clickable { onOpenRoom(r.id) }.padding(horizontal = 12.dp, vertical = 6.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun NearRow(r: Room, minutes: Int, on: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(CS.Night).border(1.dp, if (on) CS.Lime else CS.Line, RoundedCornerShape(16.dp)).clickable(onClick = onClick).padding(7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RoomPhoto(r.photos.first(), null, Modifier.size(52.dp).clip(RoundedCornerShape(10.dp)))
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(r.name, color = CS.Cream, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            Text("${r.type.label} · $minutes min walk", color = CS.Soft, fontSize = 11.sp)
        }
        Text(kes(r.rent), color = CS.Cream, fontSize = 13.sp, fontWeight = FontWeight.Medium)
    }
}
