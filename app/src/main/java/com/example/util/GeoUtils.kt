package com.example.util

import java.text.NumberFormat
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

data class DistrictPreset(
    val name: String,
    val state: String,
    val latitude: Double,
    val longitude: Double
)

object GeoUtils {
    val districtPresets: List<DistrictPreset> = listOf(
        DistrictPreset("Thanjavur", "Tamil Nadu", 10.7870, 79.1378),
        DistrictPreset("Kumbakonam", "Tamil Nadu", 10.9601, 79.3845),
        DistrictPreset("Erode", "Tamil Nadu", 11.3410, 77.7172),
        DistrictPreset("Madurai", "Tamil Nadu", 9.9252, 78.1198),
        DistrictPreset("Coimbatore", "Tamil Nadu", 11.0168, 76.9558),
        DistrictPreset("Tiruchirappalli", "Tamil Nadu", 10.7905, 78.7047),
        DistrictPreset("Salem", "Tamil Nadu", 11.6643, 78.1460),
        DistrictPreset("Tirunelveli", "Tamil Nadu", 8.7139, 77.7567),
        DistrictPreset("Vellore", "Tamil Nadu", 12.9165, 79.1325),
        DistrictPreset("Villupuram", "Tamil Nadu", 11.9401, 79.4861),
        DistrictPreset("Kanchipuram", "Tamil Nadu", 12.8342, 79.7036),
        DistrictPreset("Mandya", "Karnataka", 12.5218, 76.8951),
        DistrictPreset("Guntur", "Andhra Pradesh", 16.3067, 80.4365),
        DistrictPreset("Palakkad", "Kerala", 10.7867, 76.6548)
    )

    fun distanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val earthRadiusKm = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2).pow(2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return earthRadiusKm * c
    }

    fun formatInr(amount: Double): String {
        val formatter = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
        formatter.maximumFractionDigits = 0
        return formatter.format(amount)
    }

    fun formatDistance(km: Double?): String {
        if (km == null) return "-- km"
        return if (km < 1.0) "${(km * 1000).toInt()} m" else String.format(Locale.US, "%.1f km", km)
    }

    fun estimateArrivalMinutes(km: Double?): Int? {
        if (km == null) return null
        // Typical agricultural tractor road travel speed ~20 km/h + 10 min dispatch prep
        return ((km / 20.0) * 60.0).toInt().coerceAtLeast(10) + 10
    }
}
