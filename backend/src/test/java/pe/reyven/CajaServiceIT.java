package pe.reyven;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import pe.reyven.model.ArqueoCaja;
import pe.reyven.model.Pedido;
import pe.reyven.service.CajaService;
import pe.reyven.service.NegocioException;
import pe.reyven.service.PedidoService;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/** Pruebas de integración de CU07 (cobro y boleta) y CU08 (arqueo de caja). */
class CajaServiceIT extends BaseIT {

    @Autowired PedidoService pedidos;
    @Autowired CajaService caja;

    @Test
    void CU07_cobroEnEfectivoCalculaVueltoYAsociaBoleta() {
        Pedido p = pedidos.registrar(pedidoLocal(), mesero());              // S/ 39.00
        var r = caja.cobrar(p.getIdPedido(), 1, new BigDecimal("50.00"), "b001", "123", propietario());
        assertEquals(new BigDecimal("11.00"), r.vuelto());
        assertEquals("B001", r.comprobante().getSerie());
        assertEquals("00000123", r.comprobante().getNumero());
        assertTrue(pedidos.obtener(p.getIdPedido()).isPagado());
    }

    @Test
    void CU07_rechazaMontoInsuficienteYDoblePago() {
        Pedido p = pedidos.registrar(pedidoLocal(), mesero());
        assertThrows(NegocioException.class, () -> caja.cobrar(p.getIdPedido(), 1, new BigDecimal("20.00"), null, null, propietario()));
        caja.cobrar(p.getIdPedido(), 2, null, null, null, propietario());   // Yape / Plin
        assertThrows(NegocioException.class, () -> caja.cobrar(p.getIdPedido(), 2, null, null, null, propietario()));
    }

    @Test
    void CU07_noCobraPedidosCancelados() {
        Pedido p = pedidos.registrar(pedidoLocal(), mesero());
        pedidos.cancelar(p.getIdPedido(), "prueba", mesero());
        assertThrows(NegocioException.class, () -> caja.cobrar(p.getIdPedido(), 1, new BigDecimal("50"), null, null, propietario()));
    }

    @Test
    void CU08_arqueoConDiferenciaExigeObservacion() {
        Pedido p = pedidos.registrar(pedidoLocal(), mesero());
        caja.cobrar(p.getIdPedido(), 1, new BigDecimal("39.00"), null, null, propietario());
        var jornada = caja.jornadaActual();
        assertThrows(NegocioException.class, () -> caja.registrarArqueo(jornada, new BigDecimal("35.00"), null, propietario()));
        ArqueoCaja a = caja.registrarArqueo(jornada, new BigDecimal("35.00"), "faltan S/ 4 de un vuelto", propietario());
        assertEquals(new BigDecimal("-4.00"), a.getDiferencia());
        assertThrows(NegocioException.class, () -> caja.registrarArqueo(jornada, new BigDecimal("39.00"), null, propietario()));
    }

    @Test
    void CU08_sinPagosNoPermiteArqueo() {
        assertThrows(NegocioException.class,
                () -> caja.registrarArqueo(caja.jornadaActual().minusDays(30), BigDecimal.ZERO, null, propietario()));
    }
}
