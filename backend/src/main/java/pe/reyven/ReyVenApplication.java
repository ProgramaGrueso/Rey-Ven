package pe.reyven;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * REY-VEN · Sistema de gestión de pedidos.
 * Arquitectura en capas: controller (presentación) → service (negocio) → dao (acceso a datos) → MySQL.
 */
@SpringBootApplication
public class ReyVenApplication {
    public static void main(String[] args) {
        SpringApplication.run(ReyVenApplication.class, args);
    }
}
