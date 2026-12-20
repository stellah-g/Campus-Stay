package com.campusstay.newcampusstay.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.LocalLaundryService
import androidx.compose.material.icons.rounded.LocalParking
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.campusstay.newcampusstay.data.Amenity
import com.campusstay.newcampusstay.data.Room
import com.campusstay.newcampusstay.ui.theme.CS
import java.text.NumberFormat
import java.util.Locale

fun kes(n: Int): String = NumberFormat.getNumberInstance(Locale.US).format(n)

fun Amenity.icon(): ImageVector = when (this) {
    Amenity.WiFi -> Icons.Rounded.Wifi
    Amenity.Water -> Icons.Rounded.WaterDrop
    Amenity.Security -> Icons.Rounded.Shield
    Amenity.Study -> Icons.AutoMirrored.Rounded.MenuBook
    Amenity.Power -> Icons.Rounded.Bolt
    Amenity.Gym -> Icons.Rounded.FitnessCenter
    Amenity.Parking -> Icons.Rounded.LocalParking
    Amenity.Laundry -> Icons.Rounded.LocalLaundryService
}

/** Small rounded label used on photos. */
@Composable
fun Tag(text: String, bg: Color, fg: Color, icon: ImageVector? = null, iconTint: Color = fg, modifier: Modifier = Modifier) {
    Row(modifier.background(bg, CircleShape).padding(horizontal = 9.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        if (icon != null) { Icon(icon, null, tint = iconTint, modifier = Modifier.size(13.dp)); Spacer(Modifier.width(4.dp)) }
        Text(text, color = fg, fontSize = 11.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun HeartButton(saved: Boolean, label: String, size: Dp = 36.dp, light: Boolean = false, onClick: () -> Unit) {
    Box(
        Modifier.size(size).clip(CircleShape).background(if (light) CS.Cream else CS.Night).clickable(onClick = onClick)
            .semantics { contentDescription = if (saved) "Remove $label from saved" else "Save $label" },
        contentAlignment = Alignment.Center,
    ) {
        Icon(if (saved) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder, null,
            tint = if (saved) CS.Coral else if (light) CS.Ink else CS.Cream, modifier = Modifier.size(size * 0.5f))
    }
}

@Composable
fun PhotoDots(count: Int, index: Int, modifier: Modifier = Modifier) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        repeat(count) { i ->
            Box(Modifier.size(width = if (i == index) 14.dp else 6.dp, height = 6.dp).background(if (i == index) CS.Cream else Color(0x80FFFFFF), CircleShape))
        }
    }
}

/** Big glass room card used on Explore. Tap the photo to flip photos; tap the info to open. */
@Composable
fun RoomCard(room: Room, saved: Boolean, onToggleSave: () -> Unit, onOpen: () -> Unit, modifier: Modifier = Modifier) {
    var photo by remember(room.id) { mutableIntStateOf(0) }
    Column(modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp)).glass(RoundedCornerShape(26.dp)).padding(6.dp)) {
        Box(
            Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(20.dp))
                .clickable { photo = (photo + 1) % room.photos.size }
                .semantics { contentDescription = "Photo ${photo + 1} of ${room.photos.size}. Tap for next photo" },
        ) {
            RoomPhoto(room.photos[photo], null, Modifier.fillMaxSize())
            Row(Modifier.align(Alignment.TopStart).padding(10.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Tag("Verified", CS.Lime, CS.Ink, Icons.Rounded.Verified)
                if (room.isNew) Tag("New", CS.Violet, CS.Ink)
            }
            Box(Modifier.align(Alignment.TopEnd).padding(8.dp)) { HeartButton(saved, room.name, onClick = onToggleSave) }
            Tag("${room.walkMinutes} min walk", CS.Night, CS.Cream, Icons.AutoMirrored.Rounded.DirectionsWalk, CS.Lime, Modifier.align(Alignment.BottomStart).padding(10.dp))
            PhotoDots(room.photos.size, photo, Modifier.align(Alignment.BottomEnd).padding(12.dp))
        }
        Row(Modifier.fillMaxWidth().clickable(onClick = onOpen).padding(start = 8.dp, end = 8.dp, top = 10.dp, bottom = 6.dp)) {
            Column(Modifier.weight(1f)) {
                Text(room.name, color = CS.Cream, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                Text("${room.type.label} · ${room.area}", color = CS.Soft, fontSize = 11.sp, modifier = Modifier.padding(top = 2.dp))
                Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    room.amenities.take(3).forEach { a ->
                        Box(Modifier.size(28.dp).background(CS.Card, RoundedCornerShape(9.dp)), contentAlignment = Alignment.Center) {
                            Icon(a.icon(), a.label, tint = CS.Lime, modifier = Modifier.size(15.dp))
                        }
                    }
                    Icon(Icons.Rounded.Star, null, tint = CS.Sun, modifier = Modifier.size(13.dp))
                    Text(room.rating.toString(), color = CS.Cream, fontSize = 11.sp)
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("KES", color = CS.Soft, fontSize = 11.sp)
                Text(kes(room.rent), color = CS.Cream, fontSize = 19.sp, fontWeight = FontWeight.Medium)
                Text("/month", color = CS.Soft, fontSize = 11.sp)
            }
        }
    }
}

/** Grey shimmer placeholder shown while rooms load. */
@Composable
fun shimmerBrush(): Brush {
    val t = rememberInfiniteTransition(label = "shimmer")
    val x by t.animateFloat(-600f, 1200f, infiniteRepeatable(tween(1100, easing = LinearEasing), RepeatMode.Restart), label = "shimmerX")
    return Brush.linearGradient(listOf(CS.Card, CS.Raised, CS.Card), start = Offset(x, 0f), end = Offset(x + 600f, 0f))
}

@Composable
fun SkeletonCard() {
    val b = shimmerBrush()
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp)).glass(RoundedCornerShape(26.dp)).padding(6.dp)) {
        Box(Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(20.dp)).background(b))
        Row(Modifier.padding(start = 8.dp, end = 8.dp, top = 12.dp, bottom = 6.dp)) {
            Column(Modifier.weight(1f)) {
                Box(Modifier.fillMaxWidth(0.62f).height(14.dp).clip(RoundedCornerShape(6.dp)).background(b))
                Spacer(Modifier.height(8.dp))
                Box(Modifier.fillMaxWidth(0.4f).height(10.dp).clip(RoundedCornerShape(6.dp)).background(b))
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) { repeat(3) { Box(Modifier.size(28.dp).clip(RoundedCornerShape(9.dp)).background(b)) } }
            }
            Box(Modifier.size(width = 56.dp, height = 34.dp).clip(RoundedCornerShape(8.dp)).background(b))
        }
    }
}
