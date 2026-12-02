package com.ChazApp.ChazApp.persistencia.entidad;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Línea de un pedido: producto, cantidad y precio unitario al momento de pedir.
 */
@Entity
@Table(name = "items_pedido")
public class ItemPedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pedido_id", nullable = false)
    private Pedido pedido;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "producto_id", nullable = false)
    private Producto producto;

    /** Nombre del producto al momento del pedido, para que no cambie si luego se edita el menú. */
    @Column(name = "nombre_producto", length = 100)
    private String nombreProducto;

    @Column(nullable = false)
    private int cantidad;

    @Column(name = "precio_unitario", nullable = false)
    private int precioUnitario;

    protected ItemPedido() {
        // Requerido por JPA
    }

    ItemPedido(Pedido pedido, Producto producto, int cantidad, int precioUnitario) {
        this.pedido = pedido;
        this.producto = producto;
        this.nombreProducto = producto.getNombre();
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
    }

    /** Nombre guardado; si el ítem es anterior a esta columna, usa el nombre actual del producto. */
    public String getNombreProducto() {
        return nombreProducto != null ? nombreProducto : producto.getNombre();
    }

    public int getSubtotal() {
        return cantidad * precioUnitario;
    }

    public Long getId() {
        return id;
    }

    public Producto getProducto() {
        return producto;
    }

    public int getCantidad() {
        return cantidad;
    }

    public int getPrecioUnitario() {
        return precioUnitario;
    }
}
