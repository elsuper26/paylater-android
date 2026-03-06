package com.mangopay.paylater.invoice.network

import android.content.Context
import com.mangopay.paylater.invoice.utils.PreferencesManager
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ApiClient {

    private const val BASE_URL = "https://3000-ihjvfdq0jf3y1dme4l4hi-b3970bfd.us2.manus.computer/api/"

    private var apiService: ApiService? = null

    fun initialize(context: Context ) {
        if (apiService == null) {
            apiService = createApiService(context)
        }
    }

    fun getApiService(context: Context): ApiService {
        if (apiService == null) {
            initialize(context)
        }
        return apiService!!
    }

    private fun createApiService(context: Context): ApiService {
        val preferencesManager = PreferencesManager(context)

        // Logging interceptor for debugging
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        // Auth interceptor to add merchant ID header
        val authInterceptor = Interceptor { chain ->
            val originalRequest = chain.request()
            val merchantId = preferencesManager.getString(PreferencesManager.KEY_MERCHANT_ID)

            val requestBuilder = originalRequest.newBuilder()
                .addHeader("Content-Type", "application/json")
                .addHeader("Accept", "application/json")

            // Add merchant ID if available
            if (merchantId.isNotEmpty()) {
                requestBuilder.addHeader("X-Merchant-Id", merchantId)
            }

            val request = requestBuilder.build()
            chain.proceed(request)
        }

        // Build OkHttp client
        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .addInterceptor(authInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()

        // Build Retrofit instance
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        return retrofit.create(ApiService::class.java)
    }

    fun updateMerchantId(context: Context) {
        // Recreate API service with new merchant ID
        apiService = createApiService(context)
    }
}
