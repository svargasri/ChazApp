package com.ChazApp.ChazApp.persistencia.repositorio;

import com.ChazApp.ChazApp.persistencia.entidad.Vendedor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VendedorRepository extends JpaRepository<Vendedor, Long> {

    /** El usuario no distingue mayúsculas para que "Burritos" y "burritos" sean la misma cuenta. */
    Optional<Vendedor> findByUsuarioIgnoreCase(String usuario);
}
