package com.campusstay.newcampusstay.ui.booking

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.campusstay.newcampusstay.data.BookingDraft
import com.campusstay.newcampusstay.data.Room
import com.campusstay.newcampusstay.ui.components.BackHeader
import com.campusstay.newcampusstay.ui.components.PillButton
import com.campusstay.newcampusstay.ui.components.RoomPhoto
import com.campusstay.newcampusstay.ui.components.kes
import com.campusstay.newcampusstay.ui.theme.CS

/** The next 7 days, e.g. "Tue 22 Dec". The student picks a preferred day; the landlord confirms the exact time. */
private fun nextDays(): List<String> {
    val f = java.time.format.DateTimeFormatter.ofPattern("EEE d MMM", java.util.Locale.ENGLISH)
    val today = java.time.LocalDate.now()
    return (1..7).map { today.plusDays(it.toLong()).format(f) }
}
private val dayParts = listOf("Morning", "Afternoon", "Evening")
private val moveIns = listOf("5 Jan 2027", "10 Jan 2027", "15 Jan 2027", "1 Feb 2027")
private val durations = listOf(4 to "1 semester", 6 to "6 months", 12 to "12 months")

@Composable
fun BookingScreen(room: Room, onBack: () -> Unit, onContinue: (BookingDraft) -> Unit) {
    var viewFirst by rememberSaveable { mutableStateOf(false) }
    val days = remember { nextDays() }
    var day by rememberSaveable { mutableIntStateOf(0) }
    var part by rememberSaveable { mutableIntStateOf(0) }
    var moveIn by rememberSaveable { mutableIntStateOf(0) }
    var months by rememberSaveable { mutableIntStateOf(4) }
    val draft = BookingDraft(room.id, viewFirst, moveIns[moveIn], months, "${days[day]} · ${dayParts[part]}")

    Column(Modifier.fillMaxSize().background(CS.Night).statusBarsPadding().navigationBarsPadding()) {
        BackHeader(if (viewFirst) "Book a viewing" else "Book this room", onBack, subtitle = "Step 1 of 2")
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            Row(Modifier.fillMaxWidth().background(CS.Card, RoundedCornerShape(20.dp)).border(1.dp, CS.Line, RoundedCornerShape(20.dp)).padding(9.dp), verticalAlignment = Alignment.CenterVertically) {
                RoomPhoto(room.photos.first(), null, Modifier.size(64.dp).clip(RoundedCornerShape(14.dp)))
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(room.name, color = CS.Cream, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                    Text("${room.type.label} · ${room.walkMinutes} min to campus", color = CS.Soft, fontSize = 12.sp)
                    Text("KES ${kes(room.rent)}/month", color = CS.Lime, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
            }
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth().background(CS.Card, CircleShape).padding(4.dp)) {
                Seg("Book now", Icons.Rounded.Key, !viewFirst, Modifier.weight(1f)) { viewFirst = false }
                Seg("View first", Icons.Rounded.Visibility, viewFirst, Modifier.weight(1f)) { viewFirst = true }
            }
            Spacer(Modifier.height(18.dp))
            if (viewFirst) {
                Label("Preferred day")
                Chips(days, day) { day = it }
                Spacer(Modifier.height(16.dp))
                Label("Best time of day")
                Chips(dayParts, part) { part = it }
                Text("Pay KES 500 to hold your viewing. The landlord confirms the exact time with you in Chats.", color = CS.Soft, fontSize = 12.sp, lineHeight = 17.sp, modifier = Modifier.padding(top = 10.dp))
            } else {
                Label("Move-in date")
                Chips(moveIns, moveIn) { moveIn = it }
                Spacer(Modifier.height(16.dp))
                Label("How long")
                Chips(durations.map { it.second }, durations.indexOfFirst { it.first == months }) { months = durations[it].first }
            }
            Spacer(Modifier.height(20.dp))
            Column(Modifier.fillMaxWidth().background(CS.Card, RoundedCornerShape(20.dp)).border(1.dp, CS.Line, RoundedCornerShape(20.dp)).padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (viewFirst) Line("Viewing fee", "KES 500")
                else { Line("First month", "KES ${kes(room.rent)}"); Line("Deposit (refundable)", "KES ${kes(room.rent)}") }
                Box(Modifier.fillMaxWidth().height(1.dp).background(CS.Line))
                Row { Text("Pay today", color = CS.Cream, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f)); Text("KES ${kes(draft.total)}", color = CS.Lime, fontSize = 17.sp, fontWeight = FontWeight.SemiBold) }
            }
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth().background(CS.Mint.copy(alpha = 0.1f), RoundedCornerShape(14.dp)).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.VerifiedUser, null, tint = CS.Mint, modifier = Modifier.size(18.dp))
                Text("  Free cancellation within 48 hours.", color = CS.Mint, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            }
            Spacer(Modifier.height(20.dp))
        }
        Box(Modifier.padding(16.dp)) { PillButton("Continue to payment", icon = Icons.AutoMirrored.Rounded.ArrowForward) { onContinue(draft) } }
    }
}

@Composable
private fun Seg(text: String, icon: ImageVector, on: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Row(
        modifier.height(42.dp).clip(CircleShape).background(if (on) CS.Lime else CS.Card).clickable(onClick = onClick),
        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = if (on) CS.Ink else CS.Soft, modifier = Modifier.size(17.dp))
        Text("  $text", color = if (on) CS.Ink else CS.Soft, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
internal fun Label(text: String) = Text(text, color = CS.Cream, fontSize = 14.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(bottom = 8.dp))

@Composable
private fun Chips(items: List<String>, selected: Int, onPick: (Int) -> Unit) {
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items.forEachIndexed { i, t ->
            Row(
                Modifier.clip(RoundedCornerShape(14.dp)).background(if (i == selected) CS.LimeDeep else CS.Card)
                    .border(1.5.dp, if (i == selected) CS.Lime else CS.Line, RoundedCornerShape(14.dp)).clickable { onPick(i) }.padding(horizontal = 14.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (i == selected) Icon(Icons.Rounded.EventAvailable, null, tint = CS.Lime, modifier = Modifier.padding(end = 6.dp).size(15.dp))
                Text(t, color = if (i == selected) CS.Lime else CS.Cream, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
internal fun Line(label: String, value: String) {
    Row { Text(label, color = CS.Soft, fontSize = 13.sp, modifier = Modifier.weight(1f)); Text(value, color = CS.Cream, fontSize = 13.sp) }
}
