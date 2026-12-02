package com.ChazApp.ChazApp.presentacion.api;

import com.ChazApp.ChazApp.persistencia.entidad.Chaza;
import com.ChazApp.ChazApp.persistencia.entidad.Pedido;
import com.ChazApp.ChazApp.persistencia.repositorio.ChazaRepository;
import com.ChazApp.ChazApp.persistencia.repositorio.PedidoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class RechazoPedidoIntegracionTest {

    private MockMvc mvc;
    @Autowired
    private WebApplicationContext webApplicationContext;
    @Autowired
    private ChazaRepository chazaRepository;
    @Autowired
    private PedidoRepository pedidoRepository;

    @BeforeEach
    void preparar() {
        mvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
    }

    @Test
    @DisplayName("El rechazo HTTP persiste el estado y lo devuelve en la cola y en el seguimiento")
    void rechazaPedidoDesdeCola() throws Exception {
        Chaza chaza = chazaRepository.findAll().get(0);
        String token = UUID.randomUUID().toString();
        Pedido pedido = pedidoRepository.saveAndFlush(
                new Pedido(chaza, "Estudiante de prueba", LocalDateTime.now(), token));

        mvc.perform(get("/api/chazas/{chazaId}/cola", chaza.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pendientes[?(@.id == " + pedido.getId() + ")]").exists());

        mvc.perform(post("/api/chazas/{chazaId}/pedidos/{pedidoId}/rechazar",
                        chaza.getId(), pedido.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estadoCodigo").value("RECHAZADO"));

        mvc.perform(get("/api/chazas/{chazaId}/cola", chaza.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pendientes[?(@.id == " + pedido.getId() + ")]").doesNotExist())
                .andExpect(jsonPath("$.rechazados[?(@.id == " + pedido.getId()
                        + ")].estadoCodigo").value("RECHAZADO"));

        mvc.perform(get("/api/pedidos/seguimiento/{token}", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estadoCodigo").value("RECHAZADO"));
    }
}
