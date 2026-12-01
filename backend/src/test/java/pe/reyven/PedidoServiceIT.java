package pe.reyven;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import pe.reyven.model.*;
import pe.reyven.service.NegocioException;
import pe.reyven.service.PedidoForm;
import pe.reyven.service.PedidoService;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Pruebas de integración de CU01–CU06 contra la base de datos real del perfil de pruebas. */
class PedidoServiceIT extends BaseIT {

    @Autowired PedidoService service;

    @Test
    void CU01_registraPedidoEnLocalConPrecioDeLaBaseDeDatos() {
        Pedido p = service.registrar(pedidoLocal(), mesero());
        assertEquals(EstadoPedido.REGISTRADO, p.getEstado());
        assertTrue(p.getNumeroPedido().matches("RV-\\d{4}"));
        assertEquals(new BigDecimal("39.00"), p.getTotal());            // 2 × 17.00 + 5.00
        assertEquals(2, p.getDetalles().get(0).getComplementos().size()); // mayonesa + arroz
        assertEquals("bien crocante", p.getDetalles().get(0).getNota());
    }

    @Test
    void CU03_elPedidoRegistradoApareceEnLaColaDeCocinaYQuedaTrazado() {
        Pedido p = service.registrar(pedidoLocal(), mesero());
        assertTrue(service.colaDeCocina().stream().anyMatch(x -> x.getIdPedido() == p.getIdPedido()));
        assertEquals(1, service.historial(p.getIdPedido()).size());
    }

    @Test
    void CU01_rechazaProductoAgotadoYPedidoVacio() {
        PedidoForm agotado = pedidoLocal();
        agotado.setLineas(List.of(new PedidoForm.Linea(17, 1, List.of(), null))); // Hamburguesa La Tóxica
        assertThrows(NegocioException.class, () -> service.registrar(agotado, mesero()));
        PedidoForm vacio = pedidoLocal();
        vacio.setLineas(List.of());
        assertThrows(NegocioException.class, () -> service.registrar(vacio, mesero()));
    }

    @Test
    void CU02_deliveryExigePlataformaYDetectaCodigoDuplicado() {
        PedidoForm f = pedidoLocal();
        f.setCanal(Canal.DELIVERY);
        assertThrows(NegocioException.class, () -> service.registrar(f, mesero()));
        f.setIdPlataforma(1);
        f.setCodigoExterno("py-777");
        Pedido p = service.registrar(f, mesero());
        assertEquals("PY-777", p.getCodigoExterno());
        assertEquals("Pedidos Ya", p.getPlataforma());
        NegocioException dup = assertThrows(NegocioException.class, () -> service.registrar(f, mesero()));
        assertTrue(dup.getMessage().contains("ya fue registrado"));
        f.setConfirmarDuplicado(true);
        assertDoesNotThrow(() -> service.registrar(f, mesero()));
    }

    @Test
    void CU05_cicloCompletoConTrazabilidad() {
        Pedido p = service.registrar(pedidoLocal(), mesero());
        service.avanzar(p.getIdPedido(), cocina());
        service.avanzar(p.getIdPedido(), cocina());
        Pedido entregado = service.cambiarEstado(p.getIdPedido(), EstadoPedido.ENTREGADO, mesero());
        assertEquals(EstadoPedido.ENTREGADO, entregado.getEstado());
        List<HistorialEstado> h = service.historial(p.getIdPedido());
        assertEquals(List.of(EstadoPedido.REGISTRADO, EstadoPedido.EN_PREPARACION, EstadoPedido.LISTO, EstadoPedido.ENTREGADO),
                h.stream().map(HistorialEstado::getEstado).toList());
    }

    @Test
    void CU05_rechazaTransicionInvalidaYEntregaPorCocina() {
        Pedido p = service.registrar(pedidoLocal(), mesero());
        assertThrows(NegocioException.class, () -> service.cambiarEstado(p.getIdPedido(), EstadoPedido.LISTO, cocina()));
        service.avanzar(p.getIdPedido(), cocina());
        service.avanzar(p.getIdPedido(), cocina());
        assertThrows(NegocioException.class, () -> service.avanzar(p.getIdPedido(), cocina()));
    }

    @Test
    void CU06_modificarEnPreparacionRequiereAutorizacionDelPropietario() {
        Pedido p = service.registrar(pedidoLocal(), mesero());
        service.avanzar(p.getIdPedido(), cocina());
        PedidoForm cambio = pedidoLocal();
        cambio.setLineas(List.of(new PedidoForm.Linea(4, 1, List.of(2), null))); // Ala S/ 12.00
        assertThrows(NegocioException.class, () -> service.modificar(p.getIdPedido(), cambio, mesero()));
        Pedido modificado = service.modificar(p.getIdPedido(), cambio, propietario());
        assertEquals(new BigDecimal("12.00"), modificado.getTotal());
        assertTrue(modificado.getObservacion().contains("MODIFICADO"));
    }

    @Test
    void CU06_cancelarExigeMotivo() {
        Pedido p = service.registrar(pedidoLocal(), mesero());
        assertThrows(NegocioException.class, () -> service.cancelar(p.getIdPedido(), " ", mesero()));
        Pedido c = service.cancelar(p.getIdPedido(), "cliente desistió", mesero());
        assertEquals(EstadoPedido.CANCELADO, c.getEstado());
        assertFalse(service.colaDeCocina().stream().anyMatch(x -> x.getIdPedido() == p.getIdPedido()));
    }
}
