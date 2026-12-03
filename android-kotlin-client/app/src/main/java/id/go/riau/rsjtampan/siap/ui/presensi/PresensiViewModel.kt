package id.go.riau.rsjtampan.siap.ui.presensi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import id.go.riau.rsjtampan.siap.data.model.PresensiResponse
import id.go.riau.rsjtampan.siap.data.model.TitikLokasiResponse
import id.go.riau.rsjtampan.siap.data.repository.SiapRepository
import id.go.riau.rsjtampan.siap.ui.state.UiState
import id.go.riau.rsjtampan.siap.util.LocationUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class GeofenceStatus(
    val targetTilok: TitikLokasiResponse = TitikLokasiResponse(
        latitude = LocationUtils.DEFAULT_RSJ_LAT,
        longitude = LocationUtils.DEFAULT_RSJ_LNG,
        radiusMeter = LocationUtils.DEFAULT_RADIUS_METER
    ),
    val userLat: Double? = null,
    val userLng: Double? = null,
    val jarakMeter: Float? = null,
    val dalamRadius: Boolean = false
)

class PresensiViewModel(
    private val repository: SiapRepository
) : ViewModel() {

    private val _geofenceState = MutableStateFlow(GeofenceStatus())
    val geofenceState: StateFlow<GeofenceStatus> = _geofenceState.asStateFlow()

    private val _submitState = MutableStateFlow<UiState<PresensiResponse>>(UiState.Idle)
    val submitState: StateFlow<UiState<PresensiResponse>> = _submitState.asStateFlow()

    init {
        muatTitikLokasi()
    }

    fun muatTitikLokasi() {
        viewModelScope.launch {
            repository.getTitikLokasi().onSuccess { tilok ->
                val current = _geofenceState.value
                _geofenceState.value = current.copy(targetTilok = tilok)
                if (current.userLat != null && current.userLng != null) {
                    perbaruiLokasiPegawai(current.userLat, current.userLng)
                }
            }
        }
    }

    fun perbaruiLokasiPegawai(lat: Double, lng: Double) {
        val tilok = _geofenceState.value.targetTilok
        val jarak = LocationUtils.hitungJarakKeRsjMeter(
            userLat = lat,
            userLng = lng,
            targetLat = tilok.latitude,
            targetLng = tilok.longitude
        )
        val sah = LocationUtils.isDalamRadius(jarak, tilok.radiusMeter)

        _geofenceState.value = _geofenceState.value.copy(
            userLat = lat,
            userLng = lng,
            jarakMeter = jarak,
            dalamRadius = sah
        )
    }

    fun kirimPresensi(jenis: String, fotoBase64: String) {
        val geo = _geofenceState.value
        val lat = geo.userLat
        val lng = geo.userLng

        if (lat == null || lng == null) {
            _submitState.value = UiState.Error("Koordinat GPS belum ditemukan. Pastikan GPS aktif.")
            return
        }
        if (!geo.dalamRadius) {
            _submitState.value = UiState.Error(
                "Anda berada di luar radius RSJ (${LocationUtils.formatJarak(geo.jarakMeter ?: 0f)}). Gunakan menu PDT."
            )
            return
        }
        if (fotoBase64.isBlank()) {
            _submitState.value = UiState.Error("Foto selfie wajib diambil sebelum presensi.")
            return
        }

        _submitState.value = UiState.Loading
        viewModelScope.launch {
            repository.submitPresensi(
                jenis = jenis,
                latitude = lat,
                longitude = lng,
                fotoBase64 = fotoBase64
            ).onSuccess { response ->
                _submitState.value = UiState.Success(response)
            }.onFailure { error ->
                _submitState.value = UiState.Error(error.message ?: "Gagal mengirim presensi.")
            }
        }
    }

    fun resetSubmitState() {
        _submitState.value = UiState.Idle
    }

    class Factory(private val repository: SiapRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return PresensiViewModel(repository) as T
        }
    }
}
