package com.casajojo.app.data.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    private fun buildRetrofit(baseUrl: String): Retrofit =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    val menuApi: MenuApiService by lazy {
        buildRetrofit(ApiConfig.MS_MENU_BASE_URL).create(MenuApiService::class.java)
    }

    val clientesApi: ClientesApiService by lazy {
        buildRetrofit(ApiConfig.MS_CLIENTES_BASE_URL).create(ClientesApiService::class.java)
    }

    val externalApi: ExternalApiService by lazy {
        buildRetrofit(ApiConfig.EXTERNAL_API_BASE_URL).create(ExternalApiService::class.java)
    }
}