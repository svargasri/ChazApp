package com.ChazApp.ChazApp.persistencia.entidad;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Cuenta con la que el vendedor administra su chaza. Guarda el hash de la
 * contraseña (nunca la contraseña) y el control de intentos fallidos para el
 * bloqueo temporal que aplica AutenticacionVendedorService.
 */
@Entity
@Table(name = "vendedores")
public class Vendedor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "chaza_id", nullable = false)
    private Chaza chaza;

    @Column(nullable = false, unique = true, length = 50)
    private String usuario;

    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    @Column(name = "intentos_fallidos", nullable = false, columnDefinition = "integer default 0")
    private int intentosFallidos = 0;

    @Column(name = "bloqueado_hasta")
    private LocalDateTime bloqueadoHasta;

    protected Vendedor() {
        // Requerido por JPA
    }

    public Vendedor(Chaza chaza, String usuario, String passwordHash) {
        this.chaza = chaza;
        this.usuario = usuario;
        this.passwordHash = passwordHash;
    }

    public boolean estaBloqueado(LocalDateTime ahora) {
        return bloqueadoHasta != null && ahora.isBefore(bloqueadoHasta);
    }

    /** Segundos que faltan para desbloquear, redondeando hacia arriba; 0 si no está bloqueado. */
    public long segundosRestantes(LocalDateTime ahora) {
        if (!estaBloqueado(ahora)) {
            return 0;
        }
        long milis = Duration.between(ahora, bloqueadoHasta).toMillis();
        return Math.max(1, (milis + 999) / 1000);
    }

    /** Suma un fallo; al llegar al máximo bloquea la cuenta y reinicia el contador. */
    public void registrarFallo(LocalDateTime ahora, int maxIntentos, long segundosBloqueo) {
        intentosFallidos++;
        if (intentosFallidos >= maxIntentos) {
            bloqueadoHasta = ahora.plusSeconds(segundosBloqueo);
            intentosFallidos = 0;
        }
    }

    public void registrarExito() {
        intentosFallidos = 0;
        bloqueadoHasta = null;
    }

    public Long getId() {
        return id;
    }

    public Chaza getChaza() {
        return chaza;
    }

    public String getUsuario() {
        return usuario;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public int getIntentosFallidos() {
        return intentosFallidos;
    }
}
