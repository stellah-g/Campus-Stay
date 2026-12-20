package com.campusstay.newcampusstay.ui.home

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.campusstay.newcampusstay.data.Category
import com.campusstay.newcampusstay.data.SampleData
import com.campusstay.newcampusstay.data.homeCategories
import com.campusstay.newcampusstay.ui.components.PulsingDot
import com.campusstay.newcampusstay.ui.components.RoomPhoto
import com.campusstay.newcampusstay.ui.components.floating
import com.campusstay.newcampusstay.ui.components.glass
import com.campusstay.newcampusstay.ui.theme.CS
import com.campusstay.newcampusstay.ui.theme.CampusStayTheme
import kotlinx.coroutines.launch
import java.time.LocalTime
import kotlin.math.absoluteValue

@Composable
fun HomeScreen(
    userFirstName: String?,
    onSearch: () -> Unit,
    onFilters: () -> Unit,
    onCategory: (Category) -> Unit,
    onChats: () -> Unit,
    onNotifications: () -> Unit,
    onCampus: () -> Unit,
    modifier: Modifier = Modifier,
    savedCount: Int = 0,
    priceDrops: Int = 0,
    onSaved: () -> Unit = {},
) {
    Column(
        modifier
            .fillMaxSize()
            .background(CS.Night)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState()),
    ) {
        TopRow(onChats, onNotifications)
        Column(Modifier.padding(horizontal = 18.dp)) {
            Spacer(Modifier.height(18.dp))
            Greeting(userFirstName)
            Spacer(Modifier.height(14.dp))
            CampusRow(onCampus)
            Spacer(Modifier.height(12.dp))
            SearchRow(onSearch, onFilters)
        }
        Spacer(Modifier.height(16.dp))
        OvalCarousel(onCategory)
        Spacer(Modifier.height(22.dp))
        SavedShortcut(savedCount, priceDrops, onSaved, Modifier.padding(horizontal = 16.dp))
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun TopRow(onChats: () -> Unit, onNotifications: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(28.dp).background(CS.Lime, RoundedCornerShape(9.dp)), contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.School, null, tint = CS.Ink, modifier = Modifier.size(17.dp))
        }
        Spacer(Modifier.width(8.dp))
        Text("campus stay", color = CS.Cream, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.weight(1f))
        GlassIcon(Icons.Rounded.ChatBubbleOutline, "Chats", showDot = true, onClick = onChats)
        Spacer(Modifier.width(8.dp))
        GlassIcon(Icons.Rounded.NotificationsNone, "Notifications", showDot = false, onClick = onNotifications)
    }
}

@Composable
private fun GlassIcon(icon: ImageVector, label: String, showDot: Boolean, onClick: () -> Unit) {
    Box(
        Modifier.size(40.dp).clip(CircleShape).glass(CircleShape).clickable(onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, null, tint = CS.Cream, modifier = Modifier.size(19.dp))
        if (showDot) Box(Modifier.align(Alignment.TopEnd).padding(top = 9.dp, end = 9.dp).size(8.dp).background(CS.Coral, CircleShape))
    }
}

@Composable
private fun Greeting(name: String?) {
    val hour = LocalTime.now().hour
    val greeting = when { hour < 12 -> "Good morning"; hour < 17 -> "Good afternoon"; else -> "Good evening" }
    val wave = rememberInfiniteTransition(label = "wave")
    val angle by wave.animateFloat(
        initialValue = 0f, targetValue = 0f,
        animationSpec = infiniteRepeatable(
            keyframes {
                durationMillis = 2400
                0f at 0; 16f at 240; -8f at 480; 16f at 720; -4f at 960; 12f at 1200; 0f at 1440; 0f at 2400
            },
        ),
        label = "waveAngle",
    )
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            if (name.isNullOrBlank()) greeting else "$greeting, $name",
            color = CS.Cream, style = MaterialTheme.typography.headlineSmall, maxLines = 1,
        )
        Spacer(Modifier.width(6.dp))
        Text("👋", fontSize = 22.sp, modifier = Modifier.graphicsLayer { rotationZ = angle; transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0.7f, 0.8f) })
    }
}

@Composable
private fun CampusRow(onCampus: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Row(Modifier.clip(RoundedCornerShape(10.dp)).clickable(onClick = onCampus).padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.School, null, tint = CS.Lime, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(7.dp))
            Text(SampleData.campus, color = CS.Cream, style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp))
            Icon(Icons.Rounded.ExpandMore, "Change campus", tint = CS.Soft, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.weight(1f))
        PulsingDot()
        Spacer(Modifier.width(5.dp))
        Text("${SampleData.freeNow} free now", color = CS.Soft, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun SearchRow(onSearch: () -> Unit, onFilters: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Row(
            Modifier.weight(1f).height(48.dp).clip(CircleShape).background(CS.Cream).clickable(onClick = onSearch).padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Rounded.Search, null, tint = CS.Ink, modifier = Modifier.size(19.dp))
            Spacer(Modifier.width(9.dp))
            Text("bedsitter under 8k with Wi-Fi", color = CS.InkSoft, style = MaterialTheme.typography.bodyMedium, maxLines = 1)
        }
        Spacer(Modifier.width(8.dp))
        Box(
            Modifier.size(48.dp).clip(CircleShape).background(CS.Lime).clickable(onClick = onFilters).semantics { contentDescription = "Filters" },
            contentAlignment = Alignment.Center,
        ) { Icon(Icons.Rounded.Tune, null, tint = CS.Ink, modifier = Modifier.size(20.dp)) }
    }
}

private fun lerpF(a: Float, b: Float, t: Float) = a + (b - a) * t

@Composable
private fun OvalCarousel(onCategory: (Category) -> Unit) {
    val pager = rememberPagerState(initialPage = 2) { homeCategories.size }
    val scope = rememberCoroutineScope()
    val cardW = 128.dp
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val side: Dp = ((maxWidth - cardW) / 2).coerceAtLeast(0.dp)
        HorizontalPager(
            state = pager,
            contentPadding = PaddingValues(horizontal = side),
            pageSpacing = 12.dp,
            modifier = Modifier.fillMaxWidth().height(232.dp),
        ) { page ->
            val offset = ((pager.currentPage - page) + pager.currentPageOffsetFraction).absoluteValue.coerceIn(0f, 1f)
            val scale = lerpF(1f, 0.86f, offset)
            OvalCard(
                category = homeCategories[page],
                selected = page == pager.currentPage,
                floatDelay = page * 700,
                modifier = Modifier.graphicsLayer { scaleX = scale; scaleY = scale },
                onClick = {
                    if (page == pager.currentPage) onCategory(homeCategories[page])
                    else scope.launch { pager.animateScrollToPage(page) }
                },
            )
        }
    }
    Spacer(Modifier.height(8.dp))
    Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp), verticalAlignment = Alignment.CenterVertically) {
        RoundArrow(Icons.AutoMirrored.Rounded.ArrowBack, "Previous", lime = false) {
            scope.launch { pager.animateScrollToPage((pager.currentPage - 1 + homeCategories.size) % homeCategories.size) }
        }
        Spacer(Modifier.weight(1f))
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
            repeat(homeCategories.size) { i ->
                val w by animateDpAsState(if (i == pager.currentPage) 18.dp else 6.dp, label = "dot")
                Box(Modifier.size(width = w, height = 6.dp).background(if (i == pager.currentPage) CS.Lime else CS.GlassEdge, CircleShape))
            }
        }
        Spacer(Modifier.weight(1f))
        RoundArrow(Icons.AutoMirrored.Rounded.ArrowForward, "Next", lime = true) {
            scope.launch { pager.animateScrollToPage((pager.currentPage + 1) % homeCategories.size) }
        }
    }
}

@Composable
private fun RoundArrow(icon: ImageVector, label: String, lime: Boolean, onClick: () -> Unit) {
    val base = Modifier.size(44.dp).clip(CircleShape)
    Box(
        (if (lime) base.background(CS.Lime) else base.glass(CircleShape)).clickable(onClick = onClick).semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) { Icon(icon, null, tint = if (lime) CS.Ink else CS.Cream, modifier = Modifier.size(20.dp)) }
}

@Composable
private fun OvalCard(category: Category, selected: Boolean, floatDelay: Int, modifier: Modifier, onClick: () -> Unit) {
    val pill = RoundedCornerShape(percent = 50)
    Box(
        modifier
            .size(width = 128.dp, height = 214.dp)
            .floating(delayMs = floatDelay)
            .clip(pill)
            .background(CS.Glass)
            .border(if (selected) 1.5.dp else 1.dp, if (selected) CS.Lime else CS.GlassEdge, pill)
            .clickable(onClick = onClick)
            .padding(6.dp)
            .semantics { contentDescription = "${category.title}, ${category.subtitle}, ${category.count} rooms" },
    ) {
        Box(Modifier.fillMaxSize().clip(pill)) {
            RoomPhoto(category.photo, null, Modifier.fillMaxSize())
            Box(
                Modifier.align(Alignment.TopCenter).padding(top = 14.dp).size(36.dp).background(CS.Night, CircleShape),
                contentAlignment = Alignment.Center,
            ) { Icon(category.icon, null, tint = category.accent, modifier = Modifier.size(18.dp)) }
            Text(
                category.count.toString(), color = CS.Ink, fontSize = 11.sp, fontWeight = FontWeight.Medium,
                modifier = Modifier.align(Alignment.TopEnd).padding(top = 58.dp, end = 8.dp).background(CS.Cream, CircleShape).padding(horizontal = 7.dp, vertical = 2.dp),
            )
            Column(
                Modifier.align(Alignment.BottomCenter).padding(start = 6.dp, end = 6.dp, bottom = 8.dp).fillMaxWidth()
                    .background(CS.Night, pill).padding(vertical = 9.dp, horizontal = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(category.title, color = CS.Cream, fontSize = 13.sp, fontWeight = FontWeight.Medium, maxLines = 1, textAlign = TextAlign.Center)
                Text(category.subtitle, color = category.accent, fontSize = 11.sp, maxLines = 1, textAlign = TextAlign.Center)
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 760)
@Composable
private fun HomePreview() {
    CampusStayTheme {
        HomeScreen("Reagan", {}, {}, {}, {}, {}, {})
    }
}
