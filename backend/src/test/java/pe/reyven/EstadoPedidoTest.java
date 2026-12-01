package pe.reyven;

import org.junit.jupiter.api.Test;
import pe.reyven.model.EstadoPedido;

import static org.junit.jupiter.api.Assertions.*;
import static pe.reyven.model.EstadoPedido.*;

/** Prueba unitaria (caja blanca) de la máquina de estados del pedido. */
class EstadoPedidoTest {

    @Test
    void cicloNormalDelPedido() {
        assertTrue(REGISTRADO.puedePasarA(EN_PREPARACION));
        assertTrue(EN_PREPARACION.puedePasarA(LISTO));
        assertTrue(LISTO.puedePasarA(ENTREGADO));
        assertEquals(EN_PREPARACION, REGISTRADO.siguienteOperativo());
        assertEquals(ENTREGADO, LISTO.siguienteOperativo());
    }

    @Test
    void noPermiteSaltarseLaPreparacion() {
        assertFalse(REGISTRADO.puedePasarA(LISTO));
        assertFalse(REGISTRADO.puedePasarA(ENTREGADO));
        assertFalse(LISTO.puedePasarA(CANCELADO));
    }

    @Test
    void losEstadosFinalesNoCambian() {
        for (EstadoPedido destino : EstadoPedido.values()) {
            assertFalse(ENTREGADO.puedePasarA(destino));
            assertFalse(CANCELADO.puedePasarA(destino));
        }
        assertNull(ENTREGADO.siguienteOperativo());
    }
}
