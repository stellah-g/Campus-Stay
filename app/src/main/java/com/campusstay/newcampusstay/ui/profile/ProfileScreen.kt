package com.campusstay.newcampusstay.ui.profile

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.HomeWork
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Receipt
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.campusstay.newcampusstay.data.AppState
import com.campusstay.newcampusstay.data.SampleData
import com.campusstay.newcampusstay.ui.components.Avatar
import com.campusstay.newcampusstay.ui.components.IconTile
import com.campusstay.newcampusstay.ui.components.PillButton
import com.campusstay.newcampusstay.ui.components.RoomPhoto
import com.campusstay.newcampusstay.ui.theme.CS

@Composable
fun ProfileScreen(
    state: AppState,
    onSignIn: () -> Unit,
    onChats: () -> Unit,
    onBookings: () -> Unit,
    onPayments: () -> Unit,
    onOpenRoom: (Int) -> Unit,
    onLandlord: () -> Unit,
    toast: (String) -> Unit,
    onLogout: () -> Unit = {},
) {
    Column(Modifier.fillMaxSize().background(CS.Night).statusBarsPadding().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
        Spacer(Modifier.height(14.dp))
        Text("Profile", color = CS.Cream, fontSize = 26.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(14.dp))

        if (!state.signedIn) GuestCard(onSignIn) else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Avatar("RO", CS.Lime, size = 64, online = true)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(state.fullName, color = CS.Cream, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                        Icon(Icons.Rounded.Verified, "Verified", tint = CS.Sky, modifier = Modifier.padding(start = 5.dp).size(17.dp))
                    }
                    Text("Student · ${SampleData.campus}", color = CS.Soft, fontSize = 12.sp)
                    Text("+254 7•• ••• 482", color = CS.Muted, fontSize = 12.sp)
                }
            }
            Spacer(Modifier.height(16.dp))
            CurrentStay(onClick = { onOpenRoom(0) })
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Stat("${state.saved.size}", "Saved", CS.Coral, Modifier.weight(1f))
                Stat("3", "Bookings", CS.Lime, Modifier.weight(1f))
                Stat("${state.chats.size}", "Chats", CS.VioletSoft, Modifier.weight(1f))
            }
        }

        Section("Activity")
        Group {
            MenuRow(Icons.AutoMirrored.Rounded.Chat, CS.VioletSoft, "Chats", badge = state.unreadChats().takeIf { it > 0 }?.toString(), onClick = onChats)
            MenuRow(Icons.Rounded.CalendarMonth, CS.Lime, "My bookings", onClick = onBookings)
            MenuRow(Icons.Rounded.Receipt, CS.Sun, "Payments & receipts", onClick = onPayments, last = true)
        }

        Section("Settings")
        Group {
            ToggleRow(Icons.Rounded.Notifications, CS.CoralSoft, "Notifications", "Price drops, chats, booking updates", state.notifications) { state.notifications = it }
            ToggleRow(Icons.Rounded.Language, CS.Sky, "Kiswahili", if (state.kiswahili) "Lugha: Kiswahili" else "Language: English", state.kiswahili) {
                state.kiswahili = it; toast(if (it) "Kiswahili translation arrives in a later update" else "Language set to English")
            }
            MenuRow(Icons.Rounded.Shield, CS.Mint, "Privacy & safety", onClick = { toast("Your number is never shown to landlords before booking") })
            MenuRow(Icons.AutoMirrored.Rounded.HelpOutline, CS.Soft, "Help centre", onClick = onChats, last = true)
        }

        Spacer(Modifier.height(16.dp))
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF2B2550), Color(0xFF15171D)))).border(1.dp, CS.Violet.copy(alpha = 0.4f), RoundedCornerShape(22.dp))
                .clickable(onClick = onLandlord).padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconTile(Icons.Rounded.HomeWork, CS.Ink, bg = CS.VioletSoft, size = 44)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("Own a property near campus?", color = CS.Cream, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Text("List it free and reach 2,000+ students", color = CS.Soft, fontSize = 12.sp)
            }
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = CS.VioletSoft)
        }

        if (state.signedIn) {
            Spacer(Modifier.height(16.dp))
            Row(
                Modifier.fillMaxWidth().clip(CircleShape).border(1.dp, CS.Line, CircleShape).clickable(onClick = onLogout).padding(14.dp),
                horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.AutoMirrored.Rounded.Logout, null, tint = CS.Coral, modifier = Modifier.size(18.dp))
                Text("  Log out", color = CS.Coral, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            }
        }
        Text("Campus Stay v0.3", color = CS.Muted, fontSize = 11.sp, modifier = Modifier.align(Alignment.CenterHorizontally).padding(vertical = 18.dp))
    }
}

@Composable
private fun GuestCard(onSignIn: () -> Unit) {
    Column(Modifier.fillMaxWidth().background(CS.Card, RoundedCornerShape(24.dp)).border(1.dp, CS.Line, RoundedCornerShape(24.dp)).padding(18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(56.dp).background(CS.Raised, CircleShape), contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Person, null, tint = CS.Soft, modifier = Modifier.size(28.dp)) }
            Spacer(Modifier.width(12.dp))
            Column {
                Text("You're browsing as a guest", color = CS.Cream, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                Text("Sign in only when you book, pay or chat", color = CS.Soft, fontSize = 12.sp)
            }
        }
        Spacer(Modifier.height(14.dp))
        PillButton("Sign in or create account", onClick = onSignIn)
    }
}

@Composable
private fun CurrentStay(onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(CS.Card).border(1.dp, CS.Lime.copy(alpha = 0.35f), RoundedCornerShape(22.dp)).clickable(onClick = onClick).padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RoomPhoto(SampleData.rooms[0].photos.first(), null, Modifier.size(66.dp).clip(RoundedCornerShape(16.dp)))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text("CURRENT STAY", color = CS.Lime, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp)
            Text("Greenview Residence · Rm 12", color = CS.Cream, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Text("Rent due 5 Jan · KES 7,500", color = CS.Soft, fontSize = 12.sp)
        }
        Text("Pay", color = CS.Ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.clip(CircleShape).background(CS.Lime).padding(horizontal = 14.dp, vertical = 6.dp))
    }
}

@Composable
private fun Stat(value: String, label: String, color: Color, modifier: Modifier) {
    Column(modifier.background(CS.Card, RoundedCornerShape(18.dp)).border(1.dp, CS.Line, RoundedCornerShape(18.dp)).padding(vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = color, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
        Text(label, color = CS.Soft, fontSize = 11.sp)
    }
}

@Composable
private fun Section(title: String) {
    Text(title.uppercase(), color = CS.Muted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp, modifier = Modifier.padding(top = 22.dp, bottom = 8.dp, start = 4.dp))
}

@Composable
private fun Group(content: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth().background(CS.Card, RoundedCornerShape(20.dp)).border(1.dp, CS.Line, RoundedCornerShape(20.dp))) { content() }
}

@Composable
private fun MenuRow(icon: ImageVector, tint: Color, title: String, badge: String? = null, last: Boolean = false, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        IconTile(icon, tint)
        Text(title, color = CS.Cream, fontSize = 14.sp, modifier = Modifier.weight(1f).padding(start = 12.dp))
        if (badge != null) Text(badge, color = CS.Ink, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.background(CS.Coral, CircleShape).padding(horizontal = 7.dp, vertical = 2.dp))
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = CS.Muted)
    }
    if (!last) Box(Modifier.fillMaxWidth().padding(start = 60.dp).height(1.dp).background(CS.Line))
}

@Composable
private fun ToggleRow(icon: ImageVector, tint: Color, title: String, sub: String, on: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().clickable { onChange(!on) }.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        IconTile(icon, tint)
        Column(Modifier.weight(1f).padding(start = 12.dp)) {
            Text(title, color = CS.Cream, fontSize = 14.sp)
            Text(sub, color = CS.Muted, fontSize = 11.sp)
        }
        Switch(on, onChange, colors = SwitchDefaults.colors(checkedThumbColor = CS.Ink, checkedTrackColor = CS.Lime, uncheckedThumbColor = CS.Soft, uncheckedTrackColor = CS.Raised, uncheckedBorderColor = CS.Line))
    }
    Box(Modifier.fillMaxWidth().padding(start = 60.dp).height(1.dp).background(CS.Line))
}
