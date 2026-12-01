package pe.reyven;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import pe.reyven.model.Pedido;
import pe.reyven.service.CajaService;
import pe.reyven.service.PedidoService;
import pe.reyven.service.ReporteService;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/** CU11: los indicadores se calculan a partir de pedidos e historial reales de la BD. */
class ReporteServiceIT extends BaseIT {

    @Autowired PedidoService pedidos;
    @Autowired CajaService caja;
    @Autowired ReporteService reportes;

    @Test
    void CU11_calculaVentasTicketYPedidosPorHora() {
        Pedido a = pedidos.registrar(pedidoLocal(), mesero());   // S/ 39.00 a las 21:30
        Pedido b = pedidos.registrar(pedidoLocal(), mesero());
        pedidos.cancelar(b.getIdPedido(), "prueba", mesero());
        var hoy = caja.jornadaActual();
        var k = reportes.calcular(hoy, hoy);
        assertEquals(1, k.pedidos());
        assertEquals(1, k.cancelados());
        assertEquals(0, new BigDecimal("39.00").compareTo(k.ventas()));
        assertEquals(1, k.porHora().get(21), () -> "porHora=" + k.porHora());
        assertEquals("Pecho", k.masVendidos().get(0)[0]);
    }
}
