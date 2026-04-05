package com.devid_cda.feedarticlecomposeversion.utils

import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import retrofit2.Invocation
import java.lang.reflect.Method
import javax.inject.Inject

class AuthInterceptor @Inject constructor(private val myPrefs: MyPrefs) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest: Request = chain.request()
        val requireAuth = requiresAuthentication(originalRequest)

        val requestBuilder: Request.Builder = originalRequest.newBuilder().apply {
            if (requireAuth) {
                val authToken = myPrefs.getToken()
                if (!authToken.isNullOrEmpty()) {
                    addHeader("Authorization", "Bearer $authToken")
                }
            }
        }

        val modifiedRequest = requestBuilder.build()
        return chain.proceed(modifiedRequest)
    }

    private fun requiresAuthentication(request: Request): Boolean {
        val method: Method? = request.tag(Invocation::class.java)?.method()
        return method?.isAnnotationPresent(RequiresAuth::class.java) == true
    }
}