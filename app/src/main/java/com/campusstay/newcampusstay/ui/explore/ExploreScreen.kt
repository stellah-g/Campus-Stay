package com.campusstay.newcampusstay.ui.explore

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SentimentDissatisfied
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.campusstay.newcampusstay.data.Amenity
import com.campusstay.newcampusstay.data.AppState
import com.campusstay.newcampusstay.data.Room
import com.campusstay.newcampusstay.data.RoomType
import com.campusstay.newcampusstay.data.SampleData
import com.campusstay.newcampusstay.ui.components.RoomCard
import com.campusstay.newcampusstay.ui.components.RoomPhoto
import com.campusstay.newcampusstay.ui.components.SkeletonCard
import com.campusstay.newcampusstay.ui.components.glass
import com.campusstay.newcampusstay.ui.components.kes
import com.campusstay.newcampusstay.ui.theme.CS
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private enum class Sort(val label: String) { Closest("Closest first"), Cheapest("Cheapest first"), Top("Top rated") }

/** Where each sample room sits on the drawn map (fractions of width/height). */
private val pinSpots = mapOf(0 to (0.66f to 0.22f), 1 to (0.14f to 0.14f), 2 to (0.60f to 0.52f), 3 to (0.22f to 0.60f), 4 to (0.06f to 0.42f), 5 to (0.78f to 0.34f))

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExploreScreen(state: AppState, onOpenRoom: (Int) -> Unit, toast: (String) -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    var near by rememberSaveable { mutableStateOf(false) }
    var wifi by rememberSaveable { mutableStateOf(false) }
    var cheap by rememberSaveable { mutableStateOf(false) }
    var newOnly by rememberSaveable { mutableStateOf(false) }
    var maxRent by rememberSaveable { mutableStateOf(10000f) }
    var sort by rememberSaveable { mutableStateOf(Sort.Closest) }
    var mapView by rememberSaveable { mutableStateOf(false) }
    var loadedOnce by rememberSaveable { mutableStateOf(false) }
    var loading by remember { mutableStateOf(!loadedOnce || state.pendingFilter != null) }
    var refreshing by remember { mutableStateOf(false) }
    var showSheet by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    // A Home card hands over a filter: apply it once, then show the shimmer.
    LaunchedEffect(state.pendingFilter) {
        val f = state.pendingFilter
        if (f != null) {
            state.exploreTypes = f.types; near = f.under5Min; newOnly = f.newOnly; wifi = false; cheap = false; query = ""; maxRent = 10000f
            mapView = false
            state.pendingFilter = null
            loading = true
        }
        if (loading) { delay(1000); loading = false; loadedOnce = true }
    }

    val rooms = SampleData.rooms.filter { r ->
        (query.isBlank() || "${r.name} ${r.area} ${r.type.label}".contains(query.trim(), ignoreCase = true)) &&
            (!near || r.walkMinutes <= 5) && (!wifi || Amenity.WiFi in r.amenities) && (!cheap || r.rent < 6000) &&
            (!newOnly || r.isNew) && (state.exploreTypes.isEmpty() || r.type in state.exploreTypes) && r.rent <= maxRent
    }.let { l ->
        when (sort) { Sort.Closest -> l.sortedBy { it.walkMinutes }; Sort.Cheapest -> l.sortedBy { it.rent }; Sort.Top -> l.sortedByDescending { it.rating } }
    }
    val activeCount = listOf(near, wifi, cheap, newOnly, state.exploreTypes.isNotEmpty(), maxRent < 10000f).count { it }
    fun reset() { near = false; wifi = false; cheap = false; newOnly = false; state.exploreTypes = emptySet(); maxRent = 10000f; query = "" }

    Column(Modifier.fillMaxSize().background(CS.Night).statusBarsPadding()) {
        Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Explore", color = CS.Cream, fontSize = 22.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                Row(Modifier.width(150.dp).clip(RoundedCornerShape(14.dp)).glass(RoundedCornerShape(14.dp)).padding(3.dp)) {
                    Segment("List", Icons.AutoMirrored.Rounded.ViewList, !mapView, Modifier.weight(1f)) { mapView = false }
                    Segment("Map", Icons.Rounded.Map, mapView, Modifier.weight(1f)) { mapView = true }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Row(Modifier.weight(1f).height(46.dp).clip(CircleShape).background(CS.Cream).padding(start = 16.dp, end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Search, null, tint = CS.Ink, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(9.dp))
                    BasicTextField(
                        value = query, onValueChange = { query = it }, singleLine = true,
                        textStyle = TextStyle(color = CS.Ink, fontSize = 13.sp),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        modifier = Modifier.weight(1f).semantics { contentDescription = "Search rooms" },
                        decorationBox = { inner -> Box { if (query.isEmpty()) Text("Search area, hostel name…", color = CS.InkSoft, fontSize = 13.sp); inner() } },
                    )
                    if (query.isNotEmpty()) {
                        Box(Modifier.size(30.dp).clip(CircleShape).background(Color(0xFFEDEDED)).clickable { query = "" }.semantics { contentDescription = "Clear search" }, contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Close, null, tint = CS.Ink, modifier = Modifier.size(15.dp))
                        }
                    }
                }
                Spacer(Modifier.width(8.dp))
                Box {
                    Box(Modifier.size(46.dp).clip(CircleShape).background(CS.Lime).clickable { showSheet = true }.semantics { contentDescription = "Open filters" }, contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Tune, null, tint = CS.Ink, modifier = Modifier.size(20.dp))
                    }
                    if (activeCount > 0) Text(activeCount.toString(), color = CS.Ink, fontSize = 11.sp, fontWeight = FontWeight.Medium,
                        modifier = Modifier.align(Alignment.TopEnd).offset(4.dp, (-4).dp).size(18.dp).background(CS.Coral, CircleShape).padding(top = 1.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                QuickChip("Under 5 min", Icons.AutoMirrored.Rounded.DirectionsWalk, near, Modifier.weight(1f)) { near = !near }
                QuickChip("Wi-Fi", Icons.Rounded.Wifi, wifi, Modifier.weight(1f)) { wifi = !wifi }
                QuickChip("Under 6k", Icons.Rounded.Payments, cheap, Modifier.weight(1f)) { cheap = !cheap }
            }
            val tags = state.exploreTypes.map { it.label to { state.exploreTypes = state.exploreTypes - it } } + (if (newOnly) listOf("New this week" to { newOnly = false }) else emptyList())
            if (tags.isNotEmpty()) Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) { tags.forEach { (t, remove) -> RemovableTag(t, remove) } }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(if (loading) "Loading rooms…" else "${rooms.size} rooms near Moi University", color = CS.Soft, fontSize = 12.sp, modifier = Modifier.weight(1f))
                Row(Modifier.clip(RoundedCornerShape(8.dp)).clickable { sort = Sort.entries[(sort.ordinal + 1) % Sort.entries.size] }.padding(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.SwapVert, null, tint = CS.Lime, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(sort.label, color = CS.Cream, fontSize = 12.sp)
                }
            }
        }
        Spacer(Modifier.height(8.dp))

        if (mapView) {
            MapView(rooms, loading, onOpenRoom, toast, Modifier.weight(1f).padding(horizontal = 16.dp))
        } else {
            PullToRefreshBox(
                isRefreshing = refreshing,
                onRefresh = { scope.launch { refreshing = true; delay(1200); refreshing = false; toast("Rooms updated") } },
                modifier = Modifier.weight(1f),
            ) {
                LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (loading) {
                        items(3) { SkeletonCard() }
                    } else if (rooms.isEmpty()) {
                        item { EmptyState { reset() } }
                    } else {
                        item { Text("Pull down to refresh", color = CS.Muted, fontSize = 11.sp, modifier = Modifier.fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.Center) }
                        items(rooms, key = { it.id }) { r ->
                            RoomCard(r, state.isSaved(r.id), onToggleSave = { toast(if (state.toggleSaved(r.id)) "Saved to your list" else "Removed from saved") }, onOpen = { onOpenRoom(r.id) })
                        }
                    }
                }
            }
        }
    }

    if (showSheet) {
        val sheet = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(onDismissRequest = { showSheet = false }, sheetState = sheet, containerColor = CS.Card) {
            Column(Modifier.padding(horizontal = 18.dp).navigationBarsPadding().padding(bottom = 18.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Filters", color = CS.Cream, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    Text("Reset", color = CS.Lime, fontSize = 13.sp, modifier = Modifier.clickable { reset() })
                }
                Text("Room type", color = CS.Soft, fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    RoomType.entries.forEach { t -> PillToggle(t.label, t in state.exploreTypes) { state.exploreTypes = if (t in state.exploreTypes) state.exploreTypes - t else state.exploreTypes + t } }
                }
                Column {
                    Row { Text("Max monthly rent", color = CS.Soft, fontSize = 12.sp, modifier = Modifier.weight(1f)); Text("KES ${kes(maxRent.roundToInt())}", color = CS.Cream, fontSize = 12.sp, fontWeight = FontWeight.Medium) }
                    Slider(value = maxRent, onValueChange = { maxRent = (it / 500f).roundToInt() * 500f }, valueRange = 3000f..10000f,
                        colors = SliderDefaults.colors(thumbColor = CS.Lime, activeTrackColor = CS.Lime, inactiveTrackColor = CS.Line))
                }
                ToggleRow("Under 5 min walk", Icons.AutoMirrored.Rounded.DirectionsWalk, near) { near = it }
                ToggleRow("Has Wi-Fi", Icons.Rounded.Wifi, wifi) { wifi = it }
                Box(Modifier.fillMaxWidth().height(50.dp).clip(CircleShape).background(CS.Lime).clickable { showSheet = false }, contentAlignment = Alignment.Center) {
                    Text("Show ${rooms.size} rooms", color = CS.Ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun Segment(label: String, icon: ImageVector, on: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Row(
        modifier.height(32.dp).clip(RoundedCornerShape(11.dp)).background(if (on) CS.Cream else Color.Transparent).clickable(onClick = onClick),
        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = if (on) CS.Ink else CS.Cream, modifier = Modifier.size(15.dp))
        Spacer(Modifier.width(5.dp))
        Text(label, color = if (on) CS.Ink else CS.Cream, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun QuickChip(label: String, icon: ImageVector, on: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val shape = CircleShape
    Row(
        modifier.height(34.dp).clip(shape).then(if (on) Modifier.background(CS.Lime) else Modifier.glass(shape)).clickable(onClick = onClick).padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = if (on) CS.Ink else CS.Cream, modifier = Modifier.size(13.dp))
        Spacer(Modifier.width(4.dp))
        Text(label, color = if (on) CS.Ink else CS.Cream, fontSize = 12.sp, fontWeight = FontWeight.Medium, maxLines = 1)
    }
}

@Composable
private fun RemovableTag(text: String, onRemove: () -> Unit) {
    Row(
        Modifier.height(28.dp).clip(CircleShape).background(CS.LimeDeep).border(1.dp, CS.Lime, CircleShape).clickable(onClick = onRemove)
            .padding(start = 11.dp, end = 5.dp).semantics { contentDescription = "Remove $text filter" },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text, color = CS.Lime, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.width(5.dp))
        Box(Modifier.size(18.dp).background(CS.Lime, CircleShape), contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Close, null, tint = CS.Ink, modifier = Modifier.size(12.dp)) }
    }
}

@Composable
private fun PillToggle(label: String, on: Boolean, onClick: () -> Unit) {
    Text(
        label, color = if (on) CS.Ink else CS.Cream, fontSize = 12.sp, fontWeight = FontWeight.Medium,
        modifier = Modifier.clip(CircleShape).background(if (on) CS.Lime else CS.Night).border(1.dp, if (on) CS.Lime else CS.Line, CircleShape)
            .clickable(onClick = onClick).padding(horizontal = 13.dp, vertical = 9.dp),
    )
}

@Composable
private fun ToggleRow(label: String, icon: ImageVector, on: Boolean, onChange: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = CS.Lime, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(10.dp))
        Text(label, color = CS.Cream, fontSize = 13.sp, modifier = Modifier.weight(1f))
        Switch(checked = on, onCheckedChange = onChange, colors = SwitchDefaults.colors(checkedTrackColor = CS.Lime, checkedThumbColor = CS.Ink, uncheckedTrackColor = CS.Line, uncheckedThumbColor = CS.Cream, uncheckedBorderColor = CS.Line))
    }
}

@Composable
private fun EmptyState(onReset: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(vertical = 40.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(Icons.Rounded.SentimentDissatisfied, null, tint = CS.Soft, modifier = Modifier.size(34.dp))
        Spacer(Modifier.height(8.dp))
        Text("No rooms match. Try fewer filters.", color = CS.Soft, fontSize = 13.sp)
        Spacer(Modifier.height(14.dp))
        Box(Modifier.clip(CircleShape).background(CS.Lime).clickable(onClick = onReset).padding(horizontal = 22.dp, vertical = 11.dp)) {
            Text("Clear filters", color = CS.Ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun MapView(rooms: List<Room>, loading: Boolean, onOpenRoom: (Int) -> Unit, toast: (String) -> Unit, modifier: Modifier) {
    var pan by remember { mutableStateOf(Offset.Zero) }
    var moved by remember { mutableStateOf(false) }
    var searching by remember { mutableStateOf(false) }
    var selected by remember { mutableIntStateOf(rooms.firstOrNull()?.id ?: 0) }
    var shuffle by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()
    val sel = rooms.firstOrNull { it.id == selected } ?: rooms.firstOrNull()

    BoxWithConstraints(
        modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Color(0xFF14161C)).border(1.dp, CS.Line, RoundedCornerShape(24.dp))
            .pointerInput(Unit) {
                detectDragGestures(onDragEnd = { moved = true }) { change, drag ->
                    change.consume()
                    pan = Offset((pan.x + drag.x).coerceIn(-300f, 300f), (pan.y + drag.y).coerceIn(-300f, 300f))
                }
            },
    ) {
        val w = constraints.maxWidth.toFloat(); val h = constraints.maxHeight.toFloat()
        Box(Modifier.fillMaxSize().graphicsLayer { translationX = pan.x; translationY = pan.y }) {
            Canvas(Modifier.fillMaxSize()) {
                val road = Color(0xFF1F222A)
                drawRect(road, Offset(size.width * 0.42f, -400f), Size(32f, size.height + 800f))
                drawRect(road, Offset(-400f, size.height * 0.36f), Size(size.width + 800f, 32f))
                drawRect(road, Offset(size.width * 0.80f, -400f), Size(22f, size.height + 800f))
                drawRect(road, Offset(size.width * 0.16f, -400f), Size(22f, size.height + 800f))
                drawRect(road, Offset(-400f, size.height * 0.72f), Size(size.width + 800f, 22f))
                val c = Offset(size.width * 0.46f, size.height * 0.36f)
                drawCircle(CS.Lime.copy(alpha = 0.07f), radius = 250f, center = c)
                drawCircle(CS.Lime, radius = 250f, center = c, style = Stroke(width = 4f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 14f))))
            }
            Row(
                Modifier.offset { IntOffset((w * 0.46f).roundToInt() - 120, (h * 0.36f).roundToInt() - 30) }.background(CS.Lime, CircleShape).padding(horizontal = 9.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Rounded.School, null, tint = CS.Ink, modifier = Modifier.size(13.dp))
                Spacer(Modifier.width(4.dp))
                Text("Moi Uni", color = CS.Ink, fontSize = 11.sp, fontWeight = FontWeight.Medium)
            }
            if (!searching && !loading) rooms.forEach { r ->
                val (fx, fy) = pinSpots[(r.id + shuffle) % 6] ?: (0.5f to 0.5f)
                val on = r.id == sel?.id
                Text(
                    "${"%.1f".format(r.rent / 1000f).removeSuffix(".0")}k",
                    color = CS.Ink, fontSize = 11.sp, fontWeight = FontWeight.Medium,
                    modifier = Modifier.offset { IntOffset((w * fx).roundToInt(), (h * fy).roundToInt()) }
                        .clip(CircleShape).background(if (on) CS.Lime else CS.Cream).border(2.dp, CS.Ink, CircleShape)
                        .clickable { selected = r.id }.padding(horizontal = 9.dp, vertical = 4.dp)
                        .semantics { contentDescription = "${r.name}, KES ${kes(r.rent)}" },
                )
            }
        }

        Box(Modifier.align(Alignment.TopCenter).padding(top = 12.dp)) {
            when {
                searching -> Row(Modifier.background(CS.Card, CircleShape).border(1.dp, CS.Line, CircleShape).padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(color = CS.Lime, strokeWidth = 2.dp, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(8.dp)); Text("Searching this area…", color = CS.Cream, fontSize = 13.sp)
                }
                moved -> Row(
                    Modifier.clip(CircleShape).background(CS.Cream).clickable {
                        scope.launch { searching = true; delay(1000); shuffle++; searching = false; moved = false; toast("${rooms.size} rooms found in this area") }
                    }.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) { Icon(Icons.Rounded.Search, null, tint = CS.Ink, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(7.dp)); Text("Search this area", color = CS.Ink, fontSize = 13.sp, fontWeight = FontWeight.Medium) }
                else -> Text("Drag the map to explore", color = CS.Soft, fontSize = 11.sp, modifier = Modifier.background(Color(0xD90B0C10), CircleShape).padding(horizontal = 11.dp, vertical = 6.dp))
            }
        }

        AnimatedVisibility(sel != null && !searching && !loading, enter = fadeIn(), exit = fadeOut(), modifier = Modifier.align(Alignment.BottomCenter).padding(10.dp)) {
            if (sel != null) Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Color(0xF00B0C10)).border(1.dp, CS.GlassEdge, RoundedCornerShape(20.dp))
                    .clickable { onOpenRoom(sel.id) }.padding(7.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RoomPhoto(sel.photos.first(), null, Modifier.size(70.dp).clip(RoundedCornerShape(14.dp)))
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(sel.name, color = CS.Cream, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    Text("${sel.type.label} · ${sel.walkMinutes} min walk", color = CS.Soft, fontSize = 11.sp, modifier = Modifier.padding(vertical = 3.dp))
                    Text("KES ${kes(sel.rent)}/mo", color = CS.Cream, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                }
                Icon(Icons.Rounded.ChevronRight, null, tint = CS.Soft)
            }
        }
    }
}
