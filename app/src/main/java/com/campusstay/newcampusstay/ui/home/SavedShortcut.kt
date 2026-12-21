package com.campusstay.newcampusstay.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.campusstay.newcampusstay.ui.components.glass
import com.campusstay.newcampusstay.ui.theme.CS

/** Glass "Saved" button under the Home carousel. Opens the Saved page. */
@Composable
fun SavedShortcut(count: Int, priceDrops: Int, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(28.dp)
    Row(
        modifier.fillMaxWidth().clip(shape).glass(shape).clickable(onClick = onClick).padding(horizontal = 14.dp, vertical = 12.dp)
            .semantics { contentDescription = "Saved, $count rooms. Opens your saved rooms" },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box {
            Box(Modifier.size(52.dp).background(CS.Coral, CircleShape), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.FavoriteBorder, null, tint = CS.Ink, modifier = Modifier.size(26.dp))
            }
            if (count > 0) Box(
                Modifier.align(Alignment.TopEnd).sizeIn(minWidth = 21.dp, minHeight = 21.dp).background(CS.Lime, CircleShape).border(2.dp, CS.Night, CircleShape).padding(horizontal = 5.dp),
                contentAlignment = Alignment.Center,
            ) { Text("$count", color = CS.Ink, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) }
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text("Saved", color = CS.Cream, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            Text(
                buildAnnotatedString {
                    append(if (count == 0) "Tap ♡ on a room to keep it here" else "$count rooms")
                    if (count > 0 && priceDrops > 0) {
                        append(" · ")
                        withStyle(SpanStyle(color = CS.Mint)) { append(if (priceDrops == 1) "1 price drop" else "$priceDrops price drops") }
                    }
                },
                color = CS.Soft, fontSize = 12.sp,
            )
        }
        Box(Modifier.size(36.dp).background(CS.Raised, CircleShape), contentAlignment = Alignment.Center) {
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = CS.Lime)
        }
    }
}

/** Glass "Chats" button under Saved. Shows only how many messages are new; opens the chat list. */
@Composable
fun ChatsShortcut(newCount: Int, signedIn: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(28.dp)
    // Only show a line when there is something new; otherwise just "Chats".
    val hasNew = signedIn && newCount > 0
    val line = if (hasNew) "$newCount NEW" else ""
    Row(
        modifier.fillMaxWidth().clip(shape).glass(shape).clickable(onClick = onClick).padding(horizontal = 14.dp, vertical = 12.dp)
            .semantics { contentDescription = if (hasNew) "Chats, $newCount new messages. Opens your chats" else "Chats. Opens your chats" },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box {
            Box(Modifier.size(52.dp).background(CS.Sky, CircleShape), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.ChatBubbleOutline, null, tint = CS.Ink, modifier = Modifier.size(24.dp))
            }
            if (hasNew) Box(
                Modifier.align(Alignment.TopEnd).sizeIn(minWidth = 21.dp, minHeight = 21.dp).background(CS.Lime, CircleShape).border(2.dp, CS.Night, CircleShape).padding(horizontal = 5.dp),
                contentAlignment = Alignment.Center,
            ) { Text("$newCount", color = CS.Ink, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) }
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text("Chats", color = CS.Cream, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            if (hasNew) Text(line, color = CS.Mint, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
        Box(Modifier.size(36.dp).background(CS.Raised, CircleShape), contentAlignment = Alignment.Center) {
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = CS.Lime)
        }
    }
}
