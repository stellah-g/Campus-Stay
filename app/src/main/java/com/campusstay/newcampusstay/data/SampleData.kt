package com.campusstay.newcampusstay.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bed
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.campusstay.newcampusstay.ui.theme.CS

/** Free-to-use Unsplash photos (unsplash.com/license). Replace with real listing photos later. */
object Photos {
    private const val Q = "?auto=format&fit=crop&w=900&q=80"
    const val hostel = "https://images.unsplash.com/photo-1555854877-bab0e564b8d5$Q"
    const val bedsitter = "https://images.unsplash.com/photo-1502672260266-1c1ef2d93688$Q"
    const val bright = "https://images.unsplash.com/photo-1505691938895-1758d7feb511$Q"
    const val shared = "https://images.unsplash.com/photo-1560448204-e02f11c3d0e2$Q"
    const val living = "https://images.unsplash.com/photo-1522708323590-d24dbb6b0267$Q"
}

enum class RoomType(val label: String) { Hostel("Hostel"), Bedsitter("Bedsitter"), Shared("Shared"), OneBed("1 Bed") }

enum class Amenity(val label: String) { WiFi("Wi-Fi"), Water("24/7 water"), Security("CCTV & guard"), Study("Study room"), Power("Token power"), Gym("Gym"), Parking("Parking"), Laundry("Laundry") }

data class Room(
    val id: Int,
    val name: String,
    val type: RoomType,
    val area: String,
    val rent: Int,
    val walkMinutes: Int,
    val rating: Double,
    val amenities: List<Amenity>,
    val photos: List<String>,
    val landlord: String,
    val isNew: Boolean = false,
    val roomsFree: Int = 2,
    /** Firebase user id of the landlord who listed it ("" for built-in sample rooms). */
    val ownerId: String = "",
)

object SampleData {
    const val campus = "Moi University · Main"

    /** Live list: starts with sample rooms, then Firebase replaces it with real listings. */
    val rooms = androidx.compose.runtime.mutableStateListOf(
        Room(0, "Greenview Residence", RoomType.Hostel, "Kesses Rd", 7500, 6, 4.8, listOf(Amenity.WiFi, Amenity.Water, Amenity.Security, Amenity.Study), listOf(Photos.bright, Photos.living, Photos.hostel), "James Kiprop"),
        Room(1, "Kesses Court", RoomType.Bedsitter, "Main gate", 6000, 3, 4.7, listOf(Amenity.WiFi, Amenity.Study, Amenity.Power), listOf(Photos.bedsitter, Photos.bright, Photos.shared), "Mary Chebet", isNew = true),
        Room(2, "Hilltop Shared", RoomType.Shared, "Hilltop", 4800, 9, 4.6, listOf(Amenity.Water, Amenity.Gym, Amenity.Security), listOf(Photos.shared, Photos.hostel, Photos.living), "Peter Otieno"),
        Room(3, "Sunrise Hostels", RoomType.Hostel, "Annex", 5200, 4, 4.5, listOf(Amenity.WiFi, Amenity.Water, Amenity.Laundry), listOf(Photos.hostel, Photos.shared, Photos.bright), "Grace Wanjiru", isNew = true),
        Room(4, "Elm Court 1-Bed", RoomType.OneBed, "Kesses Rd", 9800, 7, 4.9, listOf(Amenity.WiFi, Amenity.Parking, Amenity.Security, Amenity.Power), listOf(Photos.living, Photos.bedsitter, Photos.bright), "Daniel Mutai", roomsFree = 1),
        Room(5, "Campus View Shared", RoomType.Shared, "Main gate", 3800, 2, 4.3, listOf(Amenity.Water, Amenity.Study), listOf(Photos.shared, Photos.bedsitter, Photos.hostel), "Ann Njeri"),
    )

    /** Rooms free right now across all live listings. */
    val freeNow: Int get() = rooms.sumOf { it.roomsFree }
}

/** What a Home card pre-applies when it opens Explore. */
data class ExploreFilter(
    val types: Set<RoomType> = emptySet(),
    val under5Min: Boolean = false,
    val newOnly: Boolean = false,
)

data class Category(
    val title: String,
    val subtitle: String,
    val count: Int,
    val icon: ImageVector,
    val accent: Color,
    val photo: String,
    val filter: ExploreFilter,
)

val homeCategories = listOf(
    Category("Hostels", "from KES 4,500", 14, Icons.Rounded.Apartment, CS.Lime, Photos.hostel, ExploreFilter(types = setOf(RoomType.Hostel))),
    Category("Bedsitters", "from KES 6,000", 11, Icons.Rounded.Bed, CS.VioletSoft, Photos.bedsitter, ExploreFilter(types = setOf(RoomType.Bedsitter))),
    Category("Under 5 min", "walk to class", 9, Icons.AutoMirrored.Rounded.DirectionsWalk, CS.CoralSoft, Photos.bright, ExploreFilter(under5Min = true)),
    Category("Shared", "from KES 3,800", 8, Icons.Rounded.Groups, CS.Mint, Photos.shared, ExploreFilter(types = setOf(RoomType.Shared))),
    Category("New this week", "just listed", 5, Icons.Rounded.AutoAwesome, CS.Lime, Photos.living, ExploreFilter(newOnly = true)),
)
