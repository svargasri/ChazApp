package com.ChazApp.ChazApp.negocio.servicio;

import com.ChazApp.ChazApp.negocio.dto.ColaChaza;
import com.ChazApp.ChazApp.negocio.dto.PedidoCola;
import com.ChazApp.ChazApp.negocio.dto.PedidoCola.ItemCola;
import com.ChazApp.ChazApp.negocio.excepcion.PedidoInvalidoException;
import com.ChazApp.ChazApp.negocio.excepcion.RecursoNoEncontradoException;
import com.ChazApp.ChazApp.persistencia.entidad.Chaza;
import com.ChazApp.ChazApp.persistencia.entidad.EstadoPedido;
import com.ChazApp.ChazApp.persistencia.entidad.Pedido;
import com.ChazApp.ChazApp.persistencia.repositorio.ChazaRepository;
import com.ChazApp.ChazApp.persistencia.repositorio.PedidoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

/** CU-02: cola y transiciones previas a la entrega. */
@Service
public class ColaService {

    private static final List<EstadoPedido> PENDIENTES =
            List.of(EstadoPedido.RECIBIDO, EstadoPedido.EN_PREPARACION);
    private final ChazaRepository chazaRepository;
    private final PedidoRepository pedidoRepository;
    private final PinService pinService;
    private final Clock clock;

    public ColaService(ChazaRepository chazaRepository,
                       PedidoRepository pedidoRepository,
                       PinService pinService,
                       Clock clock) {
        this.chazaRepository = chazaRepository;
        this.pedidoRepository = pedidoRepository;
        this.pinService = pinService;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public ColaChaza consultarCola(Long chazaId) {
        Chaza chaza = buscarChaza(chazaId);
        List<PedidoCola> pendientes = pedidoRepository
                .findByChaza_IdAndEstadoInOrderByFechaHoraAsc(chazaId, PENDIENTES)
                .stream().map(this::aPedidoCola).toList();
        List<PedidoCola> listos = pedidoRepository
                .findByChaza_IdAndEstadoOrderByFechaHoraDesc(chazaId, EstadoPedido.LISTO)
                .stream().map(this::aPedidoCola).toList();
        List<PedidoCola> rechazados = pedidoRepository
                .findByChaza_IdAndEstadoOrderByFechaHoraDesc(chazaId, EstadoPedido.RECHAZADO)
                .stream().map(this::aPedidoCola).toList();
        return new ColaChaza(chaza.getId(), chaza.getNombre(), pendientes, listos, rechazados);
    }

    @Transactional
    public PedidoCola avanzarEstado(Long chazaId, Long pedidoId) {
        Pedido pedido = buscarPedidoDeChaza(chazaId, pedidoId);
        try {
            if (pedido.getEstado() == EstadoPedido.RECIBIDO) pedido.iniciarPreparacion();
            else if (pedido.getEstado() == EstadoPedido.EN_PREPARACION)
                pedido.marcarListo(pinService.generarPinUnico(), LocalDateTime.now(clock));
            else throw new PedidoInvalidoException("El pedido ya no puede avanzar sin validar el PIN.");
        } catch (IllegalStateException ex) {
            throw new PedidoInvalidoException(ex.getMessage());
        }
        return aPedidoCola(pedidoRepository.save(pedido));
    }

    @Transactional
    public PedidoCola marcarListo(Long chazaId, Long pedidoId) {
        Pedido pedido = buscarPedidoDeChaza(chazaId, pedidoId);
        try {
            pedido.marcarListo(pinService.generarPinUnico(), LocalDateTime.now(clock));
        } catch (IllegalStateException ex) {
            throw new PedidoInvalidoException(ex.getMessage());
        }
        return aPedidoCola(pedidoRepository.save(pedido));
    }

    @Transactional
    public PedidoCola rechazar(Long chazaId, Long pedidoId) {
        Pedido pedido = buscarPedidoDeChaza(chazaId, pedidoId);
        try {
            pedido.rechazar();
        } catch (IllegalStateException ex) {
            throw new PedidoInvalidoException(ex.getMessage());
        }
        return aPedidoCola(pedidoRepository.save(pedido));
    }

    private Chaza buscarChaza(Long chazaId) {
        return chazaRepository.findById(chazaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("La chaza " + chazaId + " no existe."));
    }

    private Pedido buscarPedidoDeChaza(Long chazaId, Long pedidoId) {
        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("El pedido " + pedidoId + " no existe."));
        if (!pedido.getChaza().getId().equals(chazaId))
            throw new RecursoNoEncontradoException("El pedido no pertenece a esta chaza.");
        return pedido;
    }

    private PedidoCola aPedidoCola(Pedido pedido) {
        EstadoPedido estado = pedido.getEstado();
        String siguiente = estado == EstadoPedido.RECIBIDO ? EstadoPedido.EN_PREPARACION.getEtiqueta()
                : estado == EstadoPedido.EN_PREPARACION ? EstadoPedido.LISTO.getEtiqueta() : null;
        String siguienteCodigo = estado == EstadoPedido.RECIBIDO ? EstadoPedido.EN_PREPARACION.name()
                : estado == EstadoPedido.EN_PREPARACION ? EstadoPedido.LISTO.name() : null;
        return new PedidoCola(pedido.getId(), pedido.getNombreEstudiante(), pedido.getFechaHora(),
                estado.getEtiqueta(), estado.name(), siguiente, siguienteCodigo,
                estado == EstadoPedido.RECIBIDO, estado == EstadoPedido.EN_PREPARACION,
                pedido.getItems().stream().map(i -> new ItemCola(i.getNombreProducto(), i.getCantidad())).toList(),
                pedido.getTotal());
    }
}
