package com.ChazApp.ChazApp.persistencia.entidad;

/**
 * Estados de un pedido y sus transiciones válidas:
 * RECIBIDO -> EN_PREPARACION -> LISTO -> ENTREGADO; RECIBIDO también puede terminar en RECHAZADO.
 * CU-01 crea el pedido en RECIBIDO; CU-02 lo avanza sin saltos hasta LISTO.
 * El paso a ENTREGADO solo ocurre en CU-03 validando el PIN (Pedido.entregar),
 * por eso no forma parte de siguiente().
 */
public enum EstadoPedido {
    RECIBIDO("Recibido"),
    EN_PREPARACION("En preparación"),
    LISTO("Listo para recoger"),
    ENTREGADO("Entregado"),
    RECHAZADO("Rechazado");

    private final String etiqueta;

    EstadoPedido(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    /** true si el pedido todavía está en la cola de pendientes del vendedor. */
    public boolean esPendiente() {
        return this == RECIBIDO || this == EN_PREPARACION;
    }

    /** Siguiente estado que el vendedor puede asignar, o null si ya no puede avanzar sin el PIN. */
    public EstadoPedido siguiente() {
        return switch (this) {
            case RECIBIDO -> EN_PREPARACION;
            case EN_PREPARACION -> LISTO;
            case LISTO, ENTREGADO, RECHAZADO -> null;
        };
    }

    /** true si se puede pasar de este estado al destino sin saltos inválidos. */
    public boolean puedeAvanzarA(EstadoPedido destino) {
        return destino != null && destino == siguiente();
    }
}
