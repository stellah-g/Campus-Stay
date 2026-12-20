package com.campusstay.newcampusstay.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import com.campusstay.newcampusstay.ui.theme.CS

enum class RequestStatus { Pending, Accepted, Declined }

class TenantRequest(
    val id: Int,
    val student: String,
    val color: Color,
    val property: String,
    val viewing: Boolean,
    val when_: String,
    val months: Int,
    val message: String,
    val course: String,
    val docId: String = "",
) {
    val initials = student.split(" ").map { it.first() }.take(2).joinToString("")
    var status by mutableStateOf(RequestStatus.Pending)
}

enum class ListingStatus(val label: String) { Live("Live"), Review("Under review"), Paused("Paused") }

class Listing(val id: Int, val name: String, val type: RoomType, val rent: Int, val photo: String, roomsFree: Int, total: Int, status: ListingStatus, val views: Int, val docId: String = "", val area: String = "", val amenities: List<Amenity> = emptyList(), val photos: List<String> = emptyList()) {
    var roomsFree by mutableIntStateOf(roomsFree)
    var total by mutableIntStateOf(total)
    var status by mutableStateOf(status)
}

data class Payout(val title: String, val date: String, val amount: Int, val incoming: Boolean)

/** Everything the landlord side shows. Sample data until the backend exists. */
class LandlordData {
    val requests = mutableStateListOf(
        TenantRequest(0, "Brian Wekesa", CS.VioletSoft, "Greenview Residence", true, "Sat 10:00", 0, "Hi, I'd like to see the room before booking. Is Saturday morning okay?", "BSc Computer Science, Year 2"),
        TenantRequest(1, "Faith Achieng", CS.CoralSoft, "Elm Court 1-Bed", false, "From 5 Jan 2027", 6, "I'm ready to book for the semester. Can I move in on the 5th?", "BEd Arts, Year 3"),
        TenantRequest(2, "Kevin Mutua", CS.Sky, "Greenview Residence", false, "From 10 Jan 2027", 12, "Booking for the full year. Is the study room open at night?", "BSc Electrical Eng., Year 1"),
        TenantRequest(3, "Linet Jeptoo", CS.Mint, "Greenview Residence", true, "Thu 16:00", 0, "Can I come with my mum to view?", "BCom, Year 1"),
        TenantRequest(4, "Ian Kiprono", CS.Sun, "Elm Court 1-Bed", true, "Fri 11:00", 0, "Is parking included?", "MSc Physics"),
    )
    val listings = mutableStateListOf(
        Listing(0, "Greenview Residence", RoomType.Hostel, 7500, Photos.bright, 2, 10, ListingStatus.Live, 214),
        Listing(1, "Elm Court 1-Bed", RoomType.OneBed, 9800, Photos.living, 1, 4, ListingStatus.Live, 96),
        Listing(2, "Greenview Annex", RoomType.Bedsitter, 6200, Photos.bedsitter, 3, 3, ListingStatus.Review, 0),
    )
    var balance by mutableIntStateOf(12_400)
    val payouts = mutableStateListOf(
        Payout("Rent · Kevin M. · Greenview", "18 Dec", 7_500, true),
        Payout("Withdrawn to M-Pesa", "15 Dec", 15_000, false),
        Payout("Viewing fee · Brian W.", "14 Dec", 500, true),
        Payout("Rent · Faith A. · Elm Court", "5 Dec", 9_800, true),
    )
    /** Verification uploads (name → done). */
    val verification = mutableStateListOf(true, true, false)
    val verificationNames = listOf("National ID", "Title deed or lease", "Selfie with ID")

    val landlordChats = mutableStateListOf(
        ChatThread(100, "Brian Wekesa", "Enquiry · Greenview", CS.VioletSoft, "10:12", 1, listOf(ChatMessage(false, "Is Wi-Fi included in the rent?"))),
        ChatThread(101, "Kevin Mutua", "Tenant · Greenview Rm 4", CS.Sky, "Yesterday", 0, listOf(ChatMessage(false, "The shower is fixed, thank you!"), ChatMessage(true, "Great, glad it's sorted."))),
        ChatThread(102, "Linet Jeptoo", "Enquiry · Greenview", CS.Mint, "Mon", 0, listOf(ChatMessage(false, "Are visitors allowed on weekends?"))),
    )

    fun pending() = requests.count { it.status == RequestStatus.Pending }
}

/** What the student chose on the Booking page, carried to Payment and Confirmed. */
data class BookingDraft(
    val roomId: Int,
    val viewingFirst: Boolean,
    val moveIn: String,
    val months: Int,
    val viewingSlot: String,
    val method: String = "M-Pesa",
    val ref: String = "",
    /** What this person actually paid (their share when splitting). */
    val paid: Int = 0,
) {
    val room get() = SampleData.rooms.firstOrNull { it.id == roomId } ?: SampleData.rooms.first()
    /** Viewing: KES 500. Booking: first month + one month deposit. */
    val total get() = if (viewingFirst) 500 else room.rent * 2
}
