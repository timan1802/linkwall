package dev.linkwall.condition

import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

data class GeoPoint(val latitude: Double, val longitude: Double) {

    /** 하버사인 공식으로 구한 지표면 거리. */
    fun distanceMetersTo(other: GeoPoint): Double {
        val halfLatitude = Math.toRadians(other.latitude - latitude) / 2
        val halfLongitude = Math.toRadians(other.longitude - longitude) / 2
        val chord = sin(halfLatitude).pow(2) +
            cos(Math.toRadians(latitude)) * cos(Math.toRadians(other.latitude)) * sin(halfLongitude).pow(2)
        return 2 * EARTH_RADIUS_METERS * asin(sqrt(chord))
    }

    private companion object {
        const val EARTH_RADIUS_METERS = 6_371_000.0
    }
}

data class Place(val label: String, val center: GeoPoint, val radiusMeters: Int) {
    operator fun contains(point: GeoPoint): Boolean = center.distanceMetersTo(point) <= radiusMeters
}
