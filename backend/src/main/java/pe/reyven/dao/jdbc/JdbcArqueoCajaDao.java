package pe.reyven.dao.jdbc;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;
import pe.reyven.dao.ArqueoCajaDao;
import pe.reyven.model.ArqueoCaja;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcArqueoCajaDao implements ArqueoCajaDao {

    private static final String SELECT = """
            SELECT a.*, CONCAT(u.nombres, ' ', u.apellidos) AS usuario FROM arqueo_caja a JOIN usuario u ON u.id_usuario = a.id_usuario
            """;

    private static final RowMapper<ArqueoCaja> MAPPER = (rs, i) -> {
        ArqueoCaja a = new ArqueoCaja();
        a.setIdArqueo(rs.getInt("id_arqueo"));
        a.setIdUsuario(rs.getInt("id_usuario"));
        a.setUsuario(rs.getString("usuario"));
        a.setFechaJornada(rs.getDate("fecha_jornada").toLocalDate());
        a.setMontoSistema(rs.getBigDecimal("monto_sistema"));
        a.setMontoContado(rs.getBigDecimal("monto_contado"));
        a.setDiferencia(rs.getBigDecimal("diferencia"));
        a.setObservacion(rs.getString("observacion"));
        return a;
    };

    private final JdbcTemplate jdbc;

    public JdbcArqueoCajaDao(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @Override
    public ArqueoCaja insert(ArqueoCaja a) {
        GeneratedKeyHolder kh = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement("""
                    INSERT INTO arqueo_caja (id_usuario, fecha_jornada, monto_sistema, monto_contado, diferencia, observacion)
                    VALUES (?, ?, ?, ?, ?, ?)""", Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, a.getIdUsuario());
            ps.setDate(2, Date.valueOf(a.getFechaJornada()));
            ps.setBigDecimal(3, a.getMontoSistema());
            ps.setBigDecimal(4, a.getMontoContado());
            ps.setBigDecimal(5, a.getDiferencia());
            ps.setString(6, a.getObservacion());
            return ps;
        }, kh);
        a.setIdArqueo(kh.getKey().intValue());
        return a;
    }

    @Override
    public Optional<ArqueoCaja> findByFecha(LocalDate fechaJornada) {
        return jdbc.query(SELECT + " WHERE a.fecha_jornada = ?", MAPPER, Date.valueOf(fechaJornada)).stream().findFirst();
    }

    @Override
    public List<ArqueoCaja> findRecientes(int limite) {
        return jdbc.query(SELECT + " ORDER BY a.fecha_jornada DESC LIMIT ?", MAPPER, limite);
    }
}
