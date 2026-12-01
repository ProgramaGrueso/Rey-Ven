package pe.reyven.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.reyven.dao.*;
import pe.reyven.model.*;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/** CU07 Registrar pago y comprobante · CU08 Realizar arqueo de caja. */
@Service
public class CajaService {

    public static final String EFECTIVO = "Efectivo";

    private final PedidoDao pedidoDao;
    private final PagoDao pagoDao;
    private final CatalogoAuxDao auxDao;
    private final ArqueoCajaDao arqueoDao;
    private final Clock clock;

    public CajaService(PedidoDao pedidoDao, PagoDao pagoDao, CatalogoAuxDao auxDao, ArqueoCajaDao arqueoDao, Clock clock) {
        this.pedidoDao = pedidoDao;
        this.pagoDao = pagoDao;
        this.auxDao = auxDao;
        this.arqueoDao = arqueoDao;
        this.clock = clock;
    }

    public record ResultadoCobro(Pago pago, BigDecimal vuelto, Comprobante comprobante) { }

    public List<Pedido> porCobrar() { return pedidoDao.findPorCobrar(); }

    @Transactional
    public ResultadoCobro cobrar(int idPedido, int idMedioPago, BigDecimal montoRecibido,
                                 String serie, String numero, Usuario usuario) {
        Pedido pedido = pedidoDao.findById(idPedido).orElseThrow(() -> new NegocioException("El pedido no existe."));
        if (pedido.getEstado() == EstadoPedido.CANCELADO) throw new NegocioException("No se puede cobrar un pedido cancelado.");
        if (pedido.isPagado()) throw new NegocioException("El pedido ya tiene un pago registrado.");
        MedioPago medio = auxDao.findMedioPago(idMedioPago).orElseThrow(() -> new NegocioException("Seleccione un medio de pago."));

        BigDecimal vuelto = BigDecimal.ZERO;
        if (EFECTIVO.equalsIgnoreCase(medio.getNombre())) {
            if (montoRecibido == null || montoRecibido.compareTo(pedido.getTotal()) < 0)
                throw new NegocioException("El monto recibido es menor que el total (S/ " + pedido.getTotal() + ").");
            vuelto = montoRecibido.subtract(pedido.getTotal());
        } else {
            montoRecibido = null;
        }
        Pago pago = new Pago();
        pago.setIdPedido(idPedido);
        pago.setIdMedioPago(idMedioPago);
        pago.setMedioPago(medio.getNombre());
        pago.setIdUsuario(usuario.getIdUsuario());
        pago.setMonto(pedido.getTotal());
        pago.setMontoRecibido(montoRecibido);
        pago.setFechaHora(LocalDateTime.now(clock));
        pagoDao.insert(pago);

        Comprobante comprobante = null;
        if (serie != null && !serie.isBlank() && numero != null && !numero.isBlank()) {
            comprobante = asociarComprobante(pago, serie, numero);
        }
        return new ResultadoCobro(pago, vuelto, comprobante);
    }

    /** Flujo alternativo 6a: la boleta puede asociarse después del cobro. */
    @Transactional
    public Comprobante asociarComprobante(Pago pago, String serie, String numero) {
        String s = serie.trim().toUpperCase();
        String n = String.format("%08d", Integer.parseInt(numero.trim().replaceAll("\\D", "0")));
        if (!s.matches("B\\d{3}")) throw new NegocioException("La serie de boleta debe tener el formato B001.");
        if (pagoDao.existsComprobante(s, n)) throw new NegocioException("La boleta " + s + "-" + n + " ya está registrada.");
        Comprobante c = new Comprobante();
        c.setIdPago(pago.getIdPago());
        c.setTipo("BOLETA ELECTRONICA");
        c.setSerie(s);
        c.setNumero(n);
        c.setFechaEmision(LocalDate.now(clock));
        return pagoDao.insertComprobante(c);
    }

    public LocalDate jornadaActual() { return Jornada.de(LocalDateTime.now(clock)); }

    public Map<String, BigDecimal> totalesJornada(LocalDate jornada) {
        return pagoDao.totalesPorMedio(Jornada.inicio(jornada), Jornada.fin(jornada));
    }

    /** CU08: contrasta el efectivo registrado en el sistema con el efectivo contado. */
    @Transactional
    public ArqueoCaja registrarArqueo(LocalDate jornada, BigDecimal montoContado, String observacion, Usuario usuario) {
        if (arqueoDao.findByFecha(jornada).isPresent()) throw new NegocioException("La jornada ya tiene un arqueo registrado.");
        Map<String, BigDecimal> totales = totalesJornada(jornada);
        BigDecimal totalGeneral = totales.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        if (totalGeneral.signum() == 0) throw new NegocioException("No hay pagos registrados en la jornada.");
        if (montoContado == null || montoContado.signum() < 0) throw new NegocioException("Ingrese el efectivo contado.");
        BigDecimal sistema = totales.getOrDefault(EFECTIVO, BigDecimal.ZERO);
        BigDecimal diferencia = montoContado.subtract(sistema);
        if (diferencia.signum() != 0 && (observacion == null || observacion.isBlank()))
            throw new NegocioException("Hay una diferencia de S/ " + diferencia + ": registre una observación.");
        ArqueoCaja a = new ArqueoCaja();
        a.setIdUsuario(usuario.getIdUsuario());
        a.setUsuario(usuario.getNombres());
        a.setFechaJornada(jornada);
        a.setMontoSistema(sistema);
        a.setMontoContado(montoContado);
        a.setDiferencia(diferencia);
        a.setObservacion(observacion == null || observacion.isBlank() ? null : observacion.trim());
        return arqueoDao.insert(a);
    }

    public List<ArqueoCaja> arqueosRecientes() { return arqueoDao.findRecientes(7); }
}
