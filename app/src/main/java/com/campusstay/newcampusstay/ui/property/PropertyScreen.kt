package com.campusstay.newcampusstay.ui.property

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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.campusstay.newcampusstay.data.AppState
import com.campusstay.newcampusstay.data.SampleData
import com.campusstay.newcampusstay.ui.components.HeartButton
import com.campusstay.newcampusstay.ui.components.PhotoDots
import com.campusstay.newcampusstay.ui.components.RoomPhoto
import com.campusstay.newcampusstay.ui.components.Tag
import com.campusstay.newcampusstay.ui.components.icon
import com.campusstay.newcampusstay.ui.components.kes
import com.campusstay.newcampusstay.ui.theme.CS

@Composable
fun PropertyScreen(
    roomId: Int,
    state: AppState,
    onBack: () -> Unit,
    onBook: (Int) -> Unit,
    onChat: (Int) -> Unit,
    onCall: (Int) -> Unit,
    toast: (String) -> Unit,
) {
    val room = SampleData.rooms.firstOrNull { it.id == roomId } ?: SampleData.rooms.first()
    val pager = rememberPagerState { room.photos.size }
    val initials = room.landlord.split(" ").mapNotNull { it.firstOrNull()?.toString() }.joinToString("")

    Column(Modifier.fillMaxSize().background(CS.Night)) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Box(Modifier.fillMaxWidth().height(320.dp)) {
                HorizontalPager(state = pager, modifier = Modifier.fillMaxSize()) { page ->
                    RoomPhoto(room.photos[page], "Photo ${page + 1} of ${room.name}", Modifier.fillMaxSize())
                }
                Row(Modifier.fillMaxWidth().statusBarsPadding().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    CircleBtn(Icons.AutoMirrored.Rounded.ArrowBack, "Back", onBack)
                    Spacer(Modifier.weight(1f))
                    CircleBtn(Icons.Rounded.Share, "Share") { toast("Share link copied") }
                    Spacer(Modifier.width(8.dp))
                    HeartButton(state.isSaved(room.id), room.name, size = 42.dp, light = true) {
                        toast(if (state.toggleSaved(room.id)) "Saved to your list" else "Removed from saved")
                    }
                }
                Tag("360° tour", CS.Night, CS.Cream, Icons.Rounded.ViewInAr, CS.Lime,
                    Modifier.align(Alignment.BottomStart).padding(start = 14.dp, bottom = 40.dp).clickable { toast("360° tour opens here once landlords upload one") })
                PhotoDots(room.photos.size, pager.currentPage, Modifier.align(Alignment.BottomCenter).padding(bottom = 42.dp))
            }
            Column(
                Modifier.fillMaxWidth().padding(top = 0.dp).background(CS.Night, RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Tag("Verified", CS.Lime, CS.Ink, Icons.Rounded.Verified)
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.Rounded.Star, null, tint = CS.Sun, modifier = Modifier.size(14.dp))
                    Text(" ${room.rating}", color = CS.Cream, fontSize = 12.sp)
                    Text("  (126 reviews)", color = CS.Soft, fontSize = 12.sp)
                }
                Text(room.name, color = CS.Cream, fontSize = 24.sp, fontWeight = FontWeight.SemiBold, lineHeight = 28.sp)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.AutoMirrored.Rounded.DirectionsWalk, null, tint = CS.Lime, modifier = Modifier.size(15.dp))
                    Text("  ${room.walkMinutes} min walk to main gate · ${room.area}", color = CS.Soft, fontSize = 12.sp)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    room.amenities.take(4).forEach { a ->
                        Column(
                            Modifier.weight(1f).background(CS.Card, RoundedCornerShape(14.dp)).padding(vertical = 10.dp, horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Icon(a.icon(), null, tint = CS.Lime, modifier = Modifier.size(19.dp))
                            Spacer(Modifier.height(5.dp))
                            Text(a.label, color = CS.Cream, fontSize = 11.sp, textAlign = TextAlign.Center, maxLines = 2)
                        }
                    }
                }
                Text(
                    "${room.type.label} room with a reading desk, wardrobe and natural light. Quiet compound, secure gate, and a short walk to lecture halls. ${room.roomsFree} room${if (room.roomsFree == 1) "" else "s"} free right now.",
                    color = CS.Soft, fontSize = 13.sp, lineHeight = 20.sp,
                )
                Text("Your landlord", color = CS.Cream, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                Column(Modifier.fillMaxWidth().background(CS.Card, RoundedCornerShape(20.dp)).border(1.dp, CS.Lime, RoundedCornerShape(20.dp)).padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(48.dp).background(CS.Violet, CircleShape), contentAlignment = Alignment.Center) {
                            Text(initials, color = CS.Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                            Box(Modifier.align(Alignment.BottomEnd).size(13.dp).background(CS.Mint, CircleShape).border(2.dp, CS.Card, CircleShape))
                        }
                        Spacer(Modifier.width(11.dp))
                        Column(Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(room.landlord, color = CS.Cream, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                                Spacer(Modifier.width(5.dp))
                                Icon(Icons.Rounded.Verified, null, tint = CS.Lime, modifier = Modifier.size(15.dp))
                            }
                            Text("Verified landlord · Online now", color = CS.Soft, fontSize = 11.sp)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("~1 hr" to "Reply time", "98%" to "Response rate", "3 yrs" to "On Campus Stay").forEach { (v, l) ->
                            Column(Modifier.weight(1f).background(CS.Night, RoundedCornerShape(12.dp)).padding(vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(v, color = CS.Cream, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                Text(l, color = CS.Soft, fontSize = 11.sp)
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        WideBtn("Chat", Icons.Rounded.ChatBubbleOutline, lime = true, Modifier.weight(1f)) { onChat(room.id) }
                        WideBtn("Call", Icons.Rounded.Phone, lime = false, Modifier.weight(1f)) { onCall(room.id) }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row {
                        Icon(Icons.Rounded.Shield, null, tint = CS.Lime, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Calls go through Campus Stay. Your number stays private until you book.", color = CS.Soft, fontSize = 11.sp)
                    }
                }
                Spacer(Modifier.height(4.dp))
            }
        }
        Row(
            Modifier.fillMaxWidth().background(CS.Night).border(1.dp, CS.Line).navigationBarsPadding().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text("KES ${kes(room.rent)}", color = CS.Cream, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                Text("per month · bills incl.", color = CS.Soft, fontSize = 11.sp)
            }
            Row(
                Modifier.height(50.dp).clip(CircleShape).background(CS.Lime).clickable { onBook(room.id) }.padding(horizontal = 22.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Book now", color = CS.Ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.width(7.dp))
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, tint = CS.Ink, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun CircleBtn(icon: ImageVector, label: String, onClick: () -> Unit) {
    Box(Modifier.size(42.dp).clip(CircleShape).background(CS.Cream).clickable(onClick = onClick).semantics { contentDescription = label }, contentAlignment = Alignment.Center) {
        Icon(icon, null, tint = CS.Ink, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun WideBtn(label: String, icon: ImageVector, lime: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Row(
        modifier.height(46.dp).clip(CircleShape).background(if (lime) CS.Lime else CS.Raised).clickable(onClick = onClick),
        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = if (lime) CS.Ink else CS.Mint, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(7.dp))
        Text(label, color = if (lime) CS.Ink else CS.Cream, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    }
}
