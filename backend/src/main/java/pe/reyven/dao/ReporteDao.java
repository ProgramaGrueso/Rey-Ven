package pe.reyven.dao;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/** Consultas agregadas para los indicadores (KPI) del propietario. */
public interface ReporteDao {
    /** Cantidad de pedidos por hora del día (0-23). */
    Map<Integer, Integer> pedidosPorHora(LocalDateTime desde, LocalDateTime hasta);
    /** Unidades vendidas por producto, de mayor a menor. Cada fila: nombre, unidades, importe. */
    List<Object[]> productosVendidos(LocalDateTime desde, LocalDateTime hasta);
    /** Minutos promedio entre REGISTRADO y ENTREGADO. */
    Double minutosPromedioEspera(LocalDateTime desde, LocalDateTime hasta);
    /** Minutos promedio entre EN_PREPARACION y LISTO. */
    Double minutosPromedioPreparacion(LocalDateTime desde, LocalDateTime hasta);
}
