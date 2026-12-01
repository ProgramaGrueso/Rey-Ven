package pe.reyven.dao.jdbc;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import pe.reyven.dao.HistorialEstadoDao;
import pe.reyven.model.EstadoPedido;
import pe.reyven.model.HistorialEstado;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public class JdbcHistorialEstadoDao implements HistorialEstadoDao {

    private final JdbcTemplate jdbc;

    public JdbcHistorialEstadoDao(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @Override
    public void insert(int idPedido, int idUsuario, EstadoPedido estado, LocalDateTime fechaHora) {
        jdbc.update("INSERT INTO historial_estado (id_pedido, id_usuario, estado, fecha_hora) VALUES (?, ?, ?, ?)",
                idPedido, idUsuario, estado.name(), Timestamp.valueOf(fechaHora));
    }

    @Override
    public List<HistorialEstado> findByPedido(int idPedido) {
        return jdbc.query("""
                SELECT h.id_historial, h.id_pedido, h.id_usuario, CONCAT(u.nombres, ' ', u.apellidos) AS usuario, h.estado, h.fecha_hora
                FROM historial_estado h JOIN usuario u ON u.id_usuario = h.id_usuario
                WHERE h.id_pedido = ? ORDER BY h.fecha_hora, h.id_historial""", (rs, i) -> {
            HistorialEstado h = new HistorialEstado();
            h.setIdHistorial(rs.getInt("id_historial"));
            h.setIdPedido(rs.getInt("id_pedido"));
            h.setIdUsuario(rs.getInt("id_usuario"));
            h.setUsuario(rs.getString("usuario"));
            h.setEstado(EstadoPedido.valueOf(rs.getString("estado")));
            h.setFechaHora(rs.getTimestamp("fecha_hora").toLocalDateTime());
            return h;
        }, idPedido);
    }
}
