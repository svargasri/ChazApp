package com.ChazApp.ChazApp.persistencia;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;

/**
 * Hibernate no reemplaza las restricciones CHECK de un enum al ejecutar
 * ddl-auto=update. Elimina la restricción anterior que impide guardar RECHAZADO.
 */
@Component
public class MigradorRestriccionesEstadoPedido implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(MigradorRestriccionesEstadoPedido.class);

    private static final String CONSULTAR_RESTRICCIONES = """
            SELECT tc.constraint_name, cc.check_clause
            FROM information_schema.table_constraints tc
            JOIN information_schema.check_constraints cc
              ON cc.constraint_catalog = tc.constraint_catalog
             AND cc.constraint_schema = tc.constraint_schema
             AND cc.constraint_name = tc.constraint_name
            WHERE tc.table_schema = current_schema()
              AND tc.table_name = 'PEDIDOS'
              AND tc.constraint_type = 'CHECK'
            """;

    private final JdbcTemplate jdbcTemplate;

    public MigradorRestriccionesEstadoPedido(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(ApplicationArguments args) {
        List<String> obsoletas = jdbcTemplate.query(CONSULTAR_RESTRICCIONES, (rs, rowNum) -> {
            String nombre = rs.getString("constraint_name");
            String condicion = rs.getString("check_clause").toUpperCase(Locale.ROOT);
            boolean esEstadoPedidoAntiguo = condicion.contains("ESTADO")
                    && condicion.contains("'RECIBIDO'")
                    && condicion.contains("'EN_PREPARACION'")
                    && condicion.contains("'LISTO'")
                    && condicion.contains("'ENTREGADO'")
                    && !condicion.contains("'RECHAZADO'");
            return esEstadoPedidoAntiguo ? nombre : null;
        }).stream().filter(nombre -> nombre != null).toList();

        for (String nombre : obsoletas) {
            String identificador = nombre.replace("\"", "\"\"");
            jdbcTemplate.execute("ALTER TABLE PEDIDOS DROP CONSTRAINT \"" + identificador + "\"");
            log.info("Se eliminó la restricción obsoleta {} de PEDIDOS.ESTADO.", nombre);
        }
    }
}
