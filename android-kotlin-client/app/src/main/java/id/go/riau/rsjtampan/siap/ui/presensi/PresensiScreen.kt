package id.go.riau.rsjtampan.siap.ui.presensi

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import id.go.riau.rsjtampan.siap.ui.state.UiState
import id.go.riau.rsjtampan.siap.ui.theme.SiapCardShape
import id.go.riau.rsjtampan.siap.ui.theme.SiapColors
import id.go.riau.rsjtampan.siap.util.LocationUtils

@SuppressLint("MissingPermission")
@Composable
fun PresensiScreen(
    viewModel: PresensiViewModel,
    onNavigateToPdt: () -> Unit
) {
    val context = LocalContext.current
    val geofence by viewModel.geofenceState.collectAsStateWithLifecycle()
    val submitState by viewModel.submitState.collectAsStateWithLifecycle()

    var fotoBase64 by remember { mutableStateOf("SAMPLE_SELFIE_BASE64") }
    var hasPermissions by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }

    val fusedLocationClient = remember {
        LocationServices.getFusedLocationProviderClient(context)
    }

    val fetchCurrentLocation: () -> Unit = {
        fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
            .addOnSuccessListener { location ->
                if (location != null) {
                    viewModel.perbaruiLokasiPegawai(location.latitude, location.longitude)
                }
            }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val fineGranted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true
        val cameraGranted = result[Manifest.permission.CAMERA] == true
        hasPermissions = fineGranted && cameraGranted
        if (fineGranted) {
            fetchCurrentLocation()
        }
    }

    LaunchedEffect(hasPermissions) {
        if (hasPermissions) {
            fetchCurrentLocation()
        } else {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                    Manifest.permission.CAMERA
                )
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SiapColors.Background)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Presensi Reguler",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = SiapColors.TextPrimary
        )

        // Kartu Status Geofence Tilok
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = SiapCardShape,
            colors = CardDefaults.cardColors(containerColor = SiapColors.Surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val badgeColor = when {
                    geofence.jarakMeter == null -> SiapColors.Warning
                    geofence.dalamRadius -> SiapColors.Success
                    else -> SiapColors.Danger
                }
                val statusText = when {
                    geofence.jarakMeter == null -> "Mendeteksi lokasi GPS..."
                    geofence.dalamRadius -> "Dalam area RSJ Tampan • ${LocationUtils.formatJarak(geofence.jarakMeter!!)}"
                    else -> "Di luar area RSJ • ${LocationUtils.formatJarak(geofence.jarakMeter!!)}"
                }

                Surface(
                    color = badgeColor.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = statusText,
                        color = badgeColor,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                Text(
                    text = "Titik Acuan: ${geofence.targetTilok.latitude}, ${geofence.targetTilok.longitude} (Maks ${geofence.targetTilok.radiusMeter} m)",
                    fontSize = 12.sp,
                    color = SiapColors.TextSecondary
                )

                TextButton(
                    onClick = { if (hasPermissions) fetchCurrentLocation() },
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text("Perbarui Lokasi GPS", color = SiapColors.Primary)
                }
            }
        }

        // Feedback Status Presensi (Loading / Success / Error)
        when (val state = submitState) {
            is UiState.Success -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = SiapCardShape,
                    colors = CardDefaults.cardColors(containerColor = SiapColors.Success.copy(alpha = 0.1f))
                ) {
                    Text(
                        text = state.data.message ?: "Presensi berhasil dicatat pada ${state.data.waktu ?: "-"}",
                        color = SiapColors.Success,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
            is UiState.Error -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = SiapCardShape,
                    colors = CardDefaults.cardColors(containerColor = SiapColors.Danger.copy(alpha = 0.1f))
                ) {
                    Text(
                        text = state.message,
                        color = SiapColors.Danger,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
            else -> Unit
        }

        Spacer(modifier = Modifier.weight(1f))

        // Tombol Utama Presensi Masuk
        Button(
            onClick = { viewModel.kirimPresensi(jenis = "masuk", fotoBase64 = fotoBase64) },
            enabled = geofence.dalamRadius && submitState !is UiState.Loading,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = SiapCardShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = SiapColors.Primary,
                disabledContainerColor = SiapColors.Border
            )
        ) {
            if (submitState is UiState.Loading) {
                CircularProgressIndicator(
                    color = Color.White,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(22.dp)
                )
            } else {
                Text(
                    text = "Absen Masuk",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Alternatif jika berada di luar radius Tilok
        if (geofence.jarakMeter != null && !geofence.dalamRadius) {
            OutlinedButton(
                onClick = onNavigateToPdt,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = SiapCardShape
            ) {
                Text("Gunakan Presensi Luar Tilok (PDT)", color = SiapColors.Warning)
            }
        }
    }
}
