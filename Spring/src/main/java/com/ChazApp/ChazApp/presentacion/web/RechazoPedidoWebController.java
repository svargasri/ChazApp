package com.ChazApp.ChazApp.presentacion.web;

import com.ChazApp.ChazApp.negocio.excepcion.PedidoInvalidoException;
import com.ChazApp.ChazApp.negocio.excepcion.RecursoNoEncontradoException;
import com.ChazApp.ChazApp.negocio.servicio.ColaService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Rechazo de pedido mediante formulario POST cuando no está disponible JavaScript. */
@Controller
@RequestMapping("/vendedor/chazas/{chazaId}/pedidos/{pedidoId}")
public class RechazoPedidoWebController {

    private final ColaService colaService;

    public RechazoPedidoWebController(ColaService colaService) {
        this.colaService = colaService;
    }

    @PostMapping("/rechazar")
    public String rechazar(@PathVariable Long chazaId,
                           @PathVariable Long pedidoId,
                           RedirectAttributes redirectAttributes) {
        try {
            colaService.rechazar(chazaId, pedidoId);
            redirectAttributes.addFlashAttribute("mensajeAccion",
                    "El pedido #" + pedidoId + " fue rechazado.");
            redirectAttributes.addFlashAttribute("tipoMensajeAccion", "exito");
        } catch (PedidoInvalidoException | RecursoNoEncontradoException ex) {
            redirectAttributes.addFlashAttribute("mensajeAccion", ex.getMessage());
            redirectAttributes.addFlashAttribute("tipoMensajeAccion", "error");
        }
        return "redirect:/?modo=vendedor&chazaId=" + chazaId;
    }
}
