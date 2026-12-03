package id.go.riau.rsjtampan.siap.data.remote

import id.go.riau.rsjtampan.siap.data.model.JadwalResponse
import id.go.riau.rsjtampan.siap.data.model.LoginRequest
import id.go.riau.rsjtampan.siap.data.model.LoginResponse
import id.go.riau.rsjtampan.siap.data.model.PdtRequest
import id.go.riau.rsjtampan.siap.data.model.PdtResponse
import id.go.riau.rsjtampan.siap.data.model.PresensiRequest
import id.go.riau.rsjtampan.siap.data.model.PresensiResponse
import id.go.riau.rsjtampan.siap.data.model.TitikLokasiResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface SiapApiService {

    @POST("login")
    suspend fun login(
        @Body body: LoginRequest
    ): Response<LoginResponse>

    @GET("titik-lokasi")
    suspend fun getTitikLokasi(): Response<TitikLokasiResponse>

    @POST("presensi")
    suspend fun submitPresensi(
        @Body body: PresensiRequest
    ): Response<PresensiResponse>

    @GET("jadwal")
    suspend fun getJadwal(
        @Query("bulan") bulan: Int,
        @Query("tahun") tahun: Int
    ): Response<JadwalResponse>

    @POST("pdt")
    suspend fun submitPdt(
        @Body body: PdtRequest
    ): Response<PdtResponse>
}
