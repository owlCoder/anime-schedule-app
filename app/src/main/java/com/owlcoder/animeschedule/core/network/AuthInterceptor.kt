package com.owlcoder.animeschedule.core.network

import okhttp3.Interceptor
import okhttp3.Response

private const val MAL_HOST = "api.myanimelist.net"
private val PUBLIC_ANIME_PATH = Regex("^/v2/anime/[0-9]+$")

class AuthInterceptor(
    private val getAccessToken: () -> String?,
    private val clientId: String = ""
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        if (request.url.host != MAL_HOST) return chain.proceed(request)
        // A title's public record needs only the app's id, so it also works signed out
        // or with an expired session.
        if (clientId.isNotBlank() && request.method == "GET" && PUBLIC_ANIME_PATH.matches(request.url.encodedPath)) {
            return chain.proceed(request.newBuilder().header("X-MAL-CLIENT-ID", clientId).build())
        }
        val token = getAccessToken() ?: return chain.proceed(request)
        return chain.proceed(
            request.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        )
    }
}
