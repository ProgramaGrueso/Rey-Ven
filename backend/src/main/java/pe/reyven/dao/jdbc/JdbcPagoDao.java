package pe.reyven.dao.jdbc;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;
import pe.reyven.dao.PagoDao;
import pe.reyven.model.Comprobante;
import pe.reyven.model.Pago;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

@Repository
public class JdbcPagoDao implements PagoDao {

    private final JdbcTemplate jdbc;

    public JdbcPagoDao(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @Override
    public Pago insert(Pago p) {
        GeneratedKeyHolder kh = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement("""
                    INSERT INTO pago (id_pedido, id_medio_pago, id_usuario, monto, monto_recibido, fecha_hora)
                    VALUES (?, ?, ?, ?, ?, ?)""", Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, p.getIdPedido());
            ps.setInt(2, p.getIdMedioPago());
            ps.setInt(3, p.getIdUsuario());
            ps.setBigDecimal(4, p.getMonto());
            ps.setBigDecimal(5, p.getMontoRecibido());
            ps.setTimestamp(6, Timestamp.valueOf(p.getFechaHora()));
            return ps;
        }, kh);
        p.setIdPago(kh.getKey().intValue());
        return p;
    }

    @Override
    public Optional<Pago> findByPedido(int idPedido) {
        return jdbc.query("""
                SELECT pg.*, m.nombre AS medio FROM pago pg JOIN medio_pago m ON m.id_medio_pago = pg.id_medio_pago
                WHERE pg.id_pedido = ?""", (rs, i) -> {
            Pago p = new Pago();
            p.setIdPago(rs.getInt("id_pago"));
            p.setIdPedido(rs.getInt("id_pedido"));
            p.setIdMedioPago(rs.getInt("id_medio_pago"));
            p.setMedioPago(rs.getString("medio"));
            p.setIdUsuario(rs.getInt("id_usuario"));
            p.setMonto(rs.getBigDecimal("monto"));
            p.setMontoRecibido(rs.getBigDecimal("monto_recibido"));
            p.setFechaHora(rs.getTimestamp("fecha_hora").toLocalDateTime());
            return p;
        }, idPedido).stream().findFirst();
    }

    @Override
    public Comprobante insertComprobante(Comprobante c) {
        GeneratedKeyHolder kh = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO comprobante (id_pago, tipo, serie, numero, fecha_emision) VALUES (?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, c.getIdPago());
            ps.setString(2, c.getTipo());
            ps.setString(3, c.getSerie());
            ps.setString(4, c.getNumero());
            ps.setDate(5, Date.valueOf(c.getFechaEmision()));
            return ps;
        }, kh);
        c.setIdComprobante(kh.getKey().intValue());
        return c;
    }

    @Override
    public Optional<Comprobante> findComprobanteByPago(int idPago) {
        return jdbc.query("SELECT * FROM comprobante WHERE id_pago = ?", (rs, i) -> {
            Comprobante c = new Comprobante();
            c.setIdComprobante(rs.getInt("id_comprobante"));
            c.setIdPago(rs.getInt("id_pago"));
            c.setTipo(rs.getString("tipo"));
            c.setSerie(rs.getString("serie"));
            c.setNumero(rs.getString("numero"));
            c.setFechaEmision(rs.getDate("fecha_emision").toLocalDate());
            return c;
        }, idPago).stream().findFirst();
    }

    @Override
    public boolean existsComprobante(String serie, String numero) {
        Integer n = jdbc.queryForObject("SELECT COUNT(*) FROM comprobante WHERE serie = ? AND numero = ?",
                Integer.class, serie, numero);
        return n != null && n > 0;
    }

    @Override
    public Map<String, BigDecimal> totalesPorMedio(LocalDateTime desde, LocalDateTime hasta) {
        Map<String, BigDecimal> totales = new LinkedHashMap<>();
        jdbc.query("SELECT nombre FROM medio_pago ORDER BY id_medio_pago",
                rs -> { totales.put(rs.getString(1), BigDecimal.ZERO); });
        jdbc.query("""
                SELECT m.nombre, SUM(pg.monto) AS total FROM pago pg
                JOIN medio_pago m ON m.id_medio_pago = pg.id_medio_pago
                WHERE pg.fecha_hora >= ? AND pg.fecha_hora < ?
                GROUP BY m.nombre""",
                rs -> { totales.put(rs.getString(1), rs.getBigDecimal(2)); },
                Timestamp.valueOf(desde), Timestamp.valueOf(hasta));
        return totales;
    }
}
