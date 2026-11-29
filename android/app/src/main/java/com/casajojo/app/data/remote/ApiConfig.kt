package com.casajojo.app.data.remote

object ApiConfig {

    // Gateway desplegado en AWS.
    const val GATEWAY_BASE_URL = "http://100.63.1.223:8080/"

    // Microservicios propios.
    const val MS_MENU_BASE_URL = GATEWAY_BASE_URL
    const val MS_PEDIDO_BASE_URL = GATEWAY_BASE_URL

    // API externa de recetas.
    const val EXTERNAL_API_BASE_URL = "https://dummyjson.com/"

}