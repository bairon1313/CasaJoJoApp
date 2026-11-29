package com.casajojo.app.model

enum class EstadoPedido(val etiqueta: String, val etiquetaCorta: String, val paso: Int) {
    RECIBIDO("Recibido", "Recibidos", 1),
    EN_PREPARACION("En Preparación", "En Prep.", 2),
    LISTO("Listo para retiro", "Listos", 3),
    ENTREGADO("Entregado", "Entregados", 4);

    fun siguienteEstado(): EstadoPedido? = when (this) {
        RECIBIDO -> EN_PREPARACION
        EN_PREPARACION -> LISTO
        LISTO -> ENTREGADO
        ENTREGADO -> null
    }

    fun estadoAnterior(): EstadoPedido? = when (this) {
        RECIBIDO -> null
        EN_PREPARACION -> RECIBIDO
        LISTO -> EN_PREPARACION
        ENTREGADO -> LISTO
    }
}