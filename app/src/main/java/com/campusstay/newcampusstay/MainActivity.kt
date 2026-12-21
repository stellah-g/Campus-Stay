package com.campusstay.newcampusstay

import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.edit
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.campusstay.newcampusstay.data.AppState
import com.campusstay.newcampusstay.data.Cloud
import com.campusstay.newcampusstay.data.ExploreFilter
import com.campusstay.newcampusstay.data.SampleData
import com.campusstay.newcampusstay.data.SavedAlert
import com.campusstay.newcampusstay.data.savedAlerts
import com.campusstay.newcampusstay.ui.auth.OtpScreen
import com.campusstay.newcampusstay.ui.auth.SignInScreen
import com.campusstay.newcampusstay.ui.booking.BookingScreen
import com.campusstay.newcampusstay.ui.booking.ConfirmedScreen
import com.campusstay.newcampusstay.ui.booking.PaymentScreen
import com.campusstay.newcampusstay.ui.chat.ChatThreadScreen
import com.campusstay.newcampusstay.ui.chat.ChatsInbox
import com.campusstay.newcampusstay.ui.explore.ExploreScreen
import com.campusstay.newcampusstay.ui.home.HomeScreen
import com.campusstay.newcampusstay.ui.home.LandlordHomeScreen
import com.campusstay.newcampusstay.ui.landlord.LandlordMode
import com.campusstay.newcampusstay.ui.navigation.CampusBottomBar
import com.campusstay.newcampusstay.ui.navigation.Tab
import com.campusstay.newcampusstay.ui.nearme.NearMeScreen
import com.campusstay.newcampusstay.ui.profile.BookingsScreen
import com.campusstay.newcampusstay.ui.profile.PaymentsScreen
import com.campusstay.newcampusstay.ui.profile.ProfileScreen
import com.campusstay.newcampusstay.ui.property.PropertyScreen
import com.campusstay.newcampusstay.ui.saved.CompareScreen
import com.campusstay.newcampusstay.ui.saved.SavedScreen
import com.campusstay.newcampusstay.ui.theme.CS
import com.campusstay.newcampusstay.ui.theme.CampusStayTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { CampusStayTheme { CampusStayApp() } }
    }
}

private const val PREFS = "campus_stay"

@Composable
fun CampusStayApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences(PREFS, Context.MODE_PRIVATE) }
    val activity = context as android.app.Activity
    val scope = rememberCoroutineScope()
    val state = remember {
        Cloud.init(context)
        AppState().apply {
            // With Firebase, the real sign-in decides; without it, the demo flag does.
            signedIn = if (Cloud.ready) Cloud.signedIn else prefs.getBoolean("signed_in", false)
            landlordMode = signedIn && prefs.getBoolean("landlord_mode", false)
            Cloud.displayName?.let { fullName = it; firstName = it.substringBefore(' ') }
        }
    }
    // Live listings for everyone; chats and bookings once signed in.
    LaunchedEffect(state.signedIn) { Cloud.startListening(state) }
    fun toast(msg: String) = Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
    fun setLandlordMode(on: Boolean) { state.landlordMode = on; prefs.edit { putBoolean("landlord_mode", on) } }

    if (state.landlordMode) {
        LandlordMode(state, onSwitchToStudent = { setLandlordMode(false); toast("Student mode") }, toast = ::toast)
        return
    }

    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val current = Tab.entries.firstOrNull { it.route == entry?.destination?.route }

    // Sign-in is asked for only when the user takes an action (book, pay, chat, call, list).
    fun requireSignIn(reason: String, action: () -> Unit) {
        if (state.signedIn) action() else { state.afterSignIn = action; nav.navigate("signin/${Uri.encode(reason)}") }
    }
    fun finishSignIn(how: String) {
        Cloud.displayName?.let { state.fullName = it; state.firstName = it.substringBefore(' ') }
        state.signedIn = true
        prefs.edit { putBoolean("signed_in", true) }
        nav.popBackStack("signin/{reason}", inclusive = true)
        toast("Signed in with $how")
        state.afterSignIn?.also { state.afterSignIn = null }?.invoke()
    }
    fun goTab(tab: Tab) {
        if (tab == Tab.Landlord && state.signedIn) { setLandlordMode(true); return }
        nav.navigate(tab.route) {
            popUpTo(nav.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }
    fun openChatWith(roomId: Int, call: Boolean) {
        val room = SampleData.rooms.firstOrNull { it.id == roomId } ?: return
        val thread = Cloud.openChat(room, state, state.fullName) ?: state.chatWith(room.landlord, room.name)
        nav.navigate("chat/${thread.id}?call=$call")
    }

    Scaffold(
        containerColor = CS.Night,
        bottomBar = {
            if (current != null) CampusBottomBar(
                current, ::goTab,
                badged = if (state.signedIn && state.landlord.pending() > 0) setOf(Tab.Landlord) else emptySet(),
            )
        },
    ) { padding ->
        NavHost(nav, startDestination = Tab.Home.route, modifier = Modifier.padding(bottom = padding.calculateBottomPadding())) {
            composable(Tab.Home.route) {
                HomeScreen(
                    userFirstName = if (state.signedIn) state.firstName else null,
                    onSearch = { goTab(Tab.Explore) },
                    onFilters = { goTab(Tab.Explore) },
                    onCategory = { state.pendingFilter = it.filter; goTab(Tab.Explore) },
                    onChats = { requireSignIn("see your chats") { nav.navigate("chats") } },
                    onNotifications = { toast("No new notifications") },
                    onCampus = { toast("More campuses are coming soon") },
                    savedCount = state.saved.size,
                    priceDrops = state.saved.count { savedAlerts[it] == SavedAlert.PriceDrop },
                    onSaved = { nav.navigate("saved") },
                    newMessages = state.unreadChats(),
                    signedIn = state.signedIn,
                )
            }
            composable(Tab.Explore.route) {
                ExploreScreen(state, onOpenRoom = { nav.navigate("property/$it") }, toast = ::toast)
            }
            composable("property/{id}") { back ->
                val id = back.arguments?.getString("id")?.toIntOrNull() ?: 0
                PropertyScreen(
                    roomId = id,
                    state = state,
                    onBack = { nav.popBackStack() },
                    onBook = { requireSignIn("book this room") { nav.navigate("book/$id") } },
                    onChat = { requireSignIn("chat with the landlord") { openChatWith(id, call = false) } },
                    onCall = { requireSignIn("call the landlord") { openChatWith(id, call = true) } },
                    toast = ::toast,
                )
            }

            // Sign-in
            composable("signin/{reason}") { back ->
                SignInScreen(
                    reason = back.arguments?.getString("reason") ?: "continue",
                    onBack = { state.afterSignIn = null; nav.popBackStack() },
                    showFingerprint = !Cloud.ready,
                    onCodeSent = { phone ->
                        if (Cloud.ready) Cloud.startPhoneSignIn(
                            activity, phone,
                            onCodeSent = { nav.navigate("otp/$phone") },
                            onSignedIn = { finishSignIn("your phone") },
                            onError = ::toast,
                        ) else nav.navigate("otp/$phone")
                    },
                    onQuickSignIn = { how ->
                        if (Cloud.ready && how == "Google") scope.launch {
                            Cloud.signInWithGoogle(activity)
                                .onSuccess { finishSignIn("Google") }
                                .onFailure { toast(it.message ?: "Google sign-in didn't finish") }
                        } else finishSignIn(how)
                    },
                )
            }
            composable("otp/{phone}") { back ->
                OtpScreen(
                    back.arguments?.getString("phone").orEmpty(), onBack = { nav.popBackStack() }, onVerified = { finishSignIn("your phone") },
                    verify = { code -> if (Cloud.ready) Cloud.confirmCode(code) else code != "0000" }, demo = !Cloud.ready,
                )
            }

            // Booking flow
            composable("book/{id}") { back ->
                val room = SampleData.rooms.first { it.id == (back.arguments?.getString("id")?.toIntOrNull() ?: 0) }
                BookingScreen(room, onBack = { nav.popBackStack() }, onContinue = { state.draft = it; nav.navigate("pay") })
            }
            composable("pay") {
                state.draft?.let { d ->
                    PaymentScreen(d, onBack = { nav.popBackStack() }, onPaid = { paid ->
                        state.draft = paid
                        if (Cloud.signedIn && paid.room.ownerId.isNotEmpty()) Cloud.createBooking(paid, state.fullName) else state.newBookings.add(0, paid)
                        nav.navigate("confirmed") { popUpTo("book/{id}") { inclusive = true } }
                    })
                }
            }
            composable("confirmed") {
                BackHandler { nav.popBackStack() }
                state.draft?.let { d ->
                    ConfirmedScreen(
                        d,
                        onHome = { goTab(Tab.Home) },
                        onBookings = { nav.navigate("bookings") { popUpTo("confirmed") { inclusive = true } } },
                        onChat = { nav.popBackStack(); openChatWith(d.roomId, call = false) },
                    )
                }
            }

            composable(Tab.NearMe.route) {
                NearMeScreen(onOpenRoom = { nav.navigate("property/$it") }, toast = ::toast)
            }
            composable(Tab.Landlord.route) {
                LandlordHomeScreen(
                    signedIn = state.signedIn,
                    firstName = state.firstName,
                    onSignIn = { requireSignIn("list a property") { setLandlordMode(true) } },
                    onDashboard = { setLandlordMode(true) },
                    onListProperty = { requireSignIn("list a property") { setLandlordMode(true) } },
                )
            }
            composable("saved") {
                SavedScreen(
                    state,
                    onBack = { nav.popBackStack() },
                    onOpenRoom = { nav.navigate("property/$it") },
                    onCompare = { ids -> nav.navigate("compare/${ids.joinToString(",")}") },
                    onExplore = { goTab(Tab.Explore) },
                    onSignIn = { requireSignIn("sync your saved rooms") { toast("Saved rooms synced") } },
                    onSimilar = { r -> state.pendingFilter = ExploreFilter(types = setOf(r.type)); goTab(Tab.Explore) },
                )
            }
            composable("compare/{ids}") { back ->
                val ids = back.arguments?.getString("ids").orEmpty().split(",").mapNotNull { it.toIntOrNull() }
                CompareScreen(ids, onBack = { nav.popBackStack() }, onOpenRoom = { nav.navigate("property/$it") })
            }
            composable(Tab.Profile.route) {
                ProfileScreen(
                    state,
                    onSignIn = { requireSignIn("see your profile") { } },
                    onChats = { requireSignIn("see your chats") { nav.navigate("chats") } },
                    onBookings = { requireSignIn("see your bookings") { nav.navigate("bookings") } },
                    onPayments = { requireSignIn("see your payments") { nav.navigate("payments") } },
                    onOpenRoom = { nav.navigate("property/$it") },
                    onLandlord = { goTab(Tab.Landlord) },
                    toast = ::toast,
                    onLogout = {
                        Cloud.signOut()
                        state.signedIn = false
                        prefs.edit { putBoolean("signed_in", false); putBoolean("landlord_mode", false) }
                        toast("Logged out")
                    },
                )
            }
            composable("chats") { ChatsInbox(state, onBack = { nav.popBackStack() }, onOpen = { nav.navigate("chat/$it?call=false") }) }
            composable("chat/{id}?call={call}") { back ->
                val id = back.arguments?.getString("id")?.toIntOrNull() ?: 0
                val call = back.arguments?.getString("call") == "true"
                val thread = state.chats.firstOrNull { it.id == id }
                if (thread != null) ChatThreadScreen(thread, onBack = { nav.popBackStack() }, startCall = call)
            }
            composable("bookings") { BookingsScreen(onBack = { nav.popBackStack() }, onOpenRoom = { nav.navigate("property/$it") }, toast = ::toast, newOnes = state.newBookings) }
            composable("payments") { PaymentsScreen(onBack = { nav.popBackStack() }, toast = ::toast) }
        }
    }
}
