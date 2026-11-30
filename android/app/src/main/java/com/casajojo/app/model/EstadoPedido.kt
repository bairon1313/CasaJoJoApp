package com.casajojo.app.model

enum class EstadoPedido(
    val etiqueta: String,
    val etiquetaCorta: String,
    val paso: Int
) {
    RECIBIDO("Recibido", "Recibidos", 1),
    EN_PREPARACION("En Preparación", "En Prep.", 2),
    LISTO("Listo para retiro", "Listos", 3),
    ENTREGADO("Entregado", "Entregados", 4),
    CANCELADO("Cancelado", "Cancelados", 0);

    // Permite avanzar únicamente al siguiente estado.
    fun siguienteEstado(): EstadoPedido? = when (this) {
        RECIBIDO -> EN_PREPARACION
        EN_PREPARACION -> LISTO
        LISTO -> ENTREGADO
        ENTREGADO, CANCELADO -> null
    }

    // El backend no permite retroceder estados.
    fun estadoAnterior(): EstadoPedido? = null
}