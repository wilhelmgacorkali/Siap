package id.go.riau.rsjtampan.siap.data.remote

import id.go.riau.rsjtampan.siap.data.local.TokenManager
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Interceptor OkHttp untuk menyisipkan header Authorization: Bearer <token>
 * pada setiap request API yang membutuhkan autentikasi.
 */
class AuthInterceptor(
    private val tokenManager: TokenManager
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val token = tokenManager.getToken()

        val requestBuilder = originalRequest.newBuilder()
            .header("Accept", "application/json")

        if (!token.isNullOrBlank()) {
            requestBuilder.header("Authorization", "Bearer $token")
        }

        return chain.proceed(requestBuilder.build())
    }
}
