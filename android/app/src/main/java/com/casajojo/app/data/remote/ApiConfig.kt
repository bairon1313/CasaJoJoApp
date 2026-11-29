package com.casajojo.app.data.remote

object ApiConfig {
    // 10.0.2.2 apunta al localhost de tu PC desde el emulador de Android Studio.
    const val MS_MENU_BASE_URL = "http://10.0.2.2:8081/"
    const val MS_CLIENTES_BASE_URL = "http://10.0.2.2:8082/"

    // API REST externa pública (sin interferir con los microservicios propios)
    const val EXTERNAL_API_BASE_URL = "https://dummyjson.com/"
}