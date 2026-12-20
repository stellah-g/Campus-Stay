package com.campusstay.newcampusstay.ui.profile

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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.campusstay.newcampusstay.data.SampleData
import com.campusstay.newcampusstay.ui.components.BackHeader
import com.campusstay.newcampusstay.ui.components.IconTile
import com.campusstay.newcampusstay.ui.components.RoomPhoto
import com.campusstay.newcampusstay.ui.theme.CS

private data class Booking(val roomId: Int, val status: String, val color: Color, val dates: String, val amount: String, val action: String)

private val bookings = listOf(
    Booking(0, "Active", CS.Lime, "Sep 2026 – Aug 2027 · Room 12", "KES 7,500/mo", "Pay rent"),
    Booking(1, "Upcoming", CS.Violet, "Viewing · Sat 10:00", "KES 500 viewing fee", "Directions"),
    Booking(2, "Past", CS.Coral, "Jan – Aug 2026", "KES 4,800/mo", "Review"),
)

@Composable
fun BookingsScreen(onBack: () -> Unit, onOpenRoom: (Int) -> Unit, toast: (String) -> Unit, newOnes: List<com.campusstay.newcampusstay.data.BookingDraft> = emptyList()) {
    val all = newOnes.map { d ->
        Booking(d.roomId, if (d.viewingFirst) "Viewing booked" else "Upcoming", CS.Violet, if (d.viewingFirst) "Viewing · ${d.viewingSlot}" else "From ${d.moveIn} · ${d.months} months", "Paid KES ${com.campusstay.newcampusstay.ui.components.kes(if (d.paid > 0) d.paid else d.total)} · ${d.ref}", "Directions")
    } + bookings
    Column(Modifier.fillMaxSize().background(CS.Night).statusBarsPadding()) {
        BackHeader("My bookings", onBack, subtitle = "Free cancellation within 48 hours.")
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(all) { b ->
                val r = SampleData.rooms[b.roomId]
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(b.color.copy(alpha = 0.10f)).border(1.dp, b.color.copy(alpha = 0.45f), RoundedCornerShape(22.dp)).clickable { onOpenRoom(r.id) }) {
                    Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        RoomPhoto(r.photos.first(), null, Modifier.size(70.dp).clip(RoundedCornerShape(16.dp)))
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(b.status.uppercase(), color = b.color, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp,
                                modifier = Modifier.background(b.color.copy(alpha = 0.18f), CircleShape).padding(horizontal = 8.dp, vertical = 2.dp))
                            Text(r.name, color = CS.Cream, fontSize = 15.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(top = 4.dp))
                            Text(b.dates, color = CS.Soft, fontSize = 12.sp)
                        }
                    }
                    Row(Modifier.fillMaxWidth().background(b.color.copy(alpha = 0.08f)).padding(horizontal = 14.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(b.amount, color = CS.Cream, fontSize = 13.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                        Text(b.action, color = CS.Ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.clip(CircleShape).background(b.color).clickable { toast("${b.action}: available after the booking flow in Stage 4") }.padding(horizontal = 12.dp, vertical = 5.dp))
                    }
                }
            }
        }
    }
}

private data class Payment(val title: String, val date: String, val amount: String, val mpesa: Boolean, val ref: String)
private val payments = listOf(
    Payment("Rent · Greenview Residence", "5 Dec 2026", "KES 7,500", true, "SLK4H7XQ2P"),
    Payment("Viewing fee · Kesses Court", "28 Nov 2026", "KES 500", true, "SKR2M9DD1A"),
    Payment("Rent · Greenview Residence", "5 Nov 2026", "KES 7,500", false, "Card •• 4417"),
    Payment("Deposit · Greenview Residence", "20 Aug 2026", "KES 7,500", true, "SH81LQ3ZW0"),
)

@Composable
fun PaymentsScreen(onBack: () -> Unit, toast: (String) -> Unit) {
    Column(Modifier.fillMaxSize().background(CS.Night).statusBarsPadding()) {
        BackHeader("Payments & receipts", onBack)
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(bottom = 6.dp)) {
                    Column(Modifier.weight(1f).background(CS.LimeDeep, RoundedCornerShape(18.dp)).padding(14.dp)) {
                        Text("Paid this year", color = CS.Soft, fontSize = 11.sp)
                        Text("KES 52,500", color = CS.Lime, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Column(Modifier.weight(1f).background(CS.Card, RoundedCornerShape(18.dp)).border(1.dp, CS.Line, RoundedCornerShape(18.dp)).padding(14.dp)) {
                        Text("Next due", color = CS.Soft, fontSize = 11.sp)
                        Text("5 Jan", color = CS.Cream, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            items(payments) { p ->
                Row(Modifier.fillMaxWidth().background(CS.Card, RoundedCornerShape(18.dp)).border(1.dp, CS.Line, RoundedCornerShape(18.dp)).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconTile(if (p.mpesa) Icons.Rounded.PhoneAndroid else Icons.Rounded.CreditCard, if (p.mpesa) Color.White else CS.Ink, bg = if (p.mpesa) CS.MpesaGreen else CS.Sky, size = 40)
                    Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                        Text(p.title, color = CS.Cream, fontSize = 13.sp, fontWeight = FontWeight.Medium, maxLines = 1)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.CheckCircle, null, tint = CS.Mint, modifier = Modifier.size(12.dp))
                            Text(" ${p.date} · ${p.ref}", color = CS.Soft, fontSize = 11.sp)
                        }
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(p.amount, color = CS.Cream, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Box(Modifier.padding(top = 4.dp).size(28.dp).clip(CircleShape).background(CS.Raised).clickable { toast("Receipt saved") }, contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Download, "Download receipt", tint = CS.Lime, modifier = Modifier.size(15.dp))
                        }
                    }
                }
            }
        }
    }
}
