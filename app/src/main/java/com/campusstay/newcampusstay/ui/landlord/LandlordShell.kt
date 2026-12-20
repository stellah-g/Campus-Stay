package com.campusstay.newcampusstay.ui.landlord

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.campusstay.newcampusstay.data.AppState
import com.campusstay.newcampusstay.data.RequestStatus
import com.campusstay.newcampusstay.data.TenantRequest
import com.campusstay.newcampusstay.ui.chat.ChatThreadScreen
import com.campusstay.newcampusstay.ui.components.Avatar
import com.campusstay.newcampusstay.ui.components.BackHeader
import com.campusstay.newcampusstay.ui.components.PillButton
import com.campusstay.newcampusstay.ui.components.kes
import com.campusstay.newcampusstay.ui.theme.CS

enum class LTab(val label: String, val icon: ImageVector, val route: String) {
    Overview("Overview", Icons.Rounded.Dashboard, "l_overview"),
    Listings("Listings", Icons.Rounded.Apartment, "l_listings"),
    List("List", Icons.Rounded.Add, "l_list"),
    Requests("Requests", Icons.Rounded.Inbox, "l_requests"),
    Payouts("Payouts", Icons.Rounded.AccountBalanceWallet, "l_payouts"),
}

private val landlordReplies = listOf(
    "Yes, still available",
    "Viewing slots: Thu 10am · Sat 11am · Sat 2pm",
    "Water and Wi-Fi are included",
    "Please book through the app",
)

private fun tenantReply(text: String): String {
    val t = text.lowercase()
    return when {
        "slot" in t || "viewing" in t -> "Sat 11am works for me. See you then!"
        "available" in t -> "Great! Can I come and see it this week?"
        "included" in t -> "Perfect, thanks for confirming."
        "book" in t -> "Okay, I'll book now."
        else -> "Thank you!"
    }
}

/** The whole landlord side, with its own bottom bar. */
@Composable
fun LandlordMode(state: AppState, onSwitchToStudent: () -> Unit, toast: (String) -> Unit) {
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val current = LTab.entries.firstOrNull { it.route == entry?.destination?.route }
    val data = state.landlord
    fun go(tab: LTab) = nav.navigate(tab.route) {
        popUpTo(nav.graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true; restoreState = true
    }

    Scaffold(
        containerColor = CS.Night,
        bottomBar = { if (current != null && current != LTab.List) LandlordBar(current, data.pending(), ::go) },
    ) { pad ->
        NavHost(nav, startDestination = LTab.Overview.route, modifier = Modifier.padding(bottom = pad.calculateBottomPadding())) {
            composable(LTab.Overview.route) {
                OverviewScreen(state, onSwitchToStudent, onRequest = { nav.navigate("l_request/$it") }, onAllRequests = { go(LTab.Requests) }, onWithdraw = { go(LTab.Payouts) }, onVerify = { go(LTab.Listings) })
            }
            composable(LTab.Listings.route) { ListingsScreen(data, onAdd = { nav.navigate(LTab.List.route) }, toast = toast) }
            composable(LTab.List.route) {
                ListWizard(onClose = { nav.popBackStack() }, onPublished = { listing ->
                    if (com.campusstay.newcampusstay.data.Cloud.signedIn) com.campusstay.newcampusstay.data.Cloud.publishListing(listing, state.fullName) else data.listings.add(0, listing)
                    nav.popBackStack(); go(LTab.Listings); toast("Sent for review. We'll check it within 24 hours.") })
            }
            composable(LTab.Requests.route) {
                RequestsScreen(state, onRequest = { nav.navigate("l_request/$it") }, onChat = { nav.navigate("l_chat/$it") })
            }
            composable("l_request/{id}") { back ->
                val r = data.requests.firstOrNull { it.id == back.arguments?.getString("id")?.toIntOrNull() }
                if (r != null) RequestDetail(r, onBack = { nav.popBackStack() }, onChat = {
                    val t = data.landlordChats.firstOrNull { it.name == r.student }
                    if (t != null) nav.navigate("l_chat/${t.id}") else toast("Chat opens once ${r.student.substringBefore(' ')} messages you")
                }, toast = toast)
            }
            composable("l_chat/{id}") { back ->
                val t = data.landlordChats.firstOrNull { it.id == back.arguments?.getString("id")?.toIntOrNull() }
                if (t != null) ChatThreadScreen(t, onBack = { nav.popBackStack() }, replies = landlordReplies, reply = ::tenantReply)
            }
            composable(LTab.Payouts.route) { PayoutsScreen(data, toast) }
        }
    }
}

@Composable
private fun LandlordBar(selected: LTab, pending: Int, onSelect: (LTab) -> Unit) {
    Box(Modifier.fillMaxWidth().background(CS.Night).navigationBarsPadding().padding(start = 10.dp, end = 10.dp, top = 6.dp, bottom = 10.dp)) {
        Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(72.dp).background(CS.Card, RoundedCornerShape(24.dp)).border(1.dp, CS.Line, RoundedCornerShape(24.dp)))
        Row(Modifier.align(Alignment.BottomCenter).fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
            LTab.entries.forEach { tab ->
                val active = tab == selected
                val tint by animateColorAsState(if (active) CS.Lime else CS.Cream, label = "lt")
                Column(
                    Modifier.weight(1f).clickable(remember { MutableInteractionSource() }, indication = null, role = Role.Tab) { onSelect(tab) }.padding(bottom = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    if (tab == LTab.List) {
                        Box(Modifier.size(60.dp).background(CS.Night, CircleShape).padding(4.dp).background(CS.Lime, CircleShape), contentAlignment = Alignment.Center) {
                            Icon(tab.icon, null, tint = CS.Ink, modifier = Modifier.size(28.dp))
                        }
                    } else Box(Modifier.size(width = 44.dp, height = 34.dp).background(if (active) CS.LimeDeep else CS.Card, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                        Icon(tab.icon, null, tint = tint, modifier = Modifier.size(23.dp))
                        if (tab == LTab.Requests && pending > 0) Text(
                            "$pending", color = CS.Ink, fontSize = 10.sp, fontWeight = FontWeight.Bold,
                            modifier = Modifier.align(Alignment.TopEnd).background(CS.Coral, CircleShape).padding(horizontal = 5.dp),
                        )
                    }
                    Spacer(Modifier.height(5.dp))
                    Text(tab.label, color = tint, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

@Composable
private fun OverviewScreen(state: AppState, onSwitch: () -> Unit, onRequest: (Int) -> Unit, onAllRequests: () -> Unit, onWithdraw: () -> Unit, onVerify: () -> Unit) {
    val d = state.landlord
    val let = d.listings.sumOf { it.total - it.roomsFree }
    val total = d.listings.sumOf { it.total }
    Column(Modifier.fillMaxSize().background(CS.Night).statusBarsPadding().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
        Spacer(Modifier.height(14.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Landlord mode", color = CS.VioletSoft, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                Text("Hi, ${state.firstName}", color = CS.Cream, fontSize = 24.sp, fontWeight = FontWeight.SemiBold)
            }
            Row(
                Modifier.height(38.dp).clip(CircleShape).background(CS.Card).border(1.dp, CS.Line, CircleShape).clickable(onClick = onSwitch).padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Rounded.SwapHoriz, null, tint = CS.Lime, modifier = Modifier.size(18.dp))
                Text(" Switch to student", color = CS.Cream, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            }
        }
        Spacer(Modifier.height(14.dp))
        Column(Modifier.fillMaxWidth().background(CS.LimeDeep, RoundedCornerShape(24.dp)).border(1.dp, CS.Lime.copy(alpha = 0.35f), RoundedCornerShape(24.dp)).padding(16.dp)) {
            Text("Available to withdraw", color = CS.Soft, fontSize = 12.sp)
            Text("KES ${kes(d.balance)}", color = CS.Lime, fontSize = 30.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(10.dp))
            PillButton("Withdraw to M-Pesa", icon = Icons.Rounded.PhoneAndroid, bg = CS.MpesaGreen, fg = Color.White, onClick = onWithdraw)
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Tile("$let/$total", "Rooms let", CS.Lime, Modifier.weight(1f))
            Tile("${d.pending()}", "Requests", CS.VioletSoft, Modifier.weight(1f))
            Tile("${d.listings.sumOf { it.views }}", "Views", CS.CoralSoft, Modifier.weight(1f))
        }
        Row(Modifier.padding(top = 18.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("New requests", color = CS.Cream, fontSize = 16.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
            Text("See all", color = CS.Lime, fontSize = 13.sp, modifier = Modifier.clickable(onClick = onAllRequests))
        }
        val pending = d.requests.filter { it.status == RequestStatus.Pending }.take(3)
        if (pending.isEmpty()) Text("You're all caught up.", color = CS.Soft, fontSize = 13.sp, modifier = Modifier.padding(vertical = 10.dp))
        pending.forEach { RequestRow(it) { onRequest(it.id) }; Spacer(Modifier.height(8.dp)) }
        val missing = d.verification.count { !it }
        Row(
            Modifier.fillMaxWidth().padding(top = 6.dp).clip(RoundedCornerShape(16.dp)).background(if (missing == 0) CS.Sky.copy(alpha = 0.12f) else CS.Sun.copy(alpha = 0.12f))
                .clickable(onClick = onVerify).padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Rounded.Verified, null, tint = if (missing == 0) CS.Sky else CS.Sun, modifier = Modifier.size(18.dp))
            Text(
                if (missing == 0) "  Verified landlord · ID and title deed checked" else "  $missing verification step left. Verified landlords get more bookings.",
                color = if (missing == 0) CS.Sky else CS.Sun, fontSize = 12.sp, modifier = Modifier.weight(1f),
            )
            if (missing > 0) Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = CS.Sun)
        }
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun Tile(value: String, label: String, color: Color, modifier: Modifier) {
    Column(modifier.background(CS.Card, RoundedCornerShape(18.dp)).border(1.dp, CS.Line, RoundedCornerShape(18.dp)).padding(vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = color, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
        Text(label, color = CS.Soft, fontSize = 11.sp)
    }
}

@Composable
internal fun RequestRow(r: TenantRequest, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(CS.Card).border(1.dp, CS.Line, RoundedCornerShape(18.dp)).clickable(onClick = onClick).padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Avatar(r.initials, r.color, size = 42)
        Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
            Text(r.student, color = CS.Cream, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Text("${r.property} · ${if (r.viewing) "Viewing ${r.when_}" else "Booking ${r.when_.removePrefix("From ")}"}", color = CS.Soft, fontSize = 11.sp, maxLines = 1)
        }
        when (r.status) {
            RequestStatus.Pending -> Text(if (r.viewing) "Viewing" else "Booking", color = if (r.viewing) CS.VioletSoft else CS.Lime, fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.background((if (r.viewing) CS.VioletSoft else CS.Lime).copy(alpha = 0.15f), CircleShape).padding(horizontal = 9.dp, vertical = 4.dp))
            RequestStatus.Accepted -> Text("Accepted", color = CS.Mint, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            RequestStatus.Declined -> Text("Declined", color = CS.Muted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        }
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = CS.Muted)
    }
}

@Composable
private fun RequestsScreen(state: AppState, onRequest: (Int) -> Unit, onChat: (Int) -> Unit) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val d = state.landlord
    Column(Modifier.fillMaxSize().background(CS.Night).statusBarsPadding()) {
        Text("Requests", color = CS.Cream, fontSize = 26.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = 18.dp, top = 14.dp))
        Row(Modifier.padding(16.dp).fillMaxWidth().background(CS.Card, CircleShape).padding(4.dp)) {
            listOf("Bookings & viewings (${d.pending()})", "Chats").forEachIndexed { i, t ->
                Text(
                    t, color = if (tab == i) CS.Ink else CS.Soft, fontSize = 13.sp, fontWeight = FontWeight.Medium,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    modifier = Modifier.weight(1f).clip(CircleShape).background(if (tab == i) CS.Lime else CS.Card).clickable { tab = i }.padding(vertical = 10.dp),
                )
            }
        }
        LazyColumn(contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (tab == 0) items(d.requests.sortedBy { it.status.ordinal }, key = { it.id }) { r -> RequestRow(r) { onRequest(r.id) } }
            else {
                item { Text("Enquiries and current tenants", color = CS.Soft, fontSize = 12.sp, modifier = Modifier.padding(bottom = 4.dp)) }
                items(d.landlordChats, key = { it.id }) { t ->
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(CS.Card).border(1.dp, if (t.unread > 0) CS.Lime.copy(alpha = 0.4f) else CS.Line, RoundedCornerShape(18.dp))
                            .clickable { onChat(t.id) }.padding(11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Avatar(t.initials, t.color, size = 42)
                        Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
                            Text(t.name, color = CS.Cream, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            Text(t.about, color = if (t.about.startsWith("Tenant")) CS.Mint else CS.VioletSoft, fontSize = 11.sp)
                            Text(t.messages.lastOrNull()?.text ?: "", color = CS.Soft, fontSize = 12.sp, maxLines = 1)
                        }
                        if (t.unread > 0) Text("${t.unread}", color = CS.Ink, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.background(CS.Lime, CircleShape).padding(horizontal = 7.dp, vertical = 1.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun RequestDetail(r: TenantRequest, onBack: () -> Unit, onChat: () -> Unit, toast: (String) -> Unit) {
    Column(Modifier.fillMaxSize().background(CS.Night).statusBarsPadding().navigationBarsPadding()) {
        BackHeader(if (r.viewing) "Viewing request" else "Booking request", onBack)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Avatar(r.initials, r.color, size = 60)
                Column(Modifier.padding(start = 14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(r.student, color = CS.Cream, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                        Icon(Icons.Rounded.Verified, "Verified phone", tint = CS.Sky, modifier = Modifier.padding(start = 5.dp).size(17.dp))
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.School, null, tint = CS.Soft, modifier = Modifier.size(13.dp))
                        Text(" ${r.course}", color = CS.Soft, fontSize = 12.sp)
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            Column(Modifier.fillMaxWidth().background(CS.Card, RoundedCornerShape(20.dp)).border(1.dp, CS.Line, RoundedCornerShape(20.dp)).padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Detail(Icons.Rounded.Apartment, "Property", r.property)
                Detail(if (r.viewing) Icons.Rounded.Visibility else Icons.Rounded.Key, "Type", if (r.viewing) "Viewing (KES 500 paid)" else "Booking · ${r.months} months")
                Detail(Icons.Rounded.CalendarMonth, if (r.viewing) "Time" else "Move in", r.when_.removePrefix("From "))
            }
            Spacer(Modifier.height(12.dp))
            Text("Message", color = CS.Soft, fontSize = 12.sp)
            Text("“${r.message}”", color = CS.Cream, fontSize = 14.sp, lineHeight = 20.sp, modifier = Modifier.padding(top = 4.dp).fillMaxWidth().background(CS.Card, RoundedCornerShape(16.dp)).padding(12.dp))
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth().clip(CircleShape).border(1.dp, CS.Line, CircleShape).clickable(onClick = onChat).padding(12.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.AutoMirrored.Rounded.Chat, null, tint = CS.VioletSoft, modifier = Modifier.size(17.dp))
                Text("  Message ${r.student.substringBefore(' ')}", color = CS.Cream, fontSize = 14.sp)
            }
        }
        Box(Modifier.padding(16.dp)) {
            when (r.status) {
                RequestStatus.Pending -> Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PillButton("Decline", Modifier.weight(1f), bg = CS.Card, fg = CS.Coral) { r.status = RequestStatus.Declined; com.campusstay.newcampusstay.data.Cloud.setRequestStatus(r); toast("Declined. ${r.student.substringBefore(' ')} has been told.") }
                    PillButton("Accept", Modifier.weight(1f)) { r.status = RequestStatus.Accepted; com.campusstay.newcampusstay.data.Cloud.setRequestStatus(r); toast("Accepted. ${r.student.substringBefore(' ')} has been told.") }
                }
                RequestStatus.Accepted -> Text("You accepted this request.", color = CS.Mint, fontSize = 14.sp, modifier = Modifier.fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                RequestStatus.Declined -> Text("You declined this request.", color = CS.Muted, fontSize = 14.sp, modifier = Modifier.fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            }
        }
    }
}

@Composable
private fun Detail(icon: ImageVector, label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = CS.Lime, modifier = Modifier.size(17.dp))
        Text("  $label", color = CS.Soft, fontSize = 13.sp, modifier = Modifier.weight(1f))
        Text(value, color = CS.Cream, fontSize = 13.sp, fontWeight = FontWeight.Medium)
    }
}
