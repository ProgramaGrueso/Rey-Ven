package pe.reyven;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.transaction.annotation.Transactional;
import pe.reyven.dao.UsuarioDao;
import pe.reyven.model.Canal;
import pe.reyven.model.Usuario;
import pe.reyven.service.PedidoForm;

import java.time.Clock;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;

/**
 * Base de las pruebas de integración: levanta el contexto completo de Spring con la BD H2 (modo MySQL),
 * fija el reloj en una noche de atención y revierte cada prueba con @Transactional.
 */
@SpringBootTest(properties = {"reyven.datos-demo=false",
        "spring.datasource.url=jdbc:h2:mem:reyven-test;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1"})
@Transactional
@Import(BaseIT.RelojFijo.class)
abstract class BaseIT {

    /** Sábado 28/11/2026, 9:30 p. m. hora de Lima. */
    static final ZonedDateTime AHORA = ZonedDateTime.of(2026, 11, 28, 21, 30, 0, 0, ZoneId.of("America/Lima"));

    @TestConfiguration
    static class RelojFijo {
        @Bean @Primary
        Clock relojFijo() { return Clock.fixed(AHORA.toInstant(), AHORA.getZone()); }
    }

    @Autowired UsuarioDao usuarioDao;

    Usuario mesero() { return usuarioDao.findByNombreUsuario("atencion").orElseThrow(); }
    Usuario cocina() { return usuarioDao.findByNombreUsuario("cocina").orElseThrow(); }
    Usuario propietario() { return usuarioDao.findByNombreUsuario("aldo").orElseThrow(); }

    /** Pedido en local: 2 × Pecho (S/ 17.00) con mayonesa y arroz + 1 Inca Kola (S/ 5.00). */
    static PedidoForm pedidoLocal() {
        PedidoForm f = new PedidoForm();
        f.setCanal(Canal.LOCAL);
        f.setReferencia("Mesa 4");
        f.setLineas(List.of(new PedidoForm.Linea(1, 2, List.of(1, 7), "bien crocante"),
                new PedidoForm.Linea(35, 1, List.of(), null)));
        return f;
    }
}
