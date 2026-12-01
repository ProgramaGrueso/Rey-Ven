package pe.reyven.dao.jdbc;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;
import pe.reyven.dao.PedidoDao;
import pe.reyven.model.*;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcPedidoDao implements PedidoDao {

    private static final String SELECT = """
            SELECT p.id_pedido, p.numero_pedido, p.id_usuario, CONCAT(u.nombres, ' ', u.apellidos) AS usuario, p.id_plataforma,
                   pl.nombre AS plataforma, p.canal, p.referencia, p.codigo_externo, p.estado, p.observacion,
                   p.fecha_hora, p.total,
                   CASE WHEN pg.id_pago IS NULL THEN FALSE ELSE TRUE END AS pagado
            FROM pedido p
            JOIN usuario u ON u.id_usuario = p.id_usuario
            LEFT JOIN plataforma_delivery pl ON pl.id_plataforma = p.id_plataforma
            LEFT JOIN pago pg ON pg.id_pedido = p.id_pedido
            """;

    private static final RowMapper<Pedido> MAPPER = (rs, i) -> {
        Pedido p = new Pedido();
        p.setIdPedido(rs.getInt("id_pedido"));
        p.setNumeroPedido(rs.getString("numero_pedido"));
        p.setIdUsuario(rs.getInt("id_usuario"));
        p.setUsuario(rs.getString("usuario"));
        int plat = rs.getInt("id_plataforma");
        p.setIdPlataforma(rs.wasNull() ? null : plat);
        p.setPlataforma(rs.getString("plataforma"));
        p.setCanal(Canal.valueOf(rs.getString("canal")));
        p.setReferencia(rs.getString("referencia"));
        p.setCodigoExterno(rs.getString("codigo_externo"));
        p.setEstado(EstadoPedido.valueOf(rs.getString("estado")));
        p.setObservacion(rs.getString("observacion"));
        p.setFechaHora(rs.getTimestamp("fecha_hora").toLocalDateTime());
        p.setTotal(rs.getBigDecimal("total"));
        p.setPagado(rs.getBoolean("pagado"));
        return p;
    };

    private static final RowMapper<DetallePedido> DETALLE = (rs, i) -> {
        DetallePedido d = new DetallePedido();
        d.setIdDetalle(rs.getInt("id_detalle"));
        d.setIdPedido(rs.getInt("id_pedido"));
        d.setIdProducto(rs.getInt("id_producto"));
        d.setProducto(rs.getString("producto"));
        d.setCantidad(rs.getInt("cantidad"));
        d.setPrecioUnitario(rs.getBigDecimal("precio_unitario"));
        d.setSubtotal(rs.getBigDecimal("subtotal"));
        d.setNota(rs.getString("nota"));
        return d;
    };

    private final JdbcTemplate jdbc;

    public JdbcPedidoDao(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @Override
    public Pedido insert(Pedido p) {
        GeneratedKeyHolder kh = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement("""
                    INSERT INTO pedido (numero_pedido, id_usuario, id_plataforma, canal, referencia, codigo_externo,
                                        estado, observacion, fecha_hora, total)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)""", Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, p.getNumeroPedido());
            ps.setInt(2, p.getIdUsuario());
            if (p.getIdPlataforma() == null) ps.setNull(3, Types.INTEGER); else ps.setInt(3, p.getIdPlataforma());
            ps.setString(4, p.getCanal().name());
            ps.setString(5, p.getReferencia());
            ps.setString(6, p.getCodigoExterno());
            ps.setString(7, p.getEstado().name());
            ps.setString(8, p.getObservacion());
            ps.setTimestamp(9, Timestamp.valueOf(p.getFechaHora()));
            ps.setBigDecimal(10, p.getTotal());
            return ps;
        }, kh);
        p.setIdPedido(kh.getKey().intValue());
        insertDetalles(p);
        return p;
    }

    private void insertDetalles(Pedido p) {
        for (DetallePedido d : p.getDetalles()) {
            GeneratedKeyHolder kh = new GeneratedKeyHolder();
            jdbc.update(con -> {
                PreparedStatement ps = con.prepareStatement("""
                        INSERT INTO detalle_pedido (id_pedido, id_producto, cantidad, precio_unitario, subtotal, nota)
                        VALUES (?, ?, ?, ?, ?, ?)""", Statement.RETURN_GENERATED_KEYS);
                ps.setInt(1, p.getIdPedido());
                ps.setInt(2, d.getIdProducto());
                ps.setInt(3, d.getCantidad());
                ps.setBigDecimal(4, d.getPrecioUnitario());
                ps.setBigDecimal(5, d.getSubtotal());
                ps.setString(6, d.getNota());
                return ps;
            }, kh);
            d.setIdDetalle(kh.getKey().intValue());
            d.setIdPedido(p.getIdPedido());
            for (Complemento c : d.getComplementos()) {
                jdbc.update("INSERT INTO detalle_complemento (id_detalle, id_complemento) VALUES (?, ?)",
                        d.getIdDetalle(), c.getIdComplemento());
            }
        }
    }

    @Override
    public Optional<Pedido> findById(int idPedido) {
        return jdbc.query(SELECT + " WHERE p.id_pedido = ?", MAPPER, idPedido).stream().findFirst().map(this::conDetalles);
    }

    @Override
    public Optional<Pedido> findByNumero(String numeroPedido) {
        return jdbc.query(SELECT + " WHERE p.numero_pedido = ?", MAPPER, numeroPedido).stream().findFirst().map(this::conDetalles);
    }

    @Override
    public List<Pedido> findActivos() {
        return jdbc.query(SELECT + " WHERE p.estado NOT IN ('ENTREGADO','CANCELADO') ORDER BY p.fecha_hora, p.id_pedido", MAPPER)
                .stream().map(this::conDetalles).toList();
    }

    @Override
    public List<Pedido> findPorCobrar() {
        return jdbc.query(SELECT + " WHERE p.estado <> 'CANCELADO' AND pg.id_pago IS NULL ORDER BY p.fecha_hora", MAPPER)
                .stream().map(this::conDetalles).toList();
    }

    @Override
    public List<Pedido> findEntre(LocalDateTime desde, LocalDateTime hasta) {
        return jdbc.query(SELECT + " WHERE p.fecha_hora >= ? AND p.fecha_hora < ? ORDER BY p.fecha_hora DESC",
                MAPPER, Timestamp.valueOf(desde), Timestamp.valueOf(hasta));
    }

    private Pedido conDetalles(Pedido p) {
        List<DetallePedido> detalles = jdbc.query("""
                SELECT d.*, pr.nombre AS producto FROM detalle_pedido d
                JOIN producto pr ON pr.id_producto = d.id_producto
                WHERE d.id_pedido = ? ORDER BY d.id_detalle""", DETALLE, p.getIdPedido());
        for (DetallePedido d : detalles) {
            d.setComplementos(jdbc.query("""
                    SELECT c.id_complemento, c.nombre, c.tipo FROM detalle_complemento dc
                    JOIN complemento c ON c.id_complemento = dc.id_complemento
                    WHERE dc.id_detalle = ? ORDER BY c.id_complemento""", JdbcComplementoDao.MAPPER, d.getIdDetalle()));
        }
        p.setDetalles(detalles);
        return p;
    }

    @Override
    public boolean updateEstado(int idPedido, EstadoPedido estado) {
        return jdbc.update("UPDATE pedido SET estado = ? WHERE id_pedido = ?", estado.name(), idPedido) == 1;
    }

    @Override
    public void replaceDetalles(Pedido p) {
        jdbc.update("DELETE FROM detalle_pedido WHERE id_pedido = ?", p.getIdPedido());
        insertDetalles(p);
        jdbc.update("UPDATE pedido SET total = ?, observacion = ? WHERE id_pedido = ?",
                p.getTotal(), p.getObservacion(), p.getIdPedido());
    }

    @Override
    public void updateObservacion(int idPedido, String observacion) {
        jdbc.update("UPDATE pedido SET observacion = ? WHERE id_pedido = ?", observacion, idPedido);
    }

    @Override
    public boolean existsCodigoExterno(int idPlataforma, String codigoExterno) {
        Integer n = jdbc.queryForObject("SELECT COUNT(*) FROM pedido WHERE id_plataforma = ? AND codigo_externo = ?",
                Integer.class, idPlataforma, codigoExterno);
        return n != null && n > 0;
    }

    @Override
    public int siguienteCorrelativo() {
        Integer max = jdbc.queryForObject("SELECT COALESCE(MAX(id_pedido), 0) FROM pedido", Integer.class);
        return (max == null ? 0 : max) + 1;
    }
}
