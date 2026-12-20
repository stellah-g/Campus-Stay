package com.campusstay.newcampusstay.ui.saved

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Sort
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material.icons.rounded.EventBusy
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.campusstay.newcampusstay.data.AppState
import com.campusstay.newcampusstay.data.Room
import com.campusstay.newcampusstay.data.SampleData
import com.campusstay.newcampusstay.data.SavedAlert
import com.campusstay.newcampusstay.data.oldPrices
import com.campusstay.newcampusstay.data.savedAlerts
import com.campusstay.newcampusstay.ui.components.PillButton
import com.campusstay.newcampusstay.ui.components.RoomPhoto
import com.campusstay.newcampusstay.ui.components.kes
import com.campusstay.newcampusstay.ui.theme.CS
import kotlinx.coroutines.launch

private val sorts = listOf("Recently saved", "Lowest price", "Closest walk")

@Composable
fun SavedScreen(state: AppState, onBack: (() -> Unit)? = null, onOpenRoom: (Int) -> Unit, onCompare: (List<Int>) -> Unit, onExplore: () -> Unit, onSignIn: () -> Unit, onSimilar: (Room) -> Unit) {
    var sort by rememberSaveable { mutableStateOf(0) }
    var comparing by rememberSaveable { mutableStateOf(false) }
    val picked = remember { mutableStateListOf<Int>() }
    val snack = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    val rooms = state.saved.mapNotNull { id -> SampleData.rooms.firstOrNull { it.id == id } }.let { list ->
        when (sort) { 1 -> list.sortedBy { it.rent }; 2 -> list.sortedBy { it.walkMinutes }; else -> list.reversed() }
    }

    fun remove(r: Room) {
        val index = state.saved.indexOf(r.id)
        state.saved.remove(r.id); picked.remove(r.id)
        scope.launch {
            snack.currentSnackbarData?.dismiss()
            val res = snack.showSnackbar("Removed ${r.name}", actionLabel = "Undo", duration = SnackbarDuration.Short)
            if (res == SnackbarResult.ActionPerformed && r.id !in state.saved) state.saved.add(index.coerceIn(0, state.saved.size), r.id)
        }
    }
    fun share(r: Room) {
        val text = "Check out ${r.name} on Campus Stay: ${r.type.label}, KES ${kes(r.rent)}/month, ${r.walkMinutes} min walk to ${SampleData.campus}."
        context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text), "Share room"))
    }

    Box(Modifier.fillMaxSize().background(CS.Night)) {
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            Row(Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, top = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                if (onBack != null) {
                    Box(
                        Modifier.size(38.dp).clip(CircleShape).background(CS.Card).border(1.dp, CS.Line, CircleShape).clickable(onClick = onBack).semantics { contentDescription = "Back" },
                        contentAlignment = Alignment.Center,
                    ) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, null, tint = CS.Cream, modifier = Modifier.size(18.dp)) }
                    Spacer(Modifier.width(10.dp))
                } else Spacer(Modifier.width(4.dp))
                Column(Modifier.weight(1f)) {
                    Text("Saved", color = CS.Cream, fontSize = 26.sp, fontWeight = FontWeight.SemiBold)
                    Text("${rooms.size} rooms · ${SampleData.campus}", color = CS.Soft, fontSize = 12.sp)
                }
                if (rooms.size >= 2) Row(
                    Modifier.height(38.dp).clip(CircleShape).background(if (comparing) CS.Lime else CS.Card).border(1.dp, if (comparing) CS.Lime else CS.Line, CircleShape)
                        .clickable { comparing = !comparing; picked.clear() }.padding(horizontal = 13.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.CompareArrows, null, tint = if (comparing) CS.Ink else CS.Cream, modifier = Modifier.size(16.dp))
                    Text(if (comparing) " Cancel" else " Compare", color = if (comparing) CS.Ink else CS.Cream, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
            }
            if (rooms.isEmpty()) { EmptySaved(onExplore); return@Column }

            Row(Modifier.padding(horizontal = 18.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                Row(
                    Modifier.clip(CircleShape).background(CS.Card).border(1.dp, CS.Line, CircleShape).clickable { sort = (sort + 1) % sorts.size }.padding(horizontal = 11.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.Sort, null, tint = CS.Lime, modifier = Modifier.size(14.dp))
                    Text(" ${sorts[sort]}", color = CS.Cream, fontSize = 12.sp)
                }
                Spacer(Modifier.weight(1f))
                if (comparing) Text("Pick 2–3 rooms", color = CS.Lime, fontSize = 12.sp)
            }

            LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 110.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (!state.signedIn) item {
                    Row(
                        Modifier.fillMaxWidth().background(CS.LimeDeep, RoundedCornerShape(16.dp)).border(1.dp, CS.Lime.copy(alpha = 0.35f), RoundedCornerShape(16.dp)).clickable(onClick = onSignIn).padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.CloudSync, null, tint = CS.Lime, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(10.dp))
                        Text("Saved on this phone only. Sign in to keep them on any device.", color = CS.Cream, fontSize = 12.sp, lineHeight = 17.sp, modifier = Modifier.weight(1f))
                        Text("Sign in", color = CS.Lime, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                items(rooms, key = { it.id }) { r ->
                    SavedCard(
                        r, alert = savedAlerts[r.id], comparing = comparing, picked = r.id in picked,
                        onClick = {
                            if (comparing) { if (r.id in picked) picked.remove(r.id) else if (picked.size < 3) picked.add(r.id) }
                            else onOpenRoom(r.id)
                        },
                        onRemove = { remove(r) }, onShare = { share(r) }, onSimilar = { onSimilar(r) },
                    )
                }
            }
        }

        AnimatedVisibility(comparing && picked.size >= 2, Modifier.align(Alignment.BottomCenter).padding(16.dp)) {
            PillButton("Compare ${picked.size} rooms", icon = Icons.Rounded.CompareArrows) { onCompare(picked.toList()); comparing = false; picked.clear() }
        }
        SnackbarHost(snack, Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp))
    }
}

@Composable
private fun SavedCard(r: Room, alert: SavedAlert?, comparing: Boolean, picked: Boolean, onClick: () -> Unit, onRemove: () -> Unit, onShare: () -> Unit, onSimilar: () -> Unit) {
    val booked = alert == SavedAlert.Booked
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(CS.Card).border(1.5.dp, if (picked) CS.Lime else CS.Line, RoundedCornerShape(22.dp)).clickable(onClick = onClick),
    ) {
        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Box {
                RoomPhoto(r.photos.first(), r.name, Modifier.size(92.dp).clip(RoundedCornerShape(16.dp)))
                if (booked) Box(Modifier.size(92.dp).background(Color(0xAA0B0C10), RoundedCornerShape(16.dp)), contentAlignment = Alignment.Center) {
                    Text("Booked", color = CS.Cream, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
                if (comparing) Box(
                    Modifier.padding(6.dp).size(24.dp).background(if (picked) CS.Lime else Color(0xCC0B0C10), CircleShape).border(1.5.dp, if (picked) CS.Lime else CS.Cream, CircleShape),
                    contentAlignment = Alignment.Center,
                ) { if (picked) Icon(Icons.Rounded.Check, "Selected", tint = CS.Ink, modifier = Modifier.size(15.dp)) }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(r.name, color = CS.Cream, fontSize = 15.sp, fontWeight = FontWeight.Medium, maxLines = 1)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.AutoMirrored.Rounded.DirectionsWalk, null, tint = CS.Soft, modifier = Modifier.size(13.dp))
                    Text(" ${r.walkMinutes} min · ${r.type.label}  ", color = CS.Soft, fontSize = 12.sp)
                    Icon(Icons.Rounded.Star, null, tint = CS.Sun, modifier = Modifier.size(13.dp))
                    Text(" ${r.rating}", color = CS.Soft, fontSize = 12.sp)
                }
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text("KES ${kes(r.rent)}", color = CS.Cream, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                    oldPrices[r.id]?.let { Text("  ${kes(it)}", color = CS.Muted, fontSize = 12.sp, textDecoration = TextDecoration.LineThrough) }
                    Text(" /mo", color = CS.Soft, fontSize = 12.sp)
                }
            }
            if (!comparing) Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                SmallIcon(Icons.Rounded.Favorite, "Remove ${r.name}", CS.Coral, onRemove)
                SmallIcon(Icons.Rounded.Share, "Share ${r.name}", CS.Cream, onShare)
            }
        }
        if (alert != null && !comparing) {
            val (icon, color, text) = when (alert) {
                SavedAlert.PriceDrop -> Triple(Icons.Rounded.TrendingDown, CS.Mint, "Price dropped by KES ${kes((oldPrices[r.id] ?: r.rent) - r.rent)}")
                SavedAlert.FewLeft -> Triple(Icons.Rounded.LocalFireDepartment, CS.Sun, "Only 1 room left. 4 people viewed today")
                SavedAlert.Booked -> Triple(Icons.Rounded.EventBusy, CS.CoralSoft, "Just got booked")
            }
            Row(
                Modifier.fillMaxWidth().background(color.copy(alpha = 0.12f), RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp)).padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(icon, null, tint = color, modifier = Modifier.size(15.dp))
                Text("  $text", color = color, fontSize = 12.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                if (booked) Text("See similar", color = CS.Ink, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.clip(CircleShape).background(CS.CoralSoft).clickable(onClick = onSimilar).padding(horizontal = 10.dp, vertical = 4.dp))
            }
        }
    }
}

@Composable
private fun SmallIcon(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, tint: Color, onClick: () -> Unit) {
    Box(Modifier.size(34.dp).clip(CircleShape).background(CS.Raised).clickable(onClick = onClick).semantics { contentDescription = label }, contentAlignment = Alignment.Center) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(16.dp))
    }
}

@Composable
private fun EmptySaved(onExplore: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Box(Modifier.size(90.dp).background(CS.Card, CircleShape).border(1.dp, CS.Line, CircleShape), contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.Favorite, null, tint = CS.Coral, modifier = Modifier.size(38.dp))
        }
        Spacer(Modifier.height(18.dp))
        Text("No saved rooms yet", color = CS.Cream, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
        Text("Tap the heart on any room to keep it here and get price-drop alerts.", color = CS.Soft, fontSize = 13.sp, lineHeight = 19.sp, modifier = Modifier.padding(top = 6.dp, bottom = 20.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        PillButton("Explore rooms", modifier = Modifier.width(200.dp), onClick = onExplore)
    }
}
