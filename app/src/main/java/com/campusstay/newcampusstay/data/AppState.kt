package com.campusstay.newcampusstay.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * App-wide state shared between screens. Kept in memory for now; later this is
 * where Firebase (rooms, saved list, sign-in) plugs in.
 */
class AppState {
    val chats = sampleChats()
    var firstName by mutableStateOf("Reagan")
    var fullName by mutableStateOf("Reagan Odera")
    val landlord = LandlordData()
    /** Landlord mode replaces the student bar with the landlord bar. Remembered between launches. */
    var landlordMode by mutableStateOf(false)
    var draft by mutableStateOf<BookingDraft?>(null)
    val newBookings = mutableStateListOf<BookingDraft>()
    /** The action that asked for sign-in; runs once the OTP is verified. */
    var afterSignIn: (() -> Unit)? = null
    var notifications by mutableStateOf(true)
    var kiswahili by mutableStateOf(false)

    fun unreadChats() = chats.sumOf { it.unread }

    /** Find the chat with this landlord, or start a new one. */
    fun chatWith(landlord: String, about: String): ChatThread =
        chats.firstOrNull { it.name == landlord } ?: ChatThread(chats.size, landlord, about, com.campusstay.newcampusstay.ui.theme.CS.Violet, "Now", 0,
            listOf(ChatMessage(false, "Hi! Thanks for your interest in $about. How can I help?"))).also { chats.add(0, it) }

    val saved = mutableStateListOf(0, 1, 2, 4)
    var pendingFilter by mutableStateOf<ExploreFilter?>(null)
    var signedIn by mutableStateOf(false)
    /** Room-type filter on Explore, kept here so it survives opening a room and coming back. */
    var exploreTypes by mutableStateOf(setOf<RoomType>())

    fun isSaved(id: Int) = id in saved
    fun toggleSaved(id: Int): Boolean {
        return if (id in saved) { saved.remove(id); false } else { saved.add(id); true }
    }
}
