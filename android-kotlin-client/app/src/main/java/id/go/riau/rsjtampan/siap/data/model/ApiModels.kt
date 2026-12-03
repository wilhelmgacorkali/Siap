package id.go.riau.rsjtampan.siap.data.model

import com.google.gson.annotations.SerializedName

// --- 1. LOGIN ---
data class LoginRequest(
    @SerializedName("nip") val nip: String,
    @SerializedName("password") val password: String
)

data class UserDto(
    @SerializedName("nip") val nip: String,
    @SerializedName("nama") val nama: String,
    @SerializedName("role") val role: String
)

data class LoginResponse(
    @SerializedName("token") val token: String,
    @SerializedName("user") val user: UserDto
)

// --- 2. TITIK LOKASI (GEOFENCE) ---
data class TitikLokasiResponse(
    @SerializedName("latitude") val latitude: Double,
    @SerializedName("longitude") val longitude: Double,
    @SerializedName("radius_meter") val radiusMeter: Int
)

// --- 3. PRESENSI REGULER / DORDING ---
data class PresensiRequest(
    @SerializedName("jenis") val jenis: String, // contoh: "masuk", "pulang", "dording"
    @SerializedName("latitude") val latitude: Double,
    @SerializedName("longitude") val longitude: Double,
    @SerializedName("foto") val foto: String // Base64 atau path/URL hasil upload
)

data class PresensiResponse(
    @SerializedName("status") val status: String? = null,
    @SerializedName("message") val message: String? = null,
    @SerializedName("waktu") val waktu: String? = null,
    @SerializedName("jarak_meter") val jarakMeter: Double? = null
)

// --- 4. JADWAL DINAS ---
data class JadwalItem(
    @SerializedName("tanggal") val tanggal: String,
    @SerializedName("kode_shift") val kodeShift: String,
    @SerializedName("nama_shift") val namaShift: String? = null,
    @SerializedName("jam_masuk") val jamMasuk: String? = null,
    @SerializedName("jam_pulang") val jamPulang: String? = null,
    @SerializedName("dording") val dording: Boolean = false
)

data class JadwalResponse(
    @SerializedName("bulan") val bulan: Int,
    @SerializedName("tahun") val tahun: Int,
    @SerializedName("data") val data: List<JadwalItem> = emptyList()
)

// --- 5. PRESENSI DI LUAR TILOK (PDT) ---
data class PdtRequest(
    @SerializedName("alasan") val alasan: String,
    @SerializedName("keterangan") val keterangan: String,
    @SerializedName("foto") val foto: String,
    @SerializedName("latitude") val latitude: Double,
    @SerializedName("longitude") val longitude: Double
)

data class PdtResponse(
    @SerializedName("status") val status: String? = null,
    @SerializedName("message") val message: String? = null,
    @SerializedName("id_pdt") val idPdt: String? = null
)
