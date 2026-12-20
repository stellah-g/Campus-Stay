package com.campusstay.newcampusstay.ui.landlord

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Panorama
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.campusstay.newcampusstay.data.Amenity
import com.campusstay.newcampusstay.data.LandlordData
import com.campusstay.newcampusstay.data.Listing
import com.campusstay.newcampusstay.data.ListingStatus
import com.campusstay.newcampusstay.data.Payout
import com.campusstay.newcampusstay.data.Photos
import com.campusstay.newcampusstay.data.RoomType
import com.campusstay.newcampusstay.ui.components.BackHeader
import com.campusstay.newcampusstay.ui.components.IconTile
import com.campusstay.newcampusstay.ui.components.PillButton
import com.campusstay.newcampusstay.ui.components.RoomPhoto
import com.campusstay.newcampusstay.ui.components.icon
import com.campusstay.newcampusstay.ui.components.kes
import com.campusstay.newcampusstay.ui.theme.CS

// ---------- Listings ----------

@Composable
fun ListingsScreen(d: LandlordData, onAdd: () -> Unit, toast: (String) -> Unit) {
    LazyColumn(
        Modifier.fillMaxSize().background(CS.Night).statusBarsPadding(),
        contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Listings", color = CS.Cream, fontSize = 26.sp, fontWeight = FontWeight.SemiBold)
                    Text("${d.listings.size} properties", color = CS.Soft, fontSize = 12.sp)
                }
                Text("+ Add", color = CS.Ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.clip(CircleShape).background(CS.Lime).clickable(onClick = onAdd).padding(horizontal = 14.dp, vertical = 8.dp))
            }
        }
        items(d.listings, key = { it.id }) { l -> ListingCard(l, toast) }
        item {
            Column(Modifier.fillMaxWidth().background(CS.Card, RoundedCornerShape(20.dp)).border(1.dp, CS.Line, RoundedCornerShape(20.dp)).padding(14.dp)) {
                Text("Verification", color = CS.Cream, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                Text("Verified landlords show a blue badge to students.", color = CS.Soft, fontSize = 12.sp, modifier = Modifier.padding(bottom = 8.dp))
                d.verificationNames.forEachIndexed { i, name ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(if (d.verification[i]) Icons.Rounded.CheckCircle else Icons.Rounded.Upload, null, tint = if (d.verification[i]) CS.Mint else CS.Sun, modifier = Modifier.size(20.dp))
                        Text("  $name", color = CS.Cream, fontSize = 14.sp, modifier = Modifier.weight(1f))
                        if (d.verification[i]) Text("Checked", color = CS.Mint, fontSize = 12.sp)
                        else Text("Upload", color = CS.Ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.clip(CircleShape).background(CS.Sun).clickable { d.verification[i] = true; toast("$name uploaded. We'll check it soon.") }.padding(horizontal = 12.dp, vertical = 5.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun ListingCard(l: Listing, toast: (String) -> Unit) {
    val color = when (l.status) { ListingStatus.Live -> CS.Mint; ListingStatus.Review -> CS.Sun; ListingStatus.Paused -> CS.Muted }
    Column(Modifier.fillMaxWidth().background(CS.Card, RoundedCornerShape(22.dp)).border(1.dp, CS.Line, RoundedCornerShape(22.dp)).padding(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            RoomPhoto(l.photo, null, Modifier.size(74.dp).clip(RoundedCornerShape(16.dp)))
            Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                Text(l.status.label.uppercase(), color = color, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp,
                    modifier = Modifier.background(color.copy(alpha = 0.15f), CircleShape).padding(horizontal = 8.dp, vertical = 2.dp))
                Text(l.name, color = CS.Cream, fontSize = 15.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(top = 4.dp))
                Text("${l.type.label} · KES ${kes(l.rent)}/mo", color = CS.Soft, fontSize = 12.sp)
            }
        }
        Row(Modifier.padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Visibility, null, tint = CS.Soft, modifier = Modifier.size(14.dp))
            Text(" ${l.views} views", color = CS.Soft, fontSize = 12.sp, modifier = Modifier.weight(1f))
            Text("Rooms free", color = CS.Soft, fontSize = 12.sp)
            Stepper(l.roomsFree, 0, l.total) { l.roomsFree = it; com.campusstay.newcampusstay.data.Cloud.updateListing(l) }
        }
        if (l.status != ListingStatus.Review) Row(Modifier.padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Show to students", color = CS.Cream, fontSize = 13.sp, modifier = Modifier.weight(1f))
            Switch(
                l.status == ListingStatus.Live, { on -> l.status = if (on) ListingStatus.Live else ListingStatus.Paused; com.campusstay.newcampusstay.data.Cloud.updateListing(l); toast(if (on) "${l.name} is live" else "${l.name} is hidden from students") },
                colors = SwitchDefaults.colors(checkedThumbColor = CS.Ink, checkedTrackColor = CS.Lime, uncheckedThumbColor = CS.Soft, uncheckedTrackColor = CS.Raised, uncheckedBorderColor = CS.Line),
            )
        } else Text("We're checking the photos and details. This usually takes under 24 hours.", color = CS.Sun, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp))
    }
}

@Composable
private fun Stepper(value: Int, min: Int, max: Int, onChange: (Int) -> Unit) {
    Row(Modifier.padding(start = 8.dp).background(CS.Raised, CircleShape), verticalAlignment = Alignment.CenterVertically) {
        Text("−", color = CS.Cream, fontSize = 16.sp, modifier = Modifier.clip(CircleShape).clickable(enabled = value > min) { onChange(value - 1) }.padding(horizontal = 11.dp, vertical = 3.dp))
        Text("$value", color = CS.Lime, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        Text("+", color = CS.Cream, fontSize = 16.sp, modifier = Modifier.clip(CircleShape).clickable(enabled = value < max) { onChange(value + 1) }.padding(horizontal = 11.dp, vertical = 3.dp))
    }
}

// ---------- List a property (4 steps) ----------

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ListWizard(onClose: () -> Unit, onPublished: (Listing) -> Unit) {
    var step by remember { mutableIntStateOf(0) }
    val photos = remember { mutableStateListOf<String>() }
    var tour by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var area by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(RoomType.Bedsitter) }
    var rooms by remember { mutableIntStateOf(2) }
    var about by remember { mutableStateOf("") }
    var rent by remember { mutableStateOf("") }
    val amenities = remember { mutableStateListOf(Amenity.Water) }
    var error by remember { mutableStateOf<String?>(null) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(10)) { uris -> photos.addAll(uris.map { it.toString() }) }
    val titles = listOf("Photos", "Details", "Price & amenities", "Preview")

    fun next() {
        error = when (step) {
            0 -> if (photos.size < 3) "Add at least 3 photos" else null
            1 -> if (name.isBlank() || area.isBlank()) "Add a name and area" else null
            2 -> if ((rent.toIntOrNull() ?: 0) < 1000) "Enter the monthly rent in KES" else null
            else -> null
        }
        if (error != null) return
        if (step < 3) step++ else onPublished(Listing((1000..9999).random(), name.trim(), type, rent.toInt(), photos.first(), rooms, rooms, ListingStatus.Review, 0, area = area.trim(), amenities = amenities.toList(), photos = photos.toList()))
    }

    Column(Modifier.fillMaxSize().background(CS.Night).statusBarsPadding().navigationBarsPadding()) {
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(38.dp).clip(CircleShape).background(CS.Card).clickable { if (step == 0) onClose() else { step--; error = null } }, contentAlignment = Alignment.Center) {
                Icon(if (step == 0) Icons.Rounded.Close else Icons.AutoMirrored.Rounded.ArrowBack, if (step == 0) "Close" else "Back", tint = CS.Cream, modifier = Modifier.size(18.dp))
            }
            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                Text("List a property", color = CS.Cream, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                Text("Step ${step + 1} of 4 · ${titles[step]}", color = CS.Soft, fontSize = 12.sp)
            }
        }
        Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            repeat(4) { i -> Box(Modifier.weight(1f).height(5.dp).background(if (i <= step) CS.Lime else CS.Raised, CircleShape)) }
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp)) {
            when (step) {
                0 -> {
                    Text("Add at least 3 clear photos. The first one is the cover.", color = CS.Soft, fontSize = 13.sp)
                    Spacer(Modifier.height(12.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        photos.forEachIndexed { i, p ->
                            Box {
                                RoomPhoto(p, null, Modifier.size(100.dp).clip(RoundedCornerShape(16.dp)))
                                if (i == 0) Row(Modifier.padding(6.dp).background(CS.Lime, CircleShape).padding(horizontal = 6.dp, vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Star, null, tint = CS.Ink, modifier = Modifier.size(11.dp)); Text(" Cover", color = CS.Ink, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                                }
                                Box(Modifier.align(Alignment.TopEnd).padding(5.dp).size(22.dp).clip(CircleShape).background(Color(0xCC0B0C10)).clickable { photos.removeAt(i) }, contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.Close, "Remove photo", tint = CS.Cream, modifier = Modifier.size(13.dp))
                                }
                            }
                        }
                        Column(
                            Modifier.size(100.dp).clip(RoundedCornerShape(16.dp)).border(1.5.dp, CS.Lime.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                                .clickable { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
                        ) {
                            Icon(Icons.Rounded.AddPhotoAlternate, null, tint = CS.Lime, modifier = Modifier.size(26.dp))
                            Text("Add photos", color = CS.Lime, fontSize = 12.sp)
                        }
                    }
                    Text("No photos on this phone? Use sample photos", color = CS.VioletSoft, fontSize = 12.sp, modifier = Modifier.padding(top = 12.dp).clickable { photos.addAll(listOf(Photos.bedsitter, Photos.bright, Photos.shared)) })
                    Spacer(Modifier.height(16.dp))
                    Row(Modifier.fillMaxWidth().background(CS.Card, RoundedCornerShape(18.dp)).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        IconTile(Icons.Rounded.Panorama, CS.Sky)
                        Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                            Text("360° tour", color = CS.Cream, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            Text("Guided 360° capture comes in a later update", color = CS.Soft, fontSize = 11.sp)
                        }
                        Switch(tour, { tour = it }, colors = SwitchDefaults.colors(checkedThumbColor = CS.Ink, checkedTrackColor = CS.Lime, uncheckedThumbColor = CS.Soft, uncheckedTrackColor = CS.Raised, uncheckedBorderColor = CS.Line))
                    }
                }
                1 -> {
                    Field("Property name", name, "e.g. Greenview Annex") { name = it }
                    Field("Area / landmark", area, "e.g. Kesses Rd, near main gate") { area = it }
                    Text("Room type", color = CS.Soft, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp, bottom = 6.dp))
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        RoomType.entries.forEach { t -> Chip(t.label, t == type) { type = t } }
                    }
                    Row(Modifier.padding(top = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("Rooms available", color = CS.Cream, fontSize = 14.sp, modifier = Modifier.weight(1f))
                        Stepper(rooms, 1, 50) { rooms = it }
                    }
                    Spacer(Modifier.height(12.dp))
                    Field("Description (optional)", about, "What's great about it?", single = false) { about = it }
                }
                2 -> {
                    Field("Monthly rent (KES)", rent, "e.g. 6500", keyboard = KeyboardType.Number) { v -> rent = v.filter { it.isDigit() }.take(6) }
                    Text("Students pay the first month plus a deposit of the same amount when they book.", color = CS.Soft, fontSize = 12.sp, modifier = Modifier.padding(bottom = 14.dp))
                    Text("Amenities", color = CS.Soft, fontSize = 12.sp, modifier = Modifier.padding(bottom = 6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Amenity.entries.forEach { a -> Chip(a.label, a in amenities, a.icon()) { if (a in amenities) amenities.remove(a) else amenities.add(a) } }
                    }
                }
                else -> {
                    Text("This is how students will see it", color = CS.Soft, fontSize = 13.sp, modifier = Modifier.padding(bottom = 10.dp))
                    Column(Modifier.fillMaxWidth().background(CS.Card, RoundedCornerShape(22.dp)).border(1.dp, CS.Line, RoundedCornerShape(22.dp))) {
                        RoomPhoto(photos.firstOrNull() ?: Photos.bedsitter, null, Modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)))
                        Column(Modifier.padding(14.dp)) {
                            Text(name, color = CS.Cream, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                            Text("${type.label} · $area", color = CS.Soft, fontSize = 12.sp)
                            Text("KES ${kes(rent.toIntOrNull() ?: 0)}/mo · $rooms rooms · ${photos.size} photos", color = CS.Lime, fontSize = 13.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(top = 4.dp))
                            Text(amenities.joinToString(" · ") { it.label }, color = CS.Soft, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp))
                        }
                    }
                    Row(Modifier.padding(top = 12.dp).fillMaxWidth().background(CS.Sun.copy(alpha = 0.12f), RoundedCornerShape(14.dp)).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.HourglassTop, null, tint = CS.Sun, modifier = Modifier.size(17.dp))
                        Text("  New listings are checked before they go live.", color = CS.Sun, fontSize = 12.sp)
                    }
                }
            }
            if (error != null) Text(error!!, color = CS.Coral, fontSize = 13.sp, modifier = Modifier.padding(top = 12.dp))
        }
        Box(Modifier.padding(16.dp)) { PillButton(if (step < 3) "Continue" else "Publish", icon = Icons.AutoMirrored.Rounded.ArrowForward, onClick = ::next) }
    }
}

@Composable
private fun Field(label: String, value: String, hint: String, single: Boolean = true, keyboard: KeyboardType = KeyboardType.Text, onChange: (String) -> Unit) {
    Text(label, color = CS.Soft, fontSize = 12.sp, modifier = Modifier.padding(bottom = 6.dp))
    Box(
        Modifier.fillMaxWidth().padding(bottom = 12.dp).background(CS.Card, RoundedCornerShape(16.dp))
            .border(1.dp, if (value.isNotEmpty()) CS.Lime.copy(alpha = 0.6f) else CS.Line, RoundedCornerShape(16.dp)).padding(horizontal = 14.dp, vertical = 14.dp),
    ) {
        if (value.isEmpty()) Text(hint, color = CS.Muted, fontSize = 14.sp)
        BasicTextField(value, onChange, singleLine = single, minLines = if (single) 1 else 3, textStyle = TextStyle(color = CS.Cream, fontSize = 14.sp),
            cursorBrush = SolidColor(CS.Lime), keyboardOptions = KeyboardOptions(keyboardType = keyboard), modifier = Modifier.fillMaxWidth())
    }
}

@Composable
private fun Chip(text: String, on: Boolean, icon: androidx.compose.ui.graphics.vector.ImageVector? = null, onClick: () -> Unit) {
    Row(
        Modifier.clip(CircleShape).background(if (on) CS.LimeDeep else CS.Card).border(1.5.dp, if (on) CS.Lime else CS.Line, CircleShape).clickable(onClick = onClick).padding(horizontal = 13.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) Icon(icon, null, tint = if (on) CS.Lime else CS.Soft, modifier = Modifier.padding(end = 6.dp).size(15.dp))
        Text(text, color = if (on) CS.Lime else CS.Cream, fontSize = 13.sp, fontWeight = FontWeight.Medium)
    }
}

// ---------- Payouts ----------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PayoutsScreen(d: LandlordData, toast: (String) -> Unit) {
    var sheet by remember { mutableStateOf(false) }
    LazyColumn(Modifier.fillMaxSize().background(CS.Night).statusBarsPadding(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { Text("Payouts", color = CS.Cream, fontSize = 26.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(bottom = 4.dp)) }
        item {
            Column(Modifier.fillMaxWidth().background(CS.LimeDeep, RoundedCornerShape(24.dp)).border(1.dp, CS.Lime.copy(alpha = 0.35f), RoundedCornerShape(24.dp)).padding(16.dp)) {
                Text("Available to withdraw", color = CS.Soft, fontSize = 12.sp)
                Text("KES ${kes(d.balance)}", color = CS.Lime, fontSize = 30.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(10.dp))
                PillButton("Withdraw to M-Pesa", icon = Icons.Rounded.PhoneAndroid, bg = CS.MpesaGreen, fg = Color.White, enabled = d.balance > 0) { sheet = true }
            }
        }
        item { Text("History", color = CS.Cream, fontSize = 15.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(top = 8.dp)) }
        items(d.payouts) { p -> PayoutRow(p) }
    }
    if (sheet) ModalBottomSheet(onDismissRequest = { sheet = false }, containerColor = CS.Card) {
        var amount by remember { mutableStateOf(d.balance.toString()) }
        val value = amount.toIntOrNull() ?: 0
        val ok = value in 100..d.balance
        Column(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, bottom = 28.dp)) {
            Text("Withdraw to M-Pesa", color = CS.Cream, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
            Text("To +254 7•• ••• 482", color = CS.Soft, fontSize = 13.sp, modifier = Modifier.padding(top = 2.dp, bottom = 14.dp))
            Field("Amount (KES)", amount, "Amount", keyboard = KeyboardType.Number) { v -> amount = v.filter { it.isDigit() }.take(7) }
            if (!ok) Text("Enter between KES 100 and KES ${kes(d.balance)}", color = CS.Coral, fontSize = 12.sp, modifier = Modifier.padding(bottom = 8.dp))
            PillButton("Withdraw KES ${kes(value)}", bg = CS.MpesaGreen, fg = Color.White, enabled = ok) {
                d.balance -= value
                d.payouts.add(0, Payout("Withdrawn to M-Pesa", "Today", value, false))
                sheet = false
                toast("KES ${kes(value)} is on its way to your M-Pesa")
            }
        }
    }
}

@Composable
private fun PayoutRow(p: Payout) {
    Row(Modifier.fillMaxWidth().background(CS.Card, RoundedCornerShape(18.dp)).border(1.dp, CS.Line, RoundedCornerShape(18.dp)).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
        IconTile(if (p.incoming) Icons.AutoMirrored.Rounded.ArrowForward else Icons.Rounded.PhoneAndroid, if (p.incoming) CS.Mint else Color.White, bg = if (p.incoming) CS.Mint.copy(alpha = 0.15f) else CS.MpesaGreen, size = 38)
        Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
            Text(p.title, color = CS.Cream, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            Text(p.date, color = CS.Soft, fontSize = 11.sp)
        }
        Text((if (p.incoming) "+" else "−") + " KES ${kes(p.amount)}", color = if (p.incoming) CS.Mint else CS.Cream, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}
