package com.campusstay.newcampusstay

import com.campusstay.newcampusstay.data.BookingDraft
import com.campusstay.newcampusstay.data.Geo
import com.campusstay.newcampusstay.data.LandlordData
import com.campusstay.newcampusstay.data.PhoneRules
import com.campusstay.newcampusstay.data.RequestStatus
import com.campusstay.newcampusstay.data.SampleData
import com.campusstay.newcampusstay.data.autoReply
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class GeoTest {
    @Test fun distanceToSelfIsZero() = assertEquals(0.0, Geo.distance(Geo.campus, Geo.campus), 0.001)

    @Test fun oneKmNorthIsAboutOneKm() {
        val north = Geo.offset(Geo.campus, 1000.0, 0.0)
        assertEquals(1000.0, Geo.distance(Geo.campus, north), 5.0)
    }

    @Test fun eachSampleRoomSitsAtItsWalkingTimeFromCampus() {
        SampleData.rooms.forEach { r ->
            val minutes = Geo.walkMinutes(Geo.campus, Geo.roomLocation(r))
            assertTrue("${r.name}: map says $minutes min, listing says ${r.walkMinutes}", abs(minutes - r.walkMinutes) <= 1)
        }
    }

    @Test fun nairobiCountsAsFarFromCampus() {
        val nairobi = com.campusstay.newcampusstay.data.LatLng(-1.2864, 36.8172)
        assertTrue(Geo.distance(nairobi, Geo.campus) > Geo.FAR_METRES)
    }

    @Test fun distanceLabels() {
        assertEquals("640 m", Geo.distanceLabel(640.0))
        assertEquals("2.5 km", Geo.distanceLabel(2500.0))
    }
}

class BookingTest {
    private val greenview = SampleData.rooms.first { it.id == 0 }

    @Test fun viewingCostsFiveHundred() =
        assertEquals(500, BookingDraft(greenview.id, viewingFirst = true, moveIn = "5 Jan 2027", months = 4, viewingSlot = "Sat 11:00").total)

    @Test fun bookingIsFirstMonthPlusDeposit() =
        assertEquals(greenview.rent * 2, BookingDraft(greenview.id, viewingFirst = false, moveIn = "5 Jan 2027", months = 4, viewingSlot = "").total)
}

class PhoneRulesTest {
    @Test fun acceptsSafaricomAndAirtelNumbers() {
        assertTrue(PhoneRules.isValidKenyanMobile("712345678"))
        assertTrue(PhoneRules.isValidKenyanMobile("110345678"))
    }

    @Test fun rejectsBadNumbers() {
        assertFalse(PhoneRules.isValidKenyanMobile("71234567"))   // too short
        assertFalse(PhoneRules.isValidKenyanMobile("512345678"))  // wrong prefix
        assertFalse(PhoneRules.isValidKenyanMobile("7123a5678"))  // letters
    }

    @Test fun msisdnForMpesa() = assertEquals("254712345678", PhoneRules.toMsisdn("712345678"))
}

class ChatAndLandlordTest {
    @Test fun viewingQuestionGetsTimes() = assertTrue(autoReply("Can I come for a viewing?").contains("Thursday"))

    @Test fun pendingCountDropsWhenAccepted() {
        val d = LandlordData()
        val before = d.pending()
        d.requests.first().status = RequestStatus.Accepted
        assertEquals(before - 1, d.pending())
    }
}
