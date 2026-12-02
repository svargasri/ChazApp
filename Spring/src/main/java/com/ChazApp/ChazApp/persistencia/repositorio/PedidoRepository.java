package com.ChazApp.ChazApp.persistencia.repositorio;

import com.ChazApp.ChazApp.persistencia.entidad.EstadoPedido;
import com.ChazApp.ChazApp.persistencia.entidad.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    /** Cola de la chaza: pedidos pendientes ordenados por hora de llegada (CU-02-HU-01). */
    List<Pedido> findByChaza_IdAndEstadoInOrderByFechaHoraAsc(Long chazaId, List<EstadoPedido> estados);

    /** Pedidos ya listos para recoger, los más recientes primero. */
    List<Pedido> findByChaza_IdAndEstadoOrderByFechaHoraDesc(Long chazaId, EstadoPedido estado);

    /** CU-06: el estudiante consulta su pedido con el token privado que recibió al confirmarlo. */
    Optional<Pedido> findByTokenSeguimiento(String tokenSeguimiento);

    /** CU-03: pedido de la chaza que se reclama con el PIN. */
    Optional<Pedido> findByChaza_IdAndPinAndEstado(Long chazaId, String pin, EstadoPedido estado);

    boolean existsByPinAndEstado(String pin, EstadoPedido estado);

    /**
     * true si el PIN está en uso por un pedido que espera ser reclamado.
     * Los PIN de pedidos ya entregados se pueden reutilizar.
     */
    default boolean existsByPin(String pin) {
        return existsByPinAndEstado(pin, EstadoPedido.LISTO);
    }
}
