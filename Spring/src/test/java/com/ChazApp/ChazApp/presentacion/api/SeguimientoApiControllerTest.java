package com.ChazApp.ChazApp.presentacion.api;

import com.ChazApp.ChazApp.negocio.dto.SeguimientoPedido;
import com.ChazApp.ChazApp.negocio.dto.SeguimientoPedido.ItemSeguimiento;
import com.ChazApp.ChazApp.negocio.excepcion.RecursoNoEncontradoException;
import com.ChazApp.ChazApp.negocio.servicio.SeguimientoPedidoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** CU-06-HU-01 por HTTP: GET /api/pedidos/seguimiento/{token}. */
class SeguimientoApiControllerTest {

    private SeguimientoPedidoService servicio;
    private MockMvc mvc;

    @BeforeEach
    void preparar() {
        servicio = mock(SeguimientoPedidoService.class);
        mvc = MockMvcBuilders.standaloneSetup(new SeguimientoApiController(servicio))
                .setControllerAdvice(new ManejadorErroresApi())
                .build();
    }

    @Test
    @DisplayName("200 con el estado más reciente del pedido")
    void consultaExitosa() throws Exception {
        when(servicio.consultar("token-ana")).thenReturn(new SeguimientoPedido(
                7L, "Burritos UNAL", "Listo para recoger", "LISTO", "0427",
                LocalDateTime.of(2026, 12, 1, 12, 0), null,
                List.of(new ItemSeguimiento("Burrito de Lomo", 2))));

        mvc.perform(get("/api/pedidos/seguimiento/token-ana"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.chazaNombre").value("Burritos UNAL"))
                .andExpect(jsonPath("$.estado").value("Listo para recoger"))
                .andExpect(jsonPath("$.estadoCodigo").value("LISTO"))
                .andExpect(jsonPath("$.pin").value("0427"))
                .andExpect(jsonPath("$.items[0].producto").value("Burrito de Lomo"))
                .andExpect(jsonPath("$.items[0].cantidad").value(2));
    }

    @Test
    @DisplayName("404 con mensaje legible si el token no existe")
    void tokenInexistente() throws Exception {
        when(servicio.consultar("no-existe"))
                .thenThrow(new RecursoNoEncontradoException("No se encontró el pedido solicitado."));

        mvc.perform(get("/api/pedidos/seguimiento/no-existe"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje").value("No se encontró el pedido solicitado."));
    }
}
