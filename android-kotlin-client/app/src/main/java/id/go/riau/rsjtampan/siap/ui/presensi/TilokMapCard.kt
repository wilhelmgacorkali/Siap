package id.go.riau.rsjtampan.siap.ui.presensi

import android.annotation.SuppressLint
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import id.go.riau.rsjtampan.siap.ui.theme.SiapCardShape
import id.go.riau.rsjtampan.siap.ui.theme.SiapColors
import id.go.riau.rsjtampan.siap.util.LocationUtils

/**
 * Komponen Peta Interaktif Area Tilok RSJ Tampan berbasis Leaflet (OpenStreetMap).
 * Tidak memerlukan Google Maps API Key dan langsung menampilkan pin pusat RSJ,
 * lingkaran radius geofence (200m), serta posisi GPS pegawai saat ini.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun TilokMapCard(
    tilokLat: Double = LocationUtils.DEFAULT_RSJ_LAT,
    tilokLng: Double = LocationUtils.DEFAULT_RSJ_LNG,
    radiusMeter: Int = LocationUtils.DEFAULT_RADIUS_METER,
    userLat: Double? = null,
    userLng: Double? = null,
    dalamRadius: Boolean = false,
    modifier: Modifier = Modifier
) {
    val htmlContent = buildLeafletHtml(
        tilokLat = tilokLat,
        tilokLng = tilokLng,
        radiusMeter = radiusMeter,
        userLat = userLat,
        userLng = userLng,
        dalamRadius = dalamRadius
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(200.dp),
        shape = SiapCardShape,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = SiapColors.Surface)
    ) {
        AndroidView(
            modifier = Modifier.fillMaxWidth(),
            factory = { context ->
                WebView(context).apply {
                    settings.javaScriptEnabled = true
                    webViewClient = WebViewClient()
                }
            },
            update = { webView ->
                webView.loadDataWithBaseURL(
                    "https://rsjtampan.riau.go.id",
                    htmlContent,
                    "text/html",
                    "UTF-8",
                    null
                )
            }
        )
    }
}

private fun buildLeafletHtml(
    tilokLat: Double,
    tilokLng: Double,
    radiusMeter: Int,
    userLat: Double?,
    userLng: Double?,
    dalamRadius: Boolean
): String {
    val circleColor = if (dalamRadius) "#059669" else "#0284C7"
    val userMarkerJs = if (userLat != null && userLng != null) {
        val dotColor = if (dalamRadius) "#059669" else "#DC2626"
        """
        L.circleMarker([$userLat, $userLng], {
            radius: 7,
            color: '#ffffff',
            weight: 2,
            fillColor: '$dotColor',
            fillOpacity: 1
        }).addTo(map).bindPopup('Posisi Anda');
        """.trimIndent()
    } else ""

    return """
        <!DOCTYPE html>
        <html>
        <head>
          <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
          <link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css" />
          <script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"></script>
          <style>
            html, body, #map { margin: 0; padding: 0; width: 100%; height: 100%; }
          </style>
        </head>
        <body>
          <div id="map"></div>
          <script>
            var map = L.map('map', { zoomControl: false, attributionControl: false })
              .setView([$tilokLat, $tilokLng], 17);

            L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
              maxZoom: 19
            }).addTo(map);

            L.marker([$tilokLat, $tilokLng]).addTo(map)
              .bindPopup('RS Jiwa Tampan (Pusat Tilok)');

            L.circle([$tilokLat, $tilokLng], {
              color: '$circleColor',
              fillColor: '$circleColor',
              fillOpacity: 0.16,
              weight: 2,
              radius: $radiusMeter
            }).addTo(map);

            $userMarkerJs
          </script>
        </body>
        </html>
    """.trimIndent()
}
