package com.campusstay.newcampusstay.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.HomeWork
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.campusstay.newcampusstay.ui.components.IconTile
import com.campusstay.newcampusstay.ui.components.PillButton
import com.campusstay.newcampusstay.ui.theme.CS

/**
 * The Landlord tab. Guests see why to list and a sign-in button; signed-in landlords
 * see a summary and the way into their dashboard (the full dashboard arrives in Stage 4).
 */
@Composable
fun LandlordHomeScreen(signedIn: Boolean, firstName: String = "Reagan", onSignIn: () -> Unit, onDashboard: () -> Unit, onListProperty: () -> Unit) {
    Column(Modifier.fillMaxSize().background(CS.Night).statusBarsPadding().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp)) {
        Spacer(Modifier.height(14.dp))
        Text("Landlord", color = CS.Cream, fontSize = 26.sp, fontWeight = FontWeight.SemiBold)
        Text(if (signedIn) "Welcome back, $firstName" else "Rent your rooms to students near campus", color = CS.Soft, fontSize = 13.sp)
        Spacer(Modifier.height(16.dp))

        Box(
            Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(Color(0xFF2B2550), CS.Card)), RoundedCornerShape(26.dp))
                .border(1.dp, CS.Violet.copy(alpha = 0.4f), RoundedCornerShape(26.dp)).padding(18.dp),
        ) {
            Column {
                Box(Modifier.size(52.dp).background(CS.VioletSoft, CircleShape), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.HomeWork, null, tint = CS.Ink, modifier = Modifier.size(26.dp))
                }
                Spacer(Modifier.height(12.dp))
                if (signedIn) {
                    Text("Your properties", color = CS.Cream, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MiniStat("3", "Listings", CS.Lime, CS.LimeDeep, Modifier.weight(1f))
                        MiniStat("5", "Requests", CS.VioletSoft, CS.Raised, Modifier.weight(1f))
                        MiniStat("12k", "Payouts", CS.CoralSoft, CS.Raised, Modifier.weight(1f))
                    }
                } else {
                    Text("List your property free", color = CS.Cream, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    Text("Reach students at Moi University. Listing is free.", color = CS.Soft, fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp))
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        if (signedIn) {
            PillButton("Open dashboard", icon = Icons.Rounded.Dashboard, onClick = onDashboard)
            Spacer(Modifier.height(10.dp))
            PillButton("List a new property", icon = Icons.Rounded.Add, bg = CS.Card, fg = CS.Cream, onClick = onListProperty)
        } else {
            Benefit(Icons.Rounded.Groups, CS.Lime, "Students come to you", "Rooms show on Home, Explore and Near me")
            Benefit(Icons.Rounded.VerifiedUser, CS.Sky, "Verified tenants", "Every student signs in with their phone number")
            Benefit(Icons.Rounded.Payments, CS.MpesaGreen, "Paid through M-Pesa", "Rent and viewing fees go straight to your M-Pesa")
            Spacer(Modifier.height(16.dp))
            PillButton("Sign in to list a property", onClick = onSignIn)
            Text("Students can still browse without an account.", color = CS.Muted, fontSize = 11.sp, modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 8.dp))
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun Benefit(icon: ImageVector, tint: Color, title: String, sub: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
        IconTile(icon, tint, size = 42)
        Spacer(Modifier.width(12.dp))
        Column {
            Text(title, color = CS.Cream, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Text(sub, color = CS.Soft, fontSize = 12.sp)
        }
    }
}

@Composable
private fun MiniStat(value: String, label: String, color: Color, bg: Color, modifier: Modifier) {
    Column(modifier.background(bg, RoundedCornerShape(14.dp)).padding(vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = color, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        Text(label, color = CS.Soft, fontSize = 11.sp)
    }
}
