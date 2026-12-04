package app.housebuilder.model

import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.tan

/**
 * Sun position for a latitude, date (by solar declination) and solar time, using the
 * standard astronomical formulas. Azimuth is measured from north, clockwise.
 * The house's front faces south: north is −z, east is +x.
 */
object Sun {
    const val BRATISLAVA_LATITUDE = 48.15

    enum class Season(val label: String, val declination: Double, val hours: List<Int>) {
        Summer("Summer · 21 Jun", 23.44, listOf(6, 8, 10, 12, 14, 16, 18)),
        Winter("Winter · 21 Dec", -23.44, listOf(9, 11, 13, 15)),
    }

    data class Position(val elevationDeg: Double, val azimuthDeg: Double)

    fun position(season: Season, hour: Double, latitude: Double = BRATISLAVA_LATITUDE): Position {
        val lat = Math.toRadians(latitude)
        val d = Math.toRadians(season.declination)
        val h = Math.toRadians(15.0 * (hour - 12.0))
        val elevation = asin(sin(lat) * sin(d) + cos(lat) * cos(d) * cos(h))
        val cosAz = (sin(d) - sin(elevation) * sin(lat)) / (cos(elevation) * cos(lat))
        var azimuth = acos(min(1.0, max(-1.0, cosAz)))
        if (hour > 12.0) azimuth = 2 * Math.PI - azimuth
        return Position(Math.toDegrees(elevation), Math.toDegrees(azimuth))
    }

    /** Hours of daylight and sunrise/sunset in solar time, e.g. "15 h 52 min · 4:04 to 19:56". */
    fun daylight(season: Season, latitude: Double = BRATISLAVA_LATITUDE): String {
        val lat = Math.toRadians(latitude)
        val d = Math.toRadians(season.declination)
        val half = Math.toDegrees(acos(-tan(lat) * tan(d))) / 15.0
        fun clock(h: Double): String {
            val total = Math.round(h * 60).toInt()
            return "%d:%02d".format(total / 60, total % 60)
        }
        val minutes = Math.round(2 * half * 60).toInt()
        return "${minutes / 60} h ${minutes % 60} min · ${clock(12 - half)} to ${clock(12 + half)}"
    }

    fun compass(azimuthDeg: Double): String {
        val names = listOf("north", "north-east", "east", "south-east", "south", "south-west", "west", "north-west")
        return names[(((azimuthDeg + 22.5) % 360) / 45).toInt()]
    }

    /** Direction the light travels (from the sun towards the house), Y-up world space. */
    fun lightDirection(p: Position): Triple<Float, Float, Float> {
        val a = Math.toRadians(p.azimuthDeg)
        val e = Math.toRadians(p.elevationDeg)
        val sx = sin(a) * cos(e)
        val sy = sin(e)
        val sz = -cos(a) * cos(e)
        return Triple(-sx.toFloat(), -sy.toFloat(), -sz.toFloat())
    }
}
