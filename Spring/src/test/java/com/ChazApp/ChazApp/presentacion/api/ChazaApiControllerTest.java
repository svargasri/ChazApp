package com.ChazApp.ChazApp.presentacion.api;

import com.ChazApp.ChazApp.negocio.dto.PedidoCola;
import com.ChazApp.ChazApp.negocio.servicio.ColaService;
import com.ChazApp.ChazApp.negocio.servicio.DisponibilidadService;
import com.ChazApp.ChazApp.negocio.servicio.MenuService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ChazaApiControllerTest {

    private ColaService colaService;
    private MockMvc mvc;

    @BeforeEach
    void preparar() {
        MenuService menuService = mock(MenuService.class);
        colaService = mock(ColaService.class);
        DisponibilidadService disponibilidadService = mock(DisponibilidadService.class);
        mvc = MockMvcBuilders.standaloneSetup(
                        new ChazaApiController(menuService, colaService, disponibilidadService))
                .setControllerAdvice(new ManejadorErroresApi())
                .build();
    }

    @Test
    @DisplayName("El vendedor puede rechazar un pedido recibido y devolver su nuevo estado")
    void rechazaPedido() throws Exception {
        when(colaService.rechazar(3L, 7L)).thenReturn(new PedidoCola(
                7L, "Ana", LocalDateTime.of(2026, 12, 1, 12, 0), "Rechazado", "RECHAZADO",
                null, null, false, false, List.of(), 0));

        mvc.perform(post("/api/chazas/3/pedidos/7/rechazar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.estadoCodigo").value("RECHAZADO"));

        verify(colaService).rechazar(3L, 7L);
    }

    @Test
    @DisplayName("El rechazo no acepta GET; evita cambiar el estado mediante navegación")
    void rechazoNoAdmiteGet() throws Exception {
        mvc.perform(get("/api/chazas/3/pedidos/7/rechazar"))
                .andExpect(status().isMethodNotAllowed());
    }
}
