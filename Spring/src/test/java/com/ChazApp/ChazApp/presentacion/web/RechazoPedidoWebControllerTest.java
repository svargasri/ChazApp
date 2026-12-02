package com.ChazApp.ChazApp.presentacion.web;

import com.ChazApp.ChazApp.negocio.dto.PedidoCola;
import com.ChazApp.ChazApp.negocio.servicio.ColaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class RechazoPedidoWebControllerTest {

    private ColaService colaService;
    private MockMvc mvc;

    @BeforeEach
    void preparar() {
        colaService = mock(ColaService.class);
        mvc = MockMvcBuilders.standaloneSetup(new RechazoPedidoWebController(colaService)).build();
    }

    @Test
    @DisplayName("El formulario POST rechaza el pedido y regresa al panel de la misma chaza")
    void formularioRechazaPedido() throws Exception {
        when(colaService.rechazar(3L, 7L)).thenReturn(new PedidoCola(
                7L, "Ana", LocalDateTime.of(2026, 12, 1, 12, 0), "Rechazado", "RECHAZADO",
                null, null, false, false, List.of(), 0));

        mvc.perform(post("/vendedor/chazas/3/pedidos/7/rechazar"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/?modo=vendedor&chazaId=3"))
                .andExpect(flash().attribute("mensajeAccion", "El pedido #7 fue rechazado."));
    }
}
