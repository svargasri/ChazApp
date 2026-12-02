package com.ChazApp.ChazApp.negocio.servicio;

import com.ChazApp.ChazApp.negocio.dto.SeguimientoPedido;
import com.ChazApp.ChazApp.negocio.excepcion.RecursoNoEncontradoException;
import com.ChazApp.ChazApp.persistencia.entidad.Chaza;
import com.ChazApp.ChazApp.persistencia.entidad.Pedido;
import com.ChazApp.ChazApp.persistencia.entidad.Producto;
import com.ChazApp.ChazApp.persistencia.repositorio.PedidoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.BeanUtils;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

/** CU-06-HU-01: el estudiante consulta el estado más reciente de su pedido. */
@ExtendWith(MockitoExtension.class)
class SeguimientoPedidoServiceTest {

    private static final LocalDateTime HORA_PEDIDO = LocalDateTime.of(2026, 12, 1, 12, 0);

    @Mock
    private PedidoRepository pedidoRepository;

    private SeguimientoPedidoService servicio;
    private Pedido pedido;

    @BeforeEach
    void preparar() {
        servicio = new SeguimientoPedidoService(pedidoRepository);

        Chaza chaza = BeanUtils.instantiateClass(Chaza.class);
        ReflectionTestUtils.setField(chaza, "nombre", "Burritos UNAL");
        Producto burrito = new Producto(chaza, null, "Burrito de Lomo", null, 11000);

        pedido = new Pedido(chaza, "Ana", HORA_PEDIDO, "token-ana");
        ReflectionTestUtils.setField(pedido, "id", 7L);
        pedido.agregarItem(burrito, 2);
    }

    @Test
    @DisplayName("Devuelve estado, chaza e ítems del pedido sin mostrar PIN mientras no esté listo")
    void consultaPedidoRecibido() {
        when(pedidoRepository.findByTokenSeguimiento("token-ana")).thenReturn(Optional.of(pedido));

        SeguimientoPedido resultado = servicio.consultar("token-ana");

        assertEquals(7L, resultado.id());
        assertEquals("Burritos UNAL", resultado.chazaNombre());
        assertEquals("Recibido", resultado.estado());
        assertEquals("RECIBIDO", resultado.estadoCodigo());
        assertNull(resultado.pin());
        assertEquals(HORA_PEDIDO, resultado.fechaHora());
        assertEquals(1, resultado.items().size());
        assertEquals("Burrito de Lomo", resultado.items().get(0).producto());
        assertEquals(2, resultado.items().get(0).cantidad());
    }

    @Test
    @DisplayName("Refleja el estado más reciente: en preparación, todavía sin PIN")
    void consultaPedidoEnPreparacion() {
        pedido.iniciarPreparacion();
        when(pedidoRepository.findByTokenSeguimiento("token-ana")).thenReturn(Optional.of(pedido));

        SeguimientoPedido resultado = servicio.consultar("token-ana");

        assertEquals("EN_PREPARACION", resultado.estadoCodigo());
        assertEquals("En preparación", resultado.estado());
        assertNull(resultado.pin());
    }

    @Test
    @DisplayName("Cuando el pedido está listo muestra el PIN para reclamarlo")
    void consultaPedidoListoMuestraPin() {
        pedido.iniciarPreparacion();
        pedido.marcarListo("0427", HORA_PEDIDO.plusMinutes(5));
        when(pedidoRepository.findByTokenSeguimiento("token-ana")).thenReturn(Optional.of(pedido));

        SeguimientoPedido resultado = servicio.consultar("token-ana");

        assertEquals("LISTO", resultado.estadoCodigo());
        assertEquals("0427", resultado.pin());
    }

    @Test
    @DisplayName("Después de entregarlo oculta el PIN y muestra la hora de entrega")
    void consultaPedidoEntregado() {
        pedido.iniciarPreparacion();
        pedido.marcarListo("0427", HORA_PEDIDO.plusMinutes(5));
        pedido.entregar("0427", HORA_PEDIDO.plusMinutes(9));
        when(pedidoRepository.findByTokenSeguimiento("token-ana")).thenReturn(Optional.of(pedido));

        SeguimientoPedido resultado = servicio.consultar("token-ana");

        assertEquals("ENTREGADO", resultado.estadoCodigo());
        assertNull(resultado.pin());
        assertEquals(HORA_PEDIDO.plusMinutes(9), resultado.fechaEntrega());
    }

    @Test
    @DisplayName("El estudiante puede consultar el estado rechazado y no recibe PIN")
    void consultaPedidoRechazado() {
        pedido.rechazar();
        when(pedidoRepository.findByTokenSeguimiento("token-ana")).thenReturn(Optional.of(pedido));

        SeguimientoPedido resultado = servicio.consultar("token-ana");

        assertEquals("RECHAZADO", resultado.estadoCodigo());
        assertEquals("Rechazado", resultado.estado());
        assertNull(resultado.pin());
    }

    @Test
    @DisplayName("Un token que no existe lanza RecursoNoEncontradoException (HTTP 404)")
    void tokenInexistente() {
        when(pedidoRepository.findByTokenSeguimiento("no-existe")).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> servicio.consultar("no-existe"));
    }
}
