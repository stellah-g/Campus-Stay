package com.campusstay.newcampusstay.ui.auth

import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Sms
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.campusstay.newcampusstay.ui.components.BackHeader
import com.campusstay.newcampusstay.ui.components.PillButton
import com.campusstay.newcampusstay.ui.theme.CS
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private fun validPhone(d: String) = com.campusstay.newcampusstay.data.PhoneRules.isValidKenyanMobile(d)

@Composable
fun SignInScreen(reason: String, onBack: () -> Unit, onCodeSent: (String) -> Unit, onQuickSignIn: (String) -> Unit, showFingerprint: Boolean = true) {
    var digits by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var sending by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }

    fun send() {
        if (!validPhone(digits)) { error = "Enter a 9-digit Safaricom or Airtel number, like 712 345 678"; return }
        sending = true
        scope.launch { delay(900); sending = false; onCodeSent(digits) }
    }

    Column(Modifier.fillMaxSize().background(CS.Night).statusBarsPadding().navigationBarsPadding().imePadding()) {
        BackHeader("", onBack)
        Column(Modifier.padding(horizontal = 22.dp).weight(1f)) {
            Box(Modifier.size(56.dp).background(CS.Lime, RoundedCornerShape(18.dp)), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Lock, null, tint = CS.Ink, modifier = Modifier.size(26.dp))
            }
            Spacer(Modifier.height(18.dp))
            Text("Sign in to $reason", color = CS.Cream, fontSize = 26.sp, fontWeight = FontWeight.SemiBold, lineHeight = 31.sp)
            Text("We'll text you a code. Browsing and saving never need an account.", color = CS.Soft, fontSize = 13.sp, lineHeight = 19.sp, modifier = Modifier.padding(top = 6.dp))
            Spacer(Modifier.height(24.dp))
            Text("Phone number", color = CS.Soft, fontSize = 12.sp)
            Spacer(Modifier.height(6.dp))
            Row(
                Modifier.fillMaxWidth().height(56.dp).background(CS.Card, RoundedCornerShape(18.dp))
                    .border(1.5.dp, if (error != null) CS.Coral else if (digits.isNotEmpty()) CS.Lime else CS.Line, RoundedCornerShape(18.dp)).padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("🇰🇪  +254", color = CS.Cream, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                Box(Modifier.padding(horizontal = 12.dp).size(width = 1.dp, height = 24.dp).background(CS.Line))
                Box(Modifier.weight(1f)) {
                    if (digits.isEmpty()) Text("712 345 678", color = CS.Muted, fontSize = 16.sp)
                    BasicTextField(
                        digits, { v -> digits = v.filter { it.isDigit() }.removePrefix("0").take(9); error = null },
                        singleLine = true, textStyle = TextStyle(color = CS.Cream, fontSize = 16.sp, letterSpacing = 1.sp),
                        cursorBrush = SolidColor(CS.Lime), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth().focusRequester(focus).semantics { contentDescription = "Phone number after +254" },
                    )
                }
            }
            if (error != null) Text(error!!, color = CS.Coral, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp))
            Spacer(Modifier.height(16.dp))
            if (sending) Box(Modifier.fillMaxWidth().height(52.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = CS.Lime, strokeWidth = 3.dp, modifier = Modifier.size(28.dp)) }
            else PillButton("Send code", icon = Icons.Rounded.Sms, onClick = ::send)
            Row(Modifier.fillMaxWidth().padding(vertical = 18.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.weight(1f).height(1.dp).background(CS.Line)); Text("  or  ", color = CS.Muted, fontSize = 12.sp); Box(Modifier.weight(1f).height(1.dp).background(CS.Line))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickButton("Google", Modifier.weight(1f), { Text("G", color = Color(0xFF4285F4), fontSize = 18.sp, fontWeight = FontWeight.Bold) }) { onQuickSignIn("Google") }
                if (showFingerprint) QuickButton("Fingerprint", Modifier.weight(1f), { Icon(Icons.Rounded.Fingerprint, null, tint = CS.Lime, modifier = Modifier.size(22.dp)) }) { onQuickSignIn("fingerprint") }
            }
        }
        Text(
            "By continuing you agree to Campus Stay's Terms and Privacy Policy. Your number is never shown to landlords before you book.",
            color = CS.Muted, fontSize = 11.sp, textAlign = TextAlign.Center, lineHeight = 15.sp, modifier = Modifier.fillMaxWidth().padding(22.dp),
        )
    }
}

@Composable
private fun QuickButton(label: String, modifier: Modifier, icon: @Composable () -> Unit, onClick: () -> Unit) {
    Row(
        modifier.height(52.dp).clip(CircleShape).background(CS.Card).border(1.dp, CS.Line, CircleShape).clickable(onClick = onClick),
        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically,
    ) { icon(); Spacer(Modifier.width(8.dp)); Text(label, color = CS.Cream, fontSize = 14.sp, fontWeight = FontWeight.Medium) }
}

@Composable
fun OtpScreen(phoneDigits: String, onBack: () -> Unit, onVerified: () -> Unit, verify: suspend (String) -> Boolean = { it != "0000" }, demo: Boolean = true) {
    var code by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }
    var verifying by remember { mutableStateOf(false) }
    var seconds by remember { mutableIntStateOf(30) }
    val focus = remember { FocusRequester() }
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) { focus.requestFocus() }
    LaunchedEffect(seconds) { if (seconds > 0) { delay(1000); seconds-- } }
    val shake by animateFloatAsState(if (error) 1f else 0f, label = "shake")
    val pretty = phoneDigits.chunked(3).joinToString(" ")

    // Firebase sends 6-digit codes; the offline demo uses 4.
    val codeLength = if (demo) 4 else 6
    fun check(c: String) {
        if (c.length < codeLength) return
        verifying = true
        scope.launch {
            if (demo) delay(700)
            if (verify(c)) onVerified() else { error = true; verifying = false; code = "" }
        }
    }

    Column(Modifier.fillMaxSize().background(CS.Night).statusBarsPadding().navigationBarsPadding().imePadding()) {
        BackHeader("", onBack)
        Column(Modifier.padding(horizontal = 22.dp)) {
            Text(if (demo) "Enter the code" else "Enter the 6-digit code", color = CS.Cream, fontSize = 26.sp, fontWeight = FontWeight.SemiBold)
            Text("Sent by SMS to +254 $pretty", color = CS.Soft, fontSize = 13.sp, modifier = Modifier.padding(top = 6.dp))
            Spacer(Modifier.height(28.dp))
            Box {
                BasicTextField(
                    code, { v -> val d = v.filter { it.isDigit() }.take(codeLength); code = d; error = false; check(d) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    textStyle = TextStyle(color = Color.Transparent), cursorBrush = SolidColor(Color.Transparent),
                    modifier = Modifier.fillMaxWidth().height(64.dp).focusRequester(focus).semantics { contentDescription = "4-digit code" },
                )
                Row(Modifier.fillMaxWidth().graphicsLayer { translationX = if (error) (kotlin.math.sin(shake * 18) * 12f) else 0f }, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    repeat(codeLength) { i ->
                        val ch = code.getOrNull(i)?.toString() ?: ""
                        val active = i == code.length
                        Box(
                            Modifier.weight(1f).height(64.dp).background(CS.Card, RoundedCornerShape(18.dp))
                                .border(2.dp, when { error -> CS.Coral; ch.isNotEmpty() -> CS.Lime; active -> CS.Soft; else -> CS.Line }, RoundedCornerShape(18.dp))
                                .clickable { focus.requestFocus() },
                            contentAlignment = Alignment.Center,
                        ) { Text(ch, color = CS.Cream, fontSize = 26.sp, fontWeight = FontWeight.SemiBold) }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            when {
                verifying -> Row(verticalAlignment = Alignment.CenterVertically) { CircularProgressIndicator(color = CS.Lime, strokeWidth = 2.dp, modifier = Modifier.size(16.dp)); Text("  Checking…", color = CS.Soft, fontSize = 13.sp) }
                error -> Text("That code didn't match. Try again.", color = CS.Coral, fontSize = 13.sp)
                else -> if (demo) Text("Demo: type any 4 digits", color = CS.Muted, fontSize = 12.sp)
            }
            Spacer(Modifier.height(20.dp))
            if (seconds > 0) Text("Resend code in 0:%02d".format(seconds), color = CS.Soft, fontSize = 13.sp)
            else Text("Resend code", color = CS.Lime, fontSize = 13.sp, fontWeight = FontWeight.Medium, modifier = Modifier.clickable { seconds = 30 })
        }
    }
}
