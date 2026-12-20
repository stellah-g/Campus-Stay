package com.campusstay.newcampusstay.data

import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

data class LatLng(val lat: Double, val lon: Double)

/**
 * Map positions for the sample data. When listings come from a database,
 * each listing stores its own latitude/longitude (set by the landlord).
 */
object Geo {
    /** Moi University main campus, Kesses (approximate). */
    val campus = LatLng(0.2833, 35.2906)

    /** Average walking pace in metres per minute, and how much longer real paths are than a straight line. */
    private const val PACE = 80.0
    private const val DETOUR = 1.25

    /** Further than this from campus counts as "far away" on Near me. */
    const val FAR_METRES = 3_000.0

    private val bearings = mapOf(0 to 35.0, 1 to 220.0, 2 to 310.0, 3 to 140.0, 4 to 255.0, 5 to 330.0)

    /** Where each sample room sits: its walking time from campus, in its own direction. */
    fun roomLocation(r: Room): LatLng = offset(campus, r.walkMinutes * PACE / DETOUR, bearings[r.id] ?: 0.0)

    fun metresFor(minutes: Int) = minutes * PACE / DETOUR

    fun walkMinutes(a: LatLng, b: LatLng): Int = (distance(a, b) * DETOUR / PACE).roundToInt().coerceAtLeast(1)

    fun distance(a: LatLng, b: LatLng): Double {
        val r = 6_371_000.0
        val dLat = Math.toRadians(b.lat - a.lat)
        val dLon = Math.toRadians(b.lon - a.lon)
        val h = sin(dLat / 2) * sin(dLat / 2) + cos(Math.toRadians(a.lat)) * cos(Math.toRadians(b.lat)) * sin(dLon / 2) * sin(dLon / 2)
        return 2 * r * asin(sqrt(h))
    }

    fun offset(from: LatLng, metres: Double, bearingDeg: Double): LatLng {
        val b = Math.toRadians(bearingDeg)
        val dLat = metres * cos(b) / 111_320.0
        val dLon = metres * sin(b) / (111_320.0 * cos(Math.toRadians(from.lat)))
        return LatLng(from.lat + dLat, from.lon + dLon)
    }

    fun distanceLabel(m: Double) = if (m < 1000) "${m.roundToInt()} m" else if (m < 100_000) "%.1f km".format(m / 1000) else "${(m / 1000).roundToInt()} km"
}
