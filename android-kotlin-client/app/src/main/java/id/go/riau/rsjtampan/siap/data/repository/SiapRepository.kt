package id.go.riau.rsjtampan.siap.data.repository

import id.go.riau.rsjtampan.siap.data.local.TokenManager
import id.go.riau.rsjtampan.siap.data.model.JadwalResponse
import id.go.riau.rsjtampan.siap.data.model.LoginRequest
import id.go.riau.rsjtampan.siap.data.model.LoginResponse
import id.go.riau.rsjtampan.siap.data.model.PdtRequest
import id.go.riau.rsjtampan.siap.data.model.PdtResponse
import id.go.riau.rsjtampan.siap.data.model.PresensiRequest
import id.go.riau.rsjtampan.siap.data.model.PresensiResponse
import id.go.riau.rsjtampan.siap.data.model.TitikLokasiResponse
import id.go.riau.rsjtampan.siap.data.remote.SiapApiService
import org.json.JSONObject
import retrofit2.Response

class SiapRepository(
    private val apiService: SiapApiService,
    private val tokenManager: TokenManager
) {

    suspend fun login(nip: String, password: String): Result<LoginResponse> = safeApiCall {
        apiService.login(LoginRequest(nip = nip.trim(), password = password))
    }.onSuccess { response ->
        tokenManager.saveSession(response.token, response.user)
    }

    suspend fun getTitikLokasi(): Result<TitikLokasiResponse> = safeApiCall {
        apiService.getTitikLokasi()
    }

    suspend fun submitPresensi(
        jenis: String,
        latitude: Double,
        longitude: Double,
        fotoBase64: String
    ): Result<PresensiResponse> = safeApiCall {
        apiService.submitPresensi(
            PresensiRequest(
                jenis = jenis,
                latitude = latitude,
                longitude = longitude,
                foto = fotoBase64
            )
        )
    }

    suspend fun getJadwal(bulan: Int, tahun: Int): Result<JadwalResponse> = safeApiCall {
        apiService.getJadwal(bulan = bulan, tahun = tahun)
    }

    suspend fun submitPdt(
        alasan: String,
        keterangan: String,
        fotoBase64: String,
        latitude: Double,
        longitude: Double
    ): Result<PdtResponse> = safeApiCall {
        apiService.submitPdt(
            PdtRequest(
                alasan = alasan,
                keterangan = keterangan,
                foto = fotoBase64,
                latitude = latitude,
                longitude = longitude
            )
        )
    }

    fun logout() {
        tokenManager.clearSession()
    }

    private suspend fun <T> safeApiCall(call: suspend () -> Response<T>): Result<T> {
        return try {
            val response = call()
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    Result.success(body)
                } else {
                    Result.failure(Exception("Respons server kosong."))
                }
            } else {
                val errorMessage = parseErrorMessage(response.errorBody()?.string(), response.code())
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Gagal terhubung ke server."))
        }
    }

    private fun parseErrorMessage(rawError: String?, statusCode: Int): String {
        if (!rawError.isNullOrBlank()) {
            try {
                val json = JSONObject(rawError)
                if (json.has("message")) return json.getString("message")
                if (json.has("error")) return json.getString("error")
            } catch (_: Exception) {
                // Abaikan jika bukan JSON
            }
        }
        return when (statusCode) {
            401 -> "Sesi berakhir atau NIP/Kata sandi salah."
            403 -> "Anda tidak memiliki izin akses."
            404 -> "Endpoint atau data tidak ditemukan."
            in 500..599 -> "Server sedang mengalami gangguan ($statusCode)."
            else -> "Terjadi kesalahan jaringan ($statusCode)."
        }
    }
}
