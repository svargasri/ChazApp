package com.ChazApp.ChazApp.persistencia;

import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MigradorRestriccionesEstadoPedidoTest {

    private JdbcTemplate jdbcTemplate;
    private MigradorRestriccionesEstadoPedido migrador;

    @BeforeEach
    void preparar() {
        JdbcDataSource dataSource = new JdbcDataSource();
        dataSource.setURL("jdbc:h2:mem:migracion_estado_" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1");
        jdbcTemplate = new JdbcTemplate(dataSource);
        jdbcTemplate.execute("""
                CREATE TABLE pedidos (
                    estado VARCHAR(20),
                    CONSTRAINT estado_pedido_legacy CHECK (
                        estado IN ('RECIBIDO', 'EN_PREPARACION', 'LISTO', 'ENTREGADO')
                    )
                )
                """);
        migrador = new MigradorRestriccionesEstadoPedido(jdbcTemplate);
    }

    @Test
    @DisplayName("Elimina la restricción CHECK heredada para permitir persistir RECHAZADO")
    void eliminaRestriccionCheckObsoleta() {
        migrador.run(new DefaultApplicationArguments(new String[0]));

        jdbcTemplate.update("INSERT INTO pedidos (estado) VALUES (?)", "RECHAZADO");

        assertEquals("RECHAZADO", jdbcTemplate.queryForObject(
                "SELECT estado FROM pedidos", String.class));
    }

    @Test
    @DisplayName("Convierte el ENUM heredado a VARCHAR para permitir persistir RECHAZADO")
    void convierteEnumEstadoObsoleto() {
        jdbcTemplate.execute("DROP TABLE pedidos");
        jdbcTemplate.execute("""
                CREATE TABLE pedidos (
                    estado ENUM ('RECIBIDO', 'EN_PREPARACION', 'LISTO', 'ENTREGADO')
                )
                """);

        migrador.run(new DefaultApplicationArguments(new String[0]));
        jdbcTemplate.update("INSERT INTO pedidos (estado) VALUES (?)", "RECHAZADO");

        assertEquals("RECHAZADO", jdbcTemplate.queryForObject(
                "SELECT estado FROM pedidos", String.class));
    }

}
