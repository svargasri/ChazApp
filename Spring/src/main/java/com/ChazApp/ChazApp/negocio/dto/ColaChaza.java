package com.ChazApp.ChazApp.negocio.dto;

import java.util.List;

/** Cola de una chaza para el vendedor (CU-02): pendientes, listos y rechazados. */
public record ColaChaza(
        Long chazaId,
        String chazaNombre,
        List<PedidoCola> pendientes,
        List<PedidoCola> listos,
        List<PedidoCola> rechazados) {
}
