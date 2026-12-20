package com.campusstay.newcampusstay.ui.saved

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.campusstay.newcampusstay.data.Amenity
import com.campusstay.newcampusstay.data.Room
import com.campusstay.newcampusstay.data.SampleData
import com.campusstay.newcampusstay.ui.components.BackHeader
import com.campusstay.newcampusstay.ui.components.RoomPhoto
import com.campusstay.newcampusstay.ui.components.kes
import com.campusstay.newcampusstay.ui.theme.CS

@Composable
fun CompareScreen(ids: List<Int>, onBack: () -> Unit, onOpenRoom: (Int) -> Unit) {
    val rooms = ids.mapNotNull { id -> SampleData.rooms.firstOrNull { it.id == id } }
    val cheapest = rooms.minByOrNull { it.rent }?.id
    val closest = rooms.minByOrNull { it.walkMinutes }?.id
    val best = rooms.maxByOrNull { it.rating }?.id
    Column(Modifier.fillMaxSize().background(CS.Night).statusBarsPadding()) {
        BackHeader("Compare rooms", onBack, subtitle = "Best value in each row is lime")
        Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 14.dp, vertical = 4.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Spacer(Modifier.weight(0.8f))
                rooms.forEach { r ->
                    Column(Modifier.weight(1f).clickable { onOpenRoom(r.id) }, horizontalAlignment = Alignment.CenterHorizontally) {
                        RoomPhoto(r.photos.first(), r.name, Modifier.fillMaxWidth().height(86.dp).clip(RoundedCornerShape(14.dp)))
                        Text(r.name, color = CS.Cream, fontSize = 12.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center, maxLines = 2, modifier = Modifier.padding(top = 6.dp))
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Row1("Rent / month", rooms) { r -> Cell("KES ${kes(r.rent)}", r.id == cheapest) }
            Row1("Walk to class", rooms) { r -> Cell("${r.walkMinutes} min", r.id == closest) }
            Row1("Rating", rooms) { r -> Cell("★ ${r.rating}", r.id == best) }
            Row1("Type", rooms) { r -> Cell(r.type.label, false) }
            Row1("Rooms free", rooms) { r -> Cell("${r.roomsFree}", false) }
            listOf(Amenity.WiFi, Amenity.Water, Amenity.Security, Amenity.Study, Amenity.Power).forEach { a ->
                Row1(a.label, rooms) { r -> Tick(a in r.amenities) }
            }
            Spacer(Modifier.height(16.dp))
            rooms.firstOrNull { it.id == cheapest }?.let { r ->
                Row(
                    Modifier.fillMaxWidth().background(CS.LimeDeep, RoundedCornerShape(18.dp)).border(1.dp, CS.Lime.copy(alpha = 0.4f), RoundedCornerShape(18.dp)).padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.EmojiEvents, null, tint = CS.Lime, modifier = Modifier.size(22.dp))
                    Text("  Best value: ${r.name} saves you KES ${kes((rooms.maxOf { it.rent } - r.rent) * 12)} a year.", color = CS.Cream, fontSize = 13.sp, lineHeight = 18.sp)
                }
            }
            Spacer(Modifier.height(40.dp))
        }
    }
}

@Composable
private fun Row1(label: String, rooms: List<Room>, cell: @Composable (Room) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp).background(CS.Card, RoundedCornerShape(12.dp)).padding(vertical = 10.dp, horizontal = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = CS.Soft, fontSize = 12.sp, modifier = Modifier.weight(0.8f))
        rooms.forEach { r -> Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { cell(r) } }
    }
}

@Composable
private fun Cell(text: String, win: Boolean) {
    Text(text, color = if (win) CS.Ink else CS.Cream, fontSize = 12.sp, fontWeight = FontWeight.Medium,
        modifier = if (win) Modifier.clip(CircleShape).background(CS.Lime).padding(horizontal = 8.dp, vertical = 3.dp) else Modifier)
}

@Composable
private fun Tick(on: Boolean) {
    Icon(if (on) Icons.Rounded.Check else Icons.Rounded.Close, if (on) "Yes" else "No", tint = if (on) CS.Mint else CS.Muted, modifier = Modifier.size(18.dp))
}
