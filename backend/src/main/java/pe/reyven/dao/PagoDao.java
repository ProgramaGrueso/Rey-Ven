package pe.reyven.dao;

import pe.reyven.model.Comprobante;
import pe.reyven.model.Pago;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;

/** Acceso a datos de pagos y comprobantes (paquete Cobranza). */
public interface PagoDao {
    Pago insert(Pago pago);
    Optional<Pago> findByPedido(int idPedido);
    Comprobante insertComprobante(Comprobante comprobante);
    Optional<Comprobante> findComprobanteByPago(int idPago);
    boolean existsComprobante(String serie, String numero);
    /** Total cobrado por medio de pago en un rango (para el arqueo). */
    Map<String, BigDecimal> totalesPorMedio(LocalDateTime desde, LocalDateTime hasta);
}
