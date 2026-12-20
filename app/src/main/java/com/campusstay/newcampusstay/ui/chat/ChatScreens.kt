package com.campusstay.newcampusstay.ui.chat

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.campusstay.newcampusstay.data.AppState
import com.campusstay.newcampusstay.data.ChatMessage
import com.campusstay.newcampusstay.data.ChatThread
import com.campusstay.newcampusstay.data.autoReply
import com.campusstay.newcampusstay.ui.components.Avatar
import com.campusstay.newcampusstay.ui.components.BackHeader
import com.campusstay.newcampusstay.ui.components.PillButton
import com.campusstay.newcampusstay.ui.theme.CS
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun ChatsInbox(state: AppState, onBack: () -> Unit, onOpen: (Int) -> Unit) {
    Column(Modifier.fillMaxSize().background(CS.Night).statusBarsPadding()) {
        BackHeader("Chats", onBack, subtitle = "Your number stays private until you book")
        LazyColumn(contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(state.chats, key = { it.id }) { t ->
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(CS.Card).border(1.dp, if (t.unread > 0) CS.Lime.copy(alpha = 0.4f) else CS.Line, RoundedCornerShape(20.dp))
                        .clickable { onOpen(t.id) }.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Avatar(t.initials, t.color, online = t.id == 0)
                    Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                        Text(t.name, color = CS.Cream, fontSize = 15.sp, fontWeight = if (t.unread > 0) FontWeight.SemiBold else FontWeight.Medium)
                        Text(t.about, color = CS.Lime, fontSize = 11.sp)
                        Text(t.messages.lastOrNull()?.text ?: "", color = if (t.unread > 0) CS.Cream else CS.Soft, fontSize = 12.sp, maxLines = 1)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(t.time, color = CS.Muted, fontSize = 11.sp)
                        if (t.unread > 0) Text("${t.unread}", color = CS.Ink, fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(top = 4.dp).background(CS.Lime, CircleShape).padding(horizontal = 7.dp, vertical = 1.dp))
                    }
                }
            }
        }
    }
}

private val quickReplies = listOf("Is it still available?", "Can I come for a viewing?", "Are bills included?", "Is the price negotiable?")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatThreadScreen(
    thread: ChatThread,
    onBack: () -> Unit,
    startCall: Boolean = false,
    replies: List<String> = quickReplies,
    reply: (String) -> String = ::autoReply,
) {
    var text by remember { mutableStateOf("") }
    var typing by remember { mutableStateOf(false) }
    var callSheet by remember { mutableStateOf(startCall) }
    var calling by remember { mutableStateOf(false) }
    val list = rememberLazyListState()
    val scope = rememberCoroutineScope()

    LaunchedEffect(thread.id) { thread.unread = 0; com.campusstay.newcampusstay.data.Cloud.watchMessages(thread) }
    LaunchedEffect(thread.messages.size, typing) { if (thread.messages.isNotEmpty()) list.animateScrollToItem((thread.messages.size + (if (typing) 1 else 0) - 1).coerceAtLeast(0)) }

    fun send(msg: String) {
        if (msg.isBlank()) return
        if (thread.cloudId != null) { com.campusstay.newcampusstay.data.Cloud.sendMessage(thread, msg.trim()); text = ""; return }
        thread.messages.add(ChatMessage(true, msg.trim())); text = ""
        scope.launch { delay(500); typing = true; delay(1300); typing = false; thread.messages.add(ChatMessage(false, reply(msg))) }
    }

    Column(Modifier.fillMaxSize().background(CS.Night).statusBarsPadding().navigationBarsPadding().imePadding()) {
        BackHeader(thread.name, onBack, subtitle = thread.about) {
            Box(
                Modifier.size(40.dp).clip(CircleShape).background(CS.Lime).clickable { callSheet = true }.semantics { contentDescription = "Call privately" },
                contentAlignment = Alignment.Center,
            ) { Icon(Icons.Rounded.Phone, null, tint = CS.Ink, modifier = Modifier.size(19.dp)) }
        }
        Row(
            Modifier.padding(horizontal = 14.dp).fillMaxWidth().background(CS.Card, RoundedCornerShape(12.dp)).padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Rounded.Lock, null, tint = CS.Mint, modifier = Modifier.size(13.dp))
            Text("  Chats stay in Campus Stay. Never pay outside the app.", color = CS.Soft, fontSize = 11.sp)
        }
        LazyColumn(Modifier.weight(1f).fillMaxWidth(), state = list, contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            itemsIndexed(thread.messages) { _, m -> Bubble(m) }
            if (typing) item { Typing() }
        }
        Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 14.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            replies.forEach { q ->
                Text(q, color = CS.Cream, fontSize = 12.sp, modifier = Modifier.clip(CircleShape).border(1.dp, CS.Lime.copy(alpha = 0.5f), CircleShape).clickable { send(q) }.padding(horizontal = 12.dp, vertical = 7.dp))
            }
        }
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f).height(48.dp).background(CS.Cream, CircleShape).padding(horizontal = 18.dp), contentAlignment = Alignment.CenterStart) {
                if (text.isEmpty()) Text("Message ${thread.name.substringBefore(' ')}…", color = CS.InkSoft, fontSize = 14.sp)
                BasicTextField(text, { text = it }, singleLine = true, textStyle = TextStyle(color = CS.Ink, fontSize = 14.sp), cursorBrush = SolidColor(CS.Ink), modifier = Modifier.fillMaxWidth())
            }
            Spacer(Modifier.width(8.dp))
            Box(Modifier.size(48.dp).clip(CircleShape).background(CS.Lime).clickable { send(text) }.semantics { contentDescription = "Send" }, contentAlignment = Alignment.Center) {
                Icon(Icons.AutoMirrored.Rounded.Send, null, tint = CS.Ink, modifier = Modifier.size(20.dp))
            }
        }
    }

    if (callSheet) ModalBottomSheet(onDismissRequest = { callSheet = false }, containerColor = CS.Card) {
        PrivateCallSheet(thread.name) { callSheet = false; calling = true }
    }
    if (calling) CallingOverlay(thread) { calling = false }
}

@Composable
private fun Bubble(m: ChatMessage) {
    Box(Modifier.fillMaxWidth(), contentAlignment = if (m.fromMe) Alignment.CenterEnd else Alignment.CenterStart) {
        Text(
            m.text, color = if (m.fromMe) CS.Ink else CS.Cream, fontSize = 14.sp, lineHeight = 19.sp,
            modifier = Modifier.widthIn(max = 280.dp)
                .background(if (m.fromMe) CS.Lime else CS.Card, RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = if (m.fromMe) 18.dp else 4.dp, bottomEnd = if (m.fromMe) 4.dp else 18.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp),
        )
    }
}

@Composable
private fun Typing() {
    val t = rememberInfiniteTransition(label = "typing")
    Row(Modifier.background(CS.Card, RoundedCornerShape(18.dp)).padding(horizontal = 14.dp, vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        repeat(3) { i ->
            val a by t.animateFloat(0.3f, 1f, infiniteRepeatable(tween(500, delayMillis = i * 150), RepeatMode.Reverse), label = "d$i")
            Box(Modifier.size(7.dp).graphicsLayer { alpha = a }.background(CS.Soft, CircleShape))
        }
    }
}

@Composable
fun PrivateCallSheet(name: String, onCall: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, bottom = 28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(64.dp).background(CS.LimeDeep, CircleShape), contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Shield, null, tint = CS.Lime, modifier = Modifier.size(30.dp)) }
        Spacer(Modifier.height(12.dp))
        Text("Call $name privately", color = CS.Cream, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
        Text("The call goes through a Campus Stay number, so neither of you sees the other's real number. Real numbers are shared after you book.",
            color = CS.Soft, fontSize = 13.sp, lineHeight = 19.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center, modifier = Modifier.padding(vertical = 10.dp))
        PillButton("Call via Campus Stay", icon = Icons.Rounded.Phone, onClick = onCall)
        Text("Standard call rates apply", color = CS.Muted, fontSize = 11.sp, modifier = Modifier.padding(top = 8.dp))
    }
}

@Composable
fun CallingOverlay(thread: ChatThread, onEnd: () -> Unit) {
    var seconds by remember { mutableIntStateOf(-1) }
    LaunchedEffect(Unit) { delay(2200); seconds = 0; while (true) { delay(1000); seconds++ } }
    val pulse = rememberInfiniteTransition(label = "ring").animateFloat(1f, 1.5f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "ringS")
    Dialog(onDismissRequest = onEnd, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(Modifier.fillMaxSize().background(CS.Night).padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.weight(1f))
            Box(contentAlignment = Alignment.Center) {
                Box(Modifier.size(110.dp).graphicsLayer { scaleX = pulse.value; scaleY = pulse.value; alpha = 0.25f }.background(thread.color, CircleShape))
                Avatar(thread.initials, thread.color, size = 110)
            }
            Spacer(Modifier.height(24.dp))
            Text(thread.name, color = CS.Cream, fontSize = 24.sp, fontWeight = FontWeight.SemiBold)
            Text(if (seconds < 0) "Connecting via Campus Stay…" else "%d:%02d".format(seconds / 60, seconds % 60), color = CS.Soft, fontSize = 14.sp, modifier = Modifier.padding(top = 6.dp))
            Row(Modifier.padding(top = 14.dp).background(CS.Card, CircleShape).padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Lock, null, tint = CS.Mint, modifier = Modifier.size(13.dp))
                Text("  Numbers hidden on both sides", color = CS.Soft, fontSize = 12.sp)
            }
            Spacer(Modifier.weight(1.4f))
            Box(Modifier.size(72.dp).clip(CircleShape).background(CS.Coral).clickable(onClick = onEnd).semantics { contentDescription = "End call" }, contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.CallEnd, null, tint = CS.Cream, modifier = Modifier.size(32.dp))
            }
            Text("Demo call: real calling connects in the full version", color = CS.Muted, fontSize = 11.sp, modifier = Modifier.padding(top = 14.dp))
        }
    }
}
