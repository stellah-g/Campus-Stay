package com.campusstay.newcampusstay.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import com.campusstay.newcampusstay.ui.theme.CS

data class ChatMessage(val fromMe: Boolean, val text: String)

class ChatThread(
    val id: Int,
    val name: String,
    val about: String,
    val color: Color,
    val time: String,
    unread: Int,
    first: List<ChatMessage>,
) {
    val initials: String = name.split(" ").mapNotNull { it.firstOrNull()?.toString() }.take(2).joinToString("")
    var unread by mutableIntStateOf(unread)
    /** Firestore chat id when this chat is stored online; null for local demo chats. */
    var cloudId: String? = null
    val messages = mutableStateListOf<ChatMessage>().apply { addAll(first) }
}

fun sampleChats() = mutableStateListOf(
    ChatThread(0, "James Kiprop", "Greenview Residence", CS.Violet, "09:42", 2, listOf(
        ChatMessage(false, "Hi Reagan, your room is ready for viewing on Saturday."),
        ChatMessage(false, "Would 10am work for you?"))),
    ChatThread(1, "Mary Chebet", "Kesses Court", CS.CoralSoft, "Yesterday", 0, listOf(
        ChatMessage(true, "Is water available all day?"),
        ChatMessage(false, "Yes, we have a borehole and tanks. 24/7."))),
    ChatThread(2, "Campus Stay Support", "Help centre", CS.Lime, "Mon", 0, listOf(
        ChatMessage(false, "Welcome to Campus Stay! Ask us anything."))),
)

/** Simple canned replies so the chat feels alive until real messaging is connected. */
fun autoReply(text: String): String {
    val t = text.lowercase()
    return when {
        "view" in t -> "Sure! I can do Thursday 10am or Saturday 11am. Which suits you?"
        "bill" in t || "water" in t -> "Water and Wi-Fi are included. Electricity is prepaid tokens."
        "price" in t || "negotiable" in t -> "The price is fixed, but bills are included."
        "2pm" in t -> "2pm works too. See you then!"
        "available" in t -> "Yes, rooms are still free. Want to come and see one?"
        else -> "Thanks! I'll get back to you shortly."
    }
}

/** Alerts shown on Saved cards. */
enum class SavedAlert { PriceDrop, FewLeft, Booked }
val savedAlerts = mapOf(0 to SavedAlert.PriceDrop, 1 to SavedAlert.FewLeft, 2 to SavedAlert.Booked)
val oldPrices = mapOf(0 to 8000)
