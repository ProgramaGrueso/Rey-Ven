package pe.reyven.dao.jdbc;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import pe.reyven.dao.ReporteDao;

import java.sql.Timestamp;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Repository
public class JdbcReporteDao implements ReporteDao {

    private final JdbcTemplate jdbc;

    public JdbcReporteDao(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @Override
    public Map<Integer, Integer> pedidosPorHora(LocalDateTime desde, LocalDateTime hasta) {
        Map<Integer, Integer> porHora = new TreeMap<>();
        jdbc.query("""
                SELECT HOUR(fecha_hora) AS hora, COUNT(*) AS n FROM pedido
                WHERE fecha_hora >= ? AND fecha_hora < ? AND estado <> 'CANCELADO'
                GROUP BY HOUR(fecha_hora)""",
                rs -> { porHora.put(rs.getInt("hora"), rs.getInt("n")); },
                Timestamp.valueOf(desde), Timestamp.valueOf(hasta));
        return porHora;
    }

    @Override
    public List<Object[]> productosVendidos(LocalDateTime desde, LocalDateTime hasta) {
        return new ArrayList<>(jdbc.query("""
                SELECT pr.nombre, SUM(d.cantidad) AS unidades, SUM(d.subtotal) AS importe
                FROM detalle_pedido d
                JOIN pedido p ON p.id_pedido = d.id_pedido
                JOIN producto pr ON pr.id_producto = d.id_producto
                WHERE p.fecha_hora >= ? AND p.fecha_hora < ? AND p.estado <> 'CANCELADO'
                GROUP BY pr.nombre
                ORDER BY unidades DESC, importe DESC""",
                (rs, i) -> new Object[]{rs.getString(1), rs.getInt(2), rs.getBigDecimal(3)},
                Timestamp.valueOf(desde), Timestamp.valueOf(hasta)));
    }

    @Override
    public Double minutosPromedioEspera(LocalDateTime desde, LocalDateTime hasta) {
        return promedioEntre("REGISTRADO", "ENTREGADO", desde, hasta);
    }

    @Override
    public Double minutosPromedioPreparacion(LocalDateTime desde, LocalDateTime hasta) {
        return promedioEntre("EN_PREPARACION", "LISTO", desde, hasta);
    }

    /** Promedio en minutos entre dos estados del historial (cálculo portable entre MySQL y H2). */
    private Double promedioEntre(String inicio, String fin, LocalDateTime desde, LocalDateTime hasta) {
        List<Long> minutos = jdbc.query("""
                SELECT hi.fecha_hora AS t0, hf.fecha_hora AS t1
                FROM pedido p
                JOIN historial_estado hi ON hi.id_pedido = p.id_pedido AND hi.estado = ?
                JOIN historial_estado hf ON hf.id_pedido = p.id_pedido AND hf.estado = ?
                WHERE p.fecha_hora >= ? AND p.fecha_hora < ?""",
                (rs, i) -> Duration.between(rs.getTimestamp("t0").toLocalDateTime(),
                        rs.getTimestamp("t1").toLocalDateTime()).toSeconds(),
                inicio, fin, Timestamp.valueOf(desde), Timestamp.valueOf(hasta));
        return minutos.isEmpty() ? null : minutos.stream().mapToLong(Long::longValue).average().orElse(0) / 60.0;
    }
}
