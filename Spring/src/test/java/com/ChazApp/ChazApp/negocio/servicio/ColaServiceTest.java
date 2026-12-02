package com.ChazApp.ChazApp.negocio.servicio;

import com.ChazApp.ChazApp.negocio.dto.PedidoCola;
import com.ChazApp.ChazApp.negocio.excepcion.PedidoInvalidoException;
import com.ChazApp.ChazApp.persistencia.entidad.Chaza;
import com.ChazApp.ChazApp.persistencia.entidad.Pedido;
import com.ChazApp.ChazApp.persistencia.repositorio.ChazaRepository;
import com.ChazApp.ChazApp.persistencia.repositorio.PedidoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.BeanUtils;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ColaServiceTest {

    @Mock
    private ChazaRepository chazaRepository;
    @Mock
    private PedidoRepository pedidoRepository;
    @Mock
    private PinService pinService;
    @Mock
    private Clock clock;

    private ColaService servicio;
    private Pedido pedido;

    @BeforeEach
    void preparar() {
        servicio = new ColaService(chazaRepository, pedidoRepository, pinService, clock);
        Chaza chaza = BeanUtils.instantiateClass(Chaza.class);
        ReflectionTestUtils.setField(chaza, "id", 3L);
        ReflectionTestUtils.setField(chaza, "nombre", "Burritos UNAL");
        pedido = new Pedido(chaza, "Ana", LocalDateTime.of(2026, 12, 1, 12, 0), "token-ana");
        ReflectionTestUtils.setField(pedido, "id", 7L);
        when(pedidoRepository.findById(7L)).thenReturn(Optional.of(pedido));
    }

    @Test
    @DisplayName("Rechaza el pedido recibido y conserva el nuevo estado")
    void rechazaPedidoRecibido() {
        when(pedidoRepository.save(pedido)).thenReturn(pedido);

        PedidoCola resultado = servicio.rechazar(3L, 7L);

        assertEquals("RECHAZADO", resultado.estadoCodigo());
        assertEquals("Rechazado", resultado.estado());
        verify(pedidoRepository).save(pedido);
    }

    @Test
    @DisplayName("No permite rechazar un pedido que ya está en preparación")
    void noRechazaPedidoEnPreparacion() {
        pedido.iniciarPreparacion();

        assertThrows(PedidoInvalidoException.class, () -> servicio.rechazar(3L, 7L));
    }
}
