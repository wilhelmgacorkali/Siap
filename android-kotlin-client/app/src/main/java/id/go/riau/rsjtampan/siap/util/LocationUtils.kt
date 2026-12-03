package id.go.riau.rsjtampan.siap.util

import android.location.Location
import kotlin.math.roundToInt

/**
 * Utilitas perhitungan jarak GPS menggunakan Android Location.distanceBetween
 * terhadap Titik Lokasi (Tilok) resmi RS Jiwa Tampan.
 */
object LocationUtils {

    // Koordinat default resmi RSJ Tampan (sebagai fallback sebelum /titik-lokasi termuat)
    const val DEFAULT_RSJ_LAT = 0.465791
    const val DEFAULT_RSJ_LNG = 101.381957
    const val DEFAULT_RADIUS_METER = 200

    /**
     * Menghitung jarak dalam satuan meter antara koordinat pegawai dan titik pusat RSJ.
     */
    fun hitungJarakKeRsjMeter(
        userLat: Double,
        userLng: Double,
        targetLat: Double = DEFAULT_RSJ_LAT,
        targetLng: Double = DEFAULT_RSJ_LNG
    ): Float {
        val results = FloatArray(1)
        Location.distanceBetween(
            userLat,
            userLng,
            targetLat,
            targetLng,
            results
        )
        return results[0]
    }

    /**
     * Mengecek apakah pegawai berada di dalam radius geofence yang diizinkan.
     */
    fun isDalamRadius(
        jarakMeter: Float,
        radiusDiizinkan: Int = DEFAULT_RADIUS_METER
    ): Boolean = jarakMeter <= radiusDiizinkan.toFloat()

    /**
     * Format teks jarak agar mudah dibaca (contoh: "58 m" atau "1,24 km").
     */
    fun formatJarak(jarakMeter: Float): String {
        return if (jarakMeter < 1000f) {
            "${jarakMeter.roundToInt()} m"
        } else {
            String.format("%.2f km", jarakMeter / 1000f)
        }
    }
}
