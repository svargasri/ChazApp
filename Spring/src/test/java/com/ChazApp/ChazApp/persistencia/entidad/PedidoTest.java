package com.ChazApp.ChazApp.persistencia.entidad;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Reglas del pedido que usan CU-02 (avanzar), CU-03 (entregar con PIN) y CU-06 (seguimiento). */
class PedidoTest {

    private static final LocalDateTime AHORA = LocalDateTime.of(2026, 12, 1, 12, 0);
    private Chaza chaza;

    @BeforeEach
    void preparar() {
        chaza = new Chaza();
        ReflectionTestUtils.setField(chaza, "nombre", "Burritos UNAL");
    }

    @Test
    @DisplayName("Un pedido nuevo queda RECIBIDO, con token de seguimiento y sin PIN")
    void pedidoNuevo() {
        Pedido pedido = new Pedido(chaza, "Ana", AHORA);

        assertEquals(EstadoPedido.RECIBIDO, pedido.getEstado());
        assertNotNull(pedido.getTokenSeguimiento());
        assertNull(pedido.getPin());
        assertNull(pedido.getFechaEntrega());
    }

    @Test
    @DisplayName("Cada pedido recibe un token de seguimiento distinto")
    void tokensDistintos() {
        Pedido uno = new Pedido(chaza, "Ana", AHORA);
        Pedido otro = new Pedido(chaza, "Ana", AHORA);

        assertNotEquals(uno.getTokenSeguimiento(), otro.getTokenSeguimiento());
    }

    @Test
    @DisplayName("Con token explícito se conserva el que envía el servicio")
    void tokenExplicito() {
        Pedido pedido = new Pedido(chaza, "Ana", AHORA, "token-fijo");

        assertEquals("token-fijo", pedido.getTokenSeguimiento());
    }

    @Test
    @DisplayName("Flujo completo: RECIBIDO -> EN_PREPARACION -> LISTO con PIN -> ENTREGADO")
    void flujoCompleto() {
        Pedido pedido = new Pedido(chaza, "Ana", AHORA);

        pedido.iniciarPreparacion();
        assertEquals(EstadoPedido.EN_PREPARACION, pedido.getEstado());

        pedido.marcarListo("0427", AHORA.plusMinutes(5));
        assertEquals(EstadoPedido.LISTO, pedido.getEstado());
        assertEquals("0427", pedido.getPin());

        pedido.entregar("0427", AHORA.plusMinutes(9));
        assertEquals(EstadoPedido.ENTREGADO, pedido.getEstado());
        assertEquals(AHORA.plusMinutes(9), pedido.getFechaEntrega());
    }

    @Test
    @DisplayName("marcarListo() no permite saltar desde RECIBIDO y no asigna PIN")
    void marcarListoSinPreparar() {
        Pedido pedido = new Pedido(chaza, "Ana", AHORA);

        assertThrows(IllegalStateException.class, () -> pedido.marcarListo("1111", AHORA));
        assertEquals(EstadoPedido.RECIBIDO, pedido.getEstado());
        assertNull(pedido.getPin());
    }

    @Test
    @DisplayName("El vendedor puede rechazar un pedido recibido y no uno en preparación")
    void rechazarPedidoRecibido() {
        Pedido pedido = new Pedido(chaza, "Ana", AHORA);

        pedido.rechazar();

        assertEquals(EstadoPedido.RECHAZADO, pedido.getEstado());
        assertNull(pedido.getPin());
        assertThrows(IllegalStateException.class, pedido::rechazar);

        Pedido enPreparacion = new Pedido(chaza, "Ana", AHORA);
        enPreparacion.iniciarPreparacion();
        assertThrows(IllegalStateException.class, enPreparacion::rechazar);
    }

    @Test
    @DisplayName("entregar() con PIN incorrecto no cambia el estado")
    void entregarPinIncorrecto() {
        Pedido pedido = pedidoListo("0427");

        assertThrows(IllegalArgumentException.class, () -> pedido.entregar("9999", AHORA));
        assertThrows(IllegalArgumentException.class, () -> pedido.entregar(null, AHORA));
        assertEquals(EstadoPedido.LISTO, pedido.getEstado());
        assertNull(pedido.getFechaEntrega());
    }

    @Test
    @DisplayName("entregar() solo aplica a pedidos LISTO")
    void entregarSinEstarListo() {
        Pedido pedido = new Pedido(chaza, "Ana", AHORA);
        pedido.iniciarPreparacion();

        assertThrows(IllegalStateException.class, () -> pedido.entregar("0427", AHORA));
    }

    @Test
    @DisplayName("Un pedido entregado no se puede volver a entregar ni avanzar")
    void entregadoEsFinal() {
        Pedido pedido = pedidoListo("0427");
        pedido.entregar("0427", AHORA);

        assertThrows(IllegalStateException.class, () -> pedido.entregar("0427", AHORA));
        assertThrows(IllegalStateException.class, () -> pedido.cambiarEstado(EstadoPedido.LISTO));
        assertFalse(EstadoPedido.ENTREGADO.esPendiente());
        assertNull(EstadoPedido.ENTREGADO.siguiente());
        assertFalse(EstadoPedido.LISTO.puedeAvanzarA(EstadoPedido.ENTREGADO));
    }

    @Test
    @DisplayName("El ítem guarda el nombre y el precio del producto al momento del pedido")
    void itemGuardaNombreYPrecio() {
        Producto producto = new Producto(chaza, null, "Burrito de Lomo", "Con papa ripio", 11000);
        Pedido pedido = new Pedido(chaza, "Ana", AHORA);
        pedido.agregarItem(producto, 2);

        producto.actualizar("Burrito de Lomo XL", "Con papa ripio", 13000, null);

        ItemPedido item = pedido.getItems().get(0);
        assertEquals("Burrito de Lomo", item.getNombreProducto());
        assertEquals(11000, item.getPrecioUnitario());
        assertEquals(22000, pedido.getTotal());
    }

    private Pedido pedidoListo(String pin) {
        Pedido pedido = new Pedido(chaza, "Ana", AHORA);
        pedido.iniciarPreparacion();
        pedido.marcarListo(pin, AHORA);
        return pedido;
    }
}
