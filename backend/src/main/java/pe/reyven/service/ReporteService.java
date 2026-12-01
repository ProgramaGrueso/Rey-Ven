package pe.reyven.service;

import org.springframework.stereotype.Service;
import pe.reyven.dao.PedidoDao;
import pe.reyven.dao.ReporteDao;
import pe.reyven.model.EstadoPedido;
import pe.reyven.model.Pedido;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/** CU11 Generar reportes e indicadores (KPI) solicitados por el propietario. */
@Service
public class ReporteService {

    /** Horas de atención de REY-VEN, en el orden de la jornada (6 p. m. a 2 a. m.). */
    public static final List<Integer> HORAS_JORNADA = List.of(18, 19, 20, 21, 22, 23, 0, 1);

    private final ReporteDao reporteDao;
    private final PedidoDao pedidoDao;

    public ReporteService(ReporteDao reporteDao, PedidoDao pedidoDao) {
        this.reporteDao = reporteDao;
        this.pedidoDao = pedidoDao;
    }

    public record Kpis(LocalDate desde, LocalDate hasta, int pedidos, int cancelados, BigDecimal ventas,
                       BigDecimal ticketPromedio, Double esperaMin, Double preparacionMin,
                       Map<Integer, Integer> porHora, int maxPorHora, List<Object[]> masVendidos,
                       List<Object[]> menosVendidos) { }

    public Kpis calcular(LocalDate desde, LocalDate hasta) {
        if (hasta.isBefore(desde)) throw new NegocioException("El rango de fechas no es válido.");
        LocalDateTime d = Jornada.inicio(desde), h = Jornada.fin(hasta);
        List<Pedido> pedidos = pedidoDao.findEntre(d, h);
        if (pedidos.isEmpty()) throw new NegocioException("No hay pedidos en el rango seleccionado. Amplíe el rango.");
        int cancelados = (int) pedidos.stream().filter(p -> p.getEstado() == EstadoPedido.CANCELADO).count();
        BigDecimal ventas = pedidos.stream().filter(p -> p.getEstado() != EstadoPedido.CANCELADO)
                .map(Pedido::getTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        int validos = pedidos.size() - cancelados;
        BigDecimal ticket = validos == 0 ? BigDecimal.ZERO : ventas.divide(BigDecimal.valueOf(validos), 2, RoundingMode.HALF_UP);

        Map<Integer, Integer> crudo = reporteDao.pedidosPorHora(d, h);
        Map<Integer, Integer> porHora = new LinkedHashMap<>();
        for (int hora : HORAS_JORNADA) porHora.put(hora, crudo.getOrDefault(hora, 0));
        crudo.forEach((k, v) -> porHora.putIfAbsent(k, v));
        int max = porHora.values().stream().mapToInt(Integer::intValue).max().orElse(1);

        List<Object[]> vendidos = reporteDao.productosVendidos(d, h);
        List<Object[]> top = vendidos.subList(0, Math.min(5, vendidos.size()));
        List<Object[]> bottom = new ArrayList<>(vendidos.subList(Math.max(0, vendidos.size() - 5), vendidos.size()));
        Collections.reverse(bottom);
        return new Kpis(desde, hasta, validos, cancelados, ventas, ticket,
                reporteDao.minutosPromedioEspera(d, h), reporteDao.minutosPromedioPreparacion(d, h),
                porHora, Math.max(max, 1), top, bottom);
    }
}
