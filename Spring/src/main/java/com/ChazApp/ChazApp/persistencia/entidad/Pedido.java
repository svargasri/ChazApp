package com.ChazApp.ChazApp.persistencia.entidad;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * Pedido anticipado de un estudiante. Al crearse queda en la cola de su chaza
 * con estado RECIBIDO; la cola se ordena por fechaHora (llegada).
 * El token de seguimiento permite al estudiante consultar su pedido sin cuenta (CU-06).
 */
@Entity
@Table(name = "pedidos")
public class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "chaza_id", nullable = false)
    private Chaza chaza;

    @Column(name = "nombre_estudiante", nullable = false, length = 80)
    private String nombreEstudiante;

    @Column(name = "fecha_hora", nullable = false)
    private LocalDateTime fechaHora;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoPedido estado;

    /** Identificador privado y no predecible con el que el estudiante sigue su pedido (CU-06). */
    @Column(name = "token_seguimiento", unique = true, length = 36)
    private String tokenSeguimiento;

    /** PIN de cuatro dígitos para reclamar el pedido; se asigna al quedar LISTO (CU-03). */
    @Column(length = 4)
    private String pin;

    @Column(name = "fecha_entrega")
    private LocalDateTime fechaEntrega;

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<ItemPedido> items = new ArrayList<>();

    protected Pedido() {
        // Requerido por JPA
    }

    /** Crea el pedido con un token de seguimiento aleatorio. */
    public Pedido(Chaza chaza, String nombreEstudiante, LocalDateTime fechaHora) {
        this(chaza, nombreEstudiante, fechaHora, UUID.randomUUID().toString());
    }

    public Pedido(Chaza chaza, String nombreEstudiante, LocalDateTime fechaHora, String tokenSeguimiento) {
        this.chaza = chaza;
        this.nombreEstudiante = nombreEstudiante;
        this.fechaHora = fechaHora;
        this.tokenSeguimiento = tokenSeguimiento;
        this.estado = EstadoPedido.RECIBIDO;
    }

    /** Agrega un producto guardando el nombre y el precio vigentes al momento del pedido. */
    public void agregarItem(Producto producto, int cantidad) {
        items.add(new ItemPedido(this, producto, cantidad, producto.getPrecio()));
    }

    /** CU-02: cambia el estado al destino si la transición es válida. */
    public void cambiarEstado(EstadoPedido destino) {
        if (!estado.puedeAvanzarA(destino)) {
            String etiquetaDestino = destino == null ? "null" : destino.getEtiqueta();
            throw new IllegalStateException("No se puede pasar de " + estado.getEtiqueta()
                    + " a " + etiquetaDestino + ".");
        }
        this.estado = destino;
    }

    /** CU-02-HU-02: RECIBIDO -> EN_PREPARACION. */
    public void iniciarPreparacion() {
        cambiarEstado(EstadoPedido.EN_PREPARACION);
    }

    /** CU-06: el vendedor puede rechazar un pedido que aún no ha comenzado a preparar. */
    public void rechazar() {
        if (estado != EstadoPedido.RECIBIDO) {
            throw new IllegalStateException("Solo se puede rechazar un pedido recibido.");
        }
        this.estado = EstadoPedido.RECHAZADO;
    }

    /** CU-02-HU-03: EN_PREPARACION -> LISTO, asignando el PIN con el que se reclamará. */
    public void marcarListo(String pin, LocalDateTime ahora) {
        cambiarEstado(EstadoPedido.LISTO);
        this.pin = pin;
    }

    /** CU-03: LISTO -> ENTREGADO, solo si el PIN coincide. */
    public void entregar(String pinIngresado, LocalDateTime ahora) {
        if (estado != EstadoPedido.LISTO) {
            throw new IllegalStateException("Solo se puede entregar un pedido listo para recoger.");
        }
        if (pinIngresado == null || !pinIngresado.equals(pin)) {
            throw new IllegalArgumentException("El PIN no corresponde a este pedido.");
        }
        this.estado = EstadoPedido.ENTREGADO;
        this.fechaEntrega = ahora;
    }

    public int getTotal() {
        return items.stream().mapToInt(ItemPedido::getSubtotal).sum();
    }

    public Long getId() {
        return id;
    }

    public Chaza getChaza() {
        return chaza;
    }

    public String getNombreEstudiante() {
        return nombreEstudiante;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public EstadoPedido getEstado() {
        return estado;
    }

    public String getTokenSeguimiento() {
        return tokenSeguimiento;
    }

    public String getPin() {
        return pin;
    }

    public LocalDateTime getFechaEntrega() {
        return fechaEntrega;
    }

    public List<ItemPedido> getItems() {
        return Collections.unmodifiableList(items);
    }
}
