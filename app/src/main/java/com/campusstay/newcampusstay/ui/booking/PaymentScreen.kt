package com.campusstay.newcampusstay.ui.booking

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.campusstay.newcampusstay.data.BookingDraft
import com.campusstay.newcampusstay.ui.components.BackHeader
import com.campusstay.newcampusstay.ui.components.PillButton
import com.campusstay.newcampusstay.ui.components.kes
import com.campusstay.newcampusstay.ui.theme.CS
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import com.campusstay.newcampusstay.data.Mpesa
import com.campusstay.newcampusstay.data.PhoneRules

private enum class Method(val label: String, val icon: ImageVector, val color: Color) {
    Mpesa("M-Pesa", Icons.Rounded.PhoneAndroid, CS.MpesaGreen),
    Card("Card", Icons.Rounded.CreditCard, CS.Sky),
    Split("Split with roommates", Icons.Rounded.Groups, CS.VioletSoft),
}

private fun newRef() = "CS" + (1..8).map { "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"[Random.nextInt(32)] }.joinToString("")

@Composable
fun PaymentScreen(draft: BookingDraft, onBack: () -> Unit, onPaid: (BookingDraft) -> Unit) {
    var method by rememberSaveable { mutableStateOf(Method.Mpesa) }
    var people by rememberSaveable { mutableIntStateOf(2) }
    var stk by remember { mutableStateOf(false) }
    var cardBusy by remember { mutableStateOf(false) }
    var mpesaPhone by rememberSaveable { mutableStateOf("") }
    var phoneError by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val ctx = LocalContext.current
    // Real M-Pesa when the server address is set and the student is signed in; otherwise the demo.
    val realMpesa = remember { Mpesa.enabled(ctx) }
    val payNow = if (method == Method.Split) (draft.total + people - 1) / people else draft.total

    fun done(receipt: String? = null) = onPaid(draft.copy(method = if (method == Method.Split) "M-Pesa (split ÷$people)" else method.label, ref = receipt ?: newRef(), paid = payNow))

    Column(Modifier.fillMaxSize().background(CS.Night).statusBarsPadding().navigationBarsPadding()) {
        BackHeader("Payment", onBack, subtitle = "Step 2 of 2")
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            Column(Modifier.fillMaxWidth().background(CS.LimeDeep, RoundedCornerShape(22.dp)).border(1.dp, CS.Lime.copy(alpha = 0.35f), RoundedCornerShape(22.dp)).padding(16.dp)) {
                Text(if (draft.viewingFirst) "Viewing · ${draft.viewingSlot}" else "${draft.room.name} · from ${draft.moveIn}", color = CS.Soft, fontSize = 12.sp)
                Text("KES ${kes(payNow)}", color = CS.Lime, fontSize = 30.sp, fontWeight = FontWeight.SemiBold)
                Text(if (method == Method.Split) "Your share of KES ${kes(draft.total)}" else draft.room.name, color = CS.Cream, fontSize = 13.sp)
            }
            Spacer(Modifier.height(18.dp))
            Label("Pay with")
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Method.entries.forEach { m ->
                    val on = m == method
                    Column(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(CS.Card).border(1.5.dp, if (on) CS.Lime else CS.Line, RoundedCornerShape(20.dp))
                            .clickable { method = m }.padding(14.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(40.dp).background(m.color, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                                Icon(m.icon, null, tint = if (m == Method.Mpesa) Color.White else CS.Ink, modifier = Modifier.size(21.dp))
                            }
                            Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                                Text(m.label, color = CS.Cream, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                                Text(
                                    when (m) { Method.Mpesa -> if (realMpesa) "We'll send a prompt to your phone" else "STK push to +254 7•• ••• 482"; Method.Card -> "Visa or Mastercard"; Method.Split -> "Each roommate pays their share by M-Pesa" },
                                    color = CS.Soft, fontSize = 12.sp,
                                )
                            }
                            Icon(if (on) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked, null, tint = if (on) CS.Lime else CS.Muted)
                        }
                        if (on && m == Method.Split) {
                            Spacer(Modifier.height(12.dp))
                            Text("How many of you?", color = CS.Soft, fontSize = 12.sp)
                            Row(Modifier.padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                (2..4).forEach { n ->
                                    Text(
                                        "$n people", color = if (n == people) CS.Ink else CS.Cream, fontSize = 13.sp, fontWeight = FontWeight.Medium,
                                        modifier = Modifier.clip(CircleShape).background(if (n == people) CS.VioletSoft else CS.Raised).clickable { people = n }.padding(horizontal = 12.dp, vertical = 7.dp),
                                    )
                                }
                            }
                            Text("We'll text the others a payment link for KES ${kes(payNow)} each.", color = CS.Soft, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
                        }
                        if (on && realMpesa && (m == Method.Mpesa || m == Method.Split)) {
                            Spacer(Modifier.height(12.dp))
                            Text("M-Pesa number", color = CS.Soft, fontSize = 12.sp)
                            Row(
                                Modifier.padding(top = 6.dp).fillMaxWidth().height(48.dp).background(CS.Night, RoundedCornerShape(14.dp))
                                    .border(1.dp, if (phoneError != null) CS.Coral else CS.Line, RoundedCornerShape(14.dp)).padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text("+254  ", color = CS.Cream, fontSize = 15.sp)
                                Box(Modifier.weight(1f)) {
                                    if (mpesaPhone.isEmpty()) Text("712 345 678", color = CS.Muted, fontSize = 15.sp)
                                    BasicTextField(
                                        mpesaPhone, { v -> mpesaPhone = v.filter { it.isDigit() }.removePrefix("0").take(9); phoneError = null },
                                        singleLine = true, textStyle = TextStyle(color = CS.Cream, fontSize = 15.sp),
                                        cursorBrush = SolidColor(CS.Lime), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }
                            }
                            phoneError?.let { Text(it, color = CS.Coral, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp)) }
                        }
                        if (on && m == Method.Card) Text("You'll enter your card details on the secure payment page.", color = CS.Soft, fontSize = 12.sp, modifier = Modifier.padding(top = 10.dp))
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 4.dp)) {
                Icon(Icons.Rounded.Lock, null, tint = CS.Mint, modifier = Modifier.size(14.dp))
                Text("  Free cancellation within 48 hours. Never pay a landlord outside the app.", color = CS.Soft, fontSize = 12.sp)
            }
            Spacer(Modifier.height(20.dp))
        }
        Box(Modifier.padding(16.dp)) {
            if (cardBusy) Box(Modifier.fillMaxWidth().height(52.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = CS.Lime, modifier = Modifier.size(28.dp)) }
            else PillButton("Pay KES ${kes(payNow)}", bg = if (method == Method.Mpesa || method == Method.Split) CS.MpesaGreen else CS.Lime, fg = if (method == Method.Card) CS.Ink else Color.White) {
                when {
                    method == Method.Card -> { cardBusy = true; scope.launch { delay(1500); cardBusy = false; done() } }
                    realMpesa && !PhoneRules.isValidKenyanMobile(mpesaPhone) -> phoneError = "Enter your Safaricom number, like 712 345 678"
                    else -> stk = true
                }
            }
        }
    }
    if (stk) StkWait(
        payNow, real = realMpesa,
        start = { Mpesa.startPush(ctx, mpesaPhone, payNow, "CS${draft.roomId}", draft.roomId) },
        onCancel = { stk = false }, onSuccess = { receipt -> stk = false; done(receipt) },
    )
}

/** "Check your phone" while the M-Pesa prompt is open. Demo: succeeds after a few seconds. */
@Composable
private fun StkWait(amount: Int, real: Boolean, start: suspend () -> Result<String>, onCancel: () -> Unit, onSuccess: (String?) -> Unit) {
    var seconds by remember { mutableIntStateOf(60) }
    var error by remember { mutableStateOf<String?>(null) }
    var checkoutId by remember { mutableStateOf<String?>(null) }
    if (real) {
        LaunchedEffect(Unit) { start().onSuccess { checkoutId = it }.onFailure { error = it.message ?: "M-Pesa didn't respond. Try again." } }
        checkoutId?.let { id ->
            DisposableEffect(id) {
                val reg = Mpesa.watch(id, onPaid = { onSuccess(it) }, onFailed = { error = it })
                onDispose { reg.remove() }
            }
        }
        LaunchedEffect(error) {
            while (error == null && seconds > 0) { delay(1000); seconds-- }
            if (error == null && seconds == 0) error = "No answer from M-Pesa. If money left your account, it will show in Payments."
        }
    } else LaunchedEffect(Unit) { repeat(60) { delay(1000); seconds--; if (seconds == 55) onSuccess(null) } }
    val pulse by rememberInfiniteTransition(label = "stk").animateFloat(1f, 1.35f, infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Reverse), label = "stkS")
    Dialog(onDismissRequest = {}, properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnClickOutside = false)) {
        Column(Modifier.fillMaxSize().background(CS.Night).padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.weight(1f))
            Box(contentAlignment = Alignment.Center) {
                Box(Modifier.size(110.dp).graphicsLayer { scaleX = pulse; scaleY = pulse; alpha = 0.25f }.background(CS.MpesaGreen, CircleShape))
                Box(Modifier.size(96.dp).background(CS.MpesaGreen, CircleShape), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.PhoneAndroid, null, tint = Color.White, modifier = Modifier.size(44.dp))
                }
            }
            Spacer(Modifier.height(26.dp))
            Text("Check your phone", color = CS.Cream, fontSize = 24.sp, fontWeight = FontWeight.SemiBold)
            Text("Enter your M-Pesa PIN on the prompt to pay KES ${kes(amount)}.", color = CS.Soft, fontSize = 14.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 8.dp))
            Spacer(Modifier.height(18.dp))
            if (error != null) Text(error!!, color = CS.Coral, fontSize = 14.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(horizontal = 12.dp))
            else Row(Modifier.background(CS.Card, CircleShape).padding(horizontal = 14.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(color = CS.Lime, strokeWidth = 2.dp, modifier = Modifier.size(14.dp))
                Text("  Waiting for confirmation · 0:%02d".format(seconds), color = CS.Soft, fontSize = 12.sp)
            }
            Spacer(Modifier.weight(1.3f))
            Text(if (error != null) "Close" else "Cancel", color = CS.Coral, fontSize = 14.sp, fontWeight = FontWeight.Medium, modifier = Modifier.clip(CircleShape).clickable(onClick = onCancel).padding(horizontal = 20.dp, vertical = 10.dp))
            if (!real) Text("Demo: payment confirms automatically", color = CS.Muted, fontSize = 11.sp, modifier = Modifier.padding(top = 6.dp))
        }
    }
}
