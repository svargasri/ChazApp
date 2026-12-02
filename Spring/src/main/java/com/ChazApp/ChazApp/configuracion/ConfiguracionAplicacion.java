package com.ChazApp.ChazApp.configuracion;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Clock;

/**
 * Beans compartidos por la capa de negocio.
 * - Clock: los servicios piden la hora a este reloj para que las pruebas puedan fijarla.
 * - PasswordEncoder: BCrypt para las contraseñas de los vendedores.
 * Si más adelante una configuración de Spring Security define su propio PasswordEncoder,
 * hay que quitar el de aquí para no tener dos beans del mismo tipo.
 */
@Configuration
public class ConfiguracionAplicacion {

    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
