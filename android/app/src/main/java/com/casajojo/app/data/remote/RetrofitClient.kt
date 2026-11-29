package com.casajojo.app.data.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    // Registro básico de solicitudes HTTP.
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BASIC
    }

    // Configuración del cliente HTTP.
    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    // Construcción de Retrofit según la URL.
    private fun buildRetrofit(baseUrl: String): Retrofit =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    // Microservicio de menú.
    val menuApi: MenuApiService by lazy {
        buildRetrofit(ApiConfig.MS_MENU_BASE_URL)
            .create(MenuApiService::class.java)
    }

    // Microservicio de clientes y pedidos.
    val pedidoApi: PedidoApiService by lazy {
        buildRetrofit(ApiConfig.MS_PEDIDO_BASE_URL)
            .create(PedidoApiService::class.java)
    }

    // API externa de recetas.
    val externalApi: ExternalApiService by lazy {
        buildRetrofit(ApiConfig.EXTERNAL_API_BASE_URL)
            .create(ExternalApiService::class.java)
    }
}