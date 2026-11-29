package com.casajojo.pedido.exception;

public class ServicioExternoException extends RuntimeException {

    // Excepcion para errores de servicios externos.
    public ServicioExternoException(String mensaje) {
        super(mensaje);
    }

    // Conserva la causa original del error.
    public ServicioExternoException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }

}