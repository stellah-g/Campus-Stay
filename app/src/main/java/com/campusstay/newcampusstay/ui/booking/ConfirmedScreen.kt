package com.campusstay.newcampusstay.ui.booking

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.campusstay.newcampusstay.data.BookingDraft
import com.campusstay.newcampusstay.ui.components.PillButton
import com.campusstay.newcampusstay.ui.components.RoomPhoto
import com.campusstay.newcampusstay.ui.components.kes
import com.campusstay.newcampusstay.ui.theme.CS
import kotlin.random.Random

private data class Bit(val x: Float, val speed: Float, val drift: Float, val spin: Float, val size: Float, val color: Color, val delay: Float)

@Composable
fun ConfirmedScreen(draft: BookingDraft, onHome: () -> Unit, onBookings: () -> Unit, onChat: () -> Unit) {
    val fall = remember { Animatable(0f) }
    val pop = remember { Animatable(0f) }
    LaunchedEffect(Unit) { pop.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessLow)) }
    LaunchedEffect(Unit) { fall.animateTo(1f, tween(3200, easing = LinearEasing)) }
    val bits = remember {
        val colors = listOf(CS.Lime, CS.VioletSoft, CS.CoralSoft, CS.Sky, CS.Sun, CS.Mint)
        List(90) { Bit(Random.nextFloat(), 0.7f + Random.nextFloat() * 0.6f, Random.nextFloat() * 0.2f - 0.1f, Random.nextFloat() * 720f, 6f + Random.nextFloat() * 10f, colors.random(), Random.nextFloat() * 0.35f) }
    }
    val r = draft.room

    Box(Modifier.fillMaxSize().background(CS.Night)) {
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(36.dp))
            Box(Modifier.size(84.dp).graphicsLayer { scaleX = pop.value; scaleY = pop.value }.background(CS.Lime, CircleShape), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Check, null, tint = CS.Ink, modifier = Modifier.size(46.dp))
            }
            Spacer(Modifier.height(16.dp))
            Text(if (draft.viewingFirst) "Viewing booked!" else "You're booked!", color = CS.Cream, fontSize = 28.sp, fontWeight = FontWeight.SemiBold)
            Text(if (draft.viewingFirst) "${r.landlord.substringBefore(' ')} will confirm your time in Chats." else "${r.landlord.substringBefore(' ')} has been told. Your room is held for you.", color = CS.Soft, fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp))
            Spacer(Modifier.height(22.dp))

            // Ticket
            Column(Modifier.fillMaxWidth().background(CS.Card, RoundedCornerShape(24.dp)).border(1.dp, CS.Line, RoundedCornerShape(24.dp))) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    RoomPhoto(r.photos.first(), null, Modifier.size(62.dp).clip(RoundedCornerShape(14.dp)))
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(r.name, color = CS.Cream, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                        Text("${r.type.label} · ${r.area}", color = CS.Soft, fontSize = 12.sp)
                    }
                }
                Box(Modifier.fillMaxWidth().height(24.dp)) {
                    Box(Modifier.align(Alignment.CenterStart).padding(start = 0.dp).size(24.dp).graphicsLayer { translationX = -36f }.background(CS.Night, CircleShape))
                    Canvas(Modifier.fillMaxWidth().height(2.dp).align(Alignment.Center).padding(horizontal = 18.dp)) {
                        drawLine(CS.Line, Offset(0f, 0f), Offset(size.width, 0f), strokeWidth = 3f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f)))
                    }
                    Box(Modifier.align(Alignment.CenterEnd).size(24.dp).graphicsLayer { translationX = 36f }.background(CS.Night, CircleShape))
                }
                Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    if (draft.viewingFirst) Line("Preferred viewing", draft.viewingSlot)
                    else { Line("Move in", draft.moveIn); Line("Stay", if (draft.months == 4) "1 semester (4 months)" else "${draft.months} months") }
                    Line("You paid", if (draft.paid in 1 until draft.total) "KES ${kes(draft.paid)} of ${kes(draft.total)}" else "KES ${kes(draft.total)}")
                    Line("Method", draft.method)
                    Line("Reference", draft.ref)
                    Row(Modifier.fillMaxWidth().padding(top = 4.dp).background(CS.Mint.copy(alpha = 0.1f), RoundedCornerShape(12.dp)).padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.VerifiedUser, null, tint = CS.Mint, modifier = Modifier.size(16.dp))
                        Text("  Free cancellation within 48 hours.", color = CS.Mint, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
            PillButton("View my bookings", onClick = onBookings)
            Spacer(Modifier.height(10.dp))
            PillButton("Chat with ${r.landlord.substringBefore(' ')}", icon = Icons.AutoMirrored.Rounded.Chat, bg = CS.Card, fg = CS.Cream, onClick = onChat)
            Text("Back to home", color = CS.Soft, fontSize = 13.sp, modifier = Modifier.padding(vertical = 16.dp).clip(CircleShape).clickable(onClick = onHome).padding(horizontal = 14.dp, vertical = 8.dp))
        }

        // Confetti
        Canvas(Modifier.fillMaxSize()) {
            val t = fall.value
            if (t >= 1f) return@Canvas
            bits.forEach { b ->
                val p = ((t - b.delay) / (1f - b.delay)).coerceIn(0f, 1f)
                if (p <= 0f) return@forEach
                val x = (b.x + b.drift * p) * size.width
                val y = -40f + p * b.speed * size.height * 1.2f
                rotate(b.spin * p, Offset(x, y)) {
                    drawRect(b.color.copy(alpha = 1f - p * 0.6f), Offset(x, y), Size(b.size, b.size * 0.5f))
                }
            }
        }
    }
}
