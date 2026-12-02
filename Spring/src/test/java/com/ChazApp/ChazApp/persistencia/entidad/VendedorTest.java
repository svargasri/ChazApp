package com.ChazApp.ChazApp.persistencia.entidad;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Bloqueo temporal de la cuenta del vendedor tras varios intentos fallidos. */
class VendedorTest {

    private static final LocalDateTime AHORA = LocalDateTime.of(2026, 12, 1, 12, 0);
    private static final int MAX_INTENTOS = 5;
    private static final long BLOQUEO_SEGUNDOS = 67;

    private Vendedor vendedor() {
        return new Vendedor(new Chaza(), "burritos", "$2a$10$hash");
    }

    @Test
    @DisplayName("Menos fallos que el máximo no bloquean la cuenta")
    void pocosFallosNoBloquean() {
        Vendedor vendedor = vendedor();
        for (int i = 0; i < MAX_INTENTOS - 1; i++) {
            vendedor.registrarFallo(AHORA, MAX_INTENTOS, BLOQUEO_SEGUNDOS);
        }

        assertFalse(vendedor.estaBloqueado(AHORA));
        assertEquals(0, vendedor.segundosRestantes(AHORA));
        assertEquals(MAX_INTENTOS - 1, vendedor.getIntentosFallidos());
    }

    @Test
    @DisplayName("Al llegar al máximo se bloquea durante el tiempo configurado")
    void bloqueaAlLlegarAlMaximo() {
        Vendedor vendedor = vendedor();
        for (int i = 0; i < MAX_INTENTOS; i++) {
            vendedor.registrarFallo(AHORA, MAX_INTENTOS, BLOQUEO_SEGUNDOS);
        }

        assertTrue(vendedor.estaBloqueado(AHORA));
        assertEquals(BLOQUEO_SEGUNDOS, vendedor.segundosRestantes(AHORA));
        assertEquals(1, vendedor.segundosRestantes(AHORA.plusSeconds(BLOQUEO_SEGUNDOS).minusNanos(1)));
        assertFalse(vendedor.estaBloqueado(AHORA.plusSeconds(BLOQUEO_SEGUNDOS)));
    }

    @Test
    @DisplayName("Un inicio de sesión exitoso reinicia los fallos")
    void exitoReinicia() {
        Vendedor vendedor = vendedor();
        vendedor.registrarFallo(AHORA, MAX_INTENTOS, BLOQUEO_SEGUNDOS);
        vendedor.registrarFallo(AHORA, MAX_INTENTOS, BLOQUEO_SEGUNDOS);

        vendedor.registrarExito();

        assertEquals(0, vendedor.getIntentosFallidos());
        assertFalse(vendedor.estaBloqueado(AHORA));
    }
}
