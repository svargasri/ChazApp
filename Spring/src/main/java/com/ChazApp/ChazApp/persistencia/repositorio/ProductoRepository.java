package com.ChazApp.ChazApp.persistencia.repositorio;

import com.ChazApp.ChazApp.persistencia.entidad.Producto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductoRepository extends JpaRepository<Producto, Long> {

    List<Producto> findByChaza_IdOrderByIdAsc(Long chazaId);

    long countByChaza_IdAndDisponibleTrue(Long chazaId);

    /** Productos visibles en el menú (no retirados), en orden de creación. */
    List<Producto> findByChaza_IdAndEliminadoFalseOrderByIdAsc(Long chazaId);

    long countByChaza_IdAndDisponibleTrueAndEliminadoFalse(Long chazaId);

    /** CU-07: una categoría solo se puede eliminar si ya no tiene productos activos. */
    boolean existsByCategoria_IdAndEliminadoFalse(Long categoriaId);
}
