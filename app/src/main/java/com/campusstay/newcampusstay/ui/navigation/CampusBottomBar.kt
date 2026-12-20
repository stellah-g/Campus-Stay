package com.campusstay.newcampusstay.ui.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.HomeWork
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.campusstay.newcampusstay.ui.theme.CS

enum class Tab(val label: String, val icon: ImageVector, val route: String) {
    Home("Home", Icons.Rounded.Home, "home"),
    Explore("Explore", Icons.Rounded.Explore, "explore"),
    NearMe("Near me", Icons.Rounded.MyLocation, "near_me"),
    Landlord("Landlord", Icons.Rounded.HomeWork, "landlord"),
    Profile("Profile", Icons.Rounded.PersonOutline, "profile"),
}

/** Five equal tabs. "Near me" sits raised in the centre in a lime circle. */
@Composable
fun CampusBottomBar(selected: Tab?, onSelect: (Tab) -> Unit, modifier: Modifier = Modifier, badged: Set<Tab> = emptySet()) {
    Box(
        modifier
            .fillMaxWidth()
            .background(CS.Night)
            .navigationBarsPadding()
            .padding(start = 10.dp, end = 10.dp, top = 6.dp, bottom = 10.dp),
    ) {
        // Bar background; the items sit on top so the raised circle can rise above it.
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(72.dp)
                .background(CS.Card, RoundedCornerShape(24.dp))
                .border(1.dp, CS.Line, RoundedCornerShape(24.dp)),
        )
        Row(Modifier.align(Alignment.BottomCenter).fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
            Tab.entries.forEach { tab ->
                BarItem(tab, tab == selected, tab in badged, Modifier.weight(1f)) { onSelect(tab) }
            }
        }
    }
}

@Composable
private fun BarItem(tab: Tab, active: Boolean, badge: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val tint by animateColorAsState(if (active) CS.Lime else CS.Cream, label = "tabTint")
    Column(
        modifier
            .clickable(remember { MutableInteractionSource() }, indication = null, role = Role.Tab, onClick = onClick)
            .padding(bottom = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom,
    ) {
        if (tab == Tab.NearMe) {
            Box(
                Modifier
                    .size(60.dp)
                    .background(CS.Night, CircleShape)
                    .padding(4.dp)
                    .background(CS.Lime, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(tab.icon, contentDescription = null, tint = CS.Ink, modifier = Modifier.size(26.dp))
            }
        } else {
            Box(
                Modifier
                    .size(width = 44.dp, height = 34.dp)
                    .background(if (active) CS.LimeDeep else CS.Card, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(tab.icon, contentDescription = null, tint = tint, modifier = Modifier.size(23.dp))
                if (badge) Box(Modifier.align(Alignment.TopEnd).padding(top = 3.dp, end = 6.dp).size(9.dp).background(CS.Coral, CircleShape).border(1.5.dp, CS.Card, CircleShape))
            }
        }
        Spacer(Modifier.height(5.dp))
        Text(tab.label, color = tint, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}
