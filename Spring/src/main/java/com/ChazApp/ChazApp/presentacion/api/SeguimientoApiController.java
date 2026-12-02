package com.ChazApp.ChazApp.presentacion.api;

import com.ChazApp.ChazApp.negocio.dto.SeguimientoPedido;
import com.ChazApp.ChazApp.negocio.servicio.SeguimientoPedidoService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pedidos/seguimiento")
public class SeguimientoApiController {

    private final SeguimientoPedidoService seguimientoService;

    public SeguimientoApiController(SeguimientoPedidoService seguimientoService) {
        this.seguimientoService = seguimientoService;
    }

    @GetMapping("/{token}")
    public SeguimientoPedido consultar(@PathVariable String token) {
        return seguimientoService.consultar(token);
    }
}
