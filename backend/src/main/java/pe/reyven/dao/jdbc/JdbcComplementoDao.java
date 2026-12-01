package pe.reyven.dao.jdbc;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import pe.reyven.dao.ComplementoDao;
import pe.reyven.model.Complemento;
import pe.reyven.model.TipoComplemento;

import java.util.Collection;
import java.util.List;

@Repository
public class JdbcComplementoDao implements ComplementoDao {

    static final RowMapper<Complemento> MAPPER = (rs, i) -> {
        Complemento c = new Complemento();
        c.setIdComplemento(rs.getInt("id_complemento"));
        c.setNombre(rs.getString("nombre"));
        c.setTipo(TipoComplemento.valueOf(rs.getString("tipo")));
        return c;
    };

    private final JdbcTemplate jdbc;
    private final NamedParameterJdbcTemplate named;

    public JdbcComplementoDao(JdbcTemplate jdbc, NamedParameterJdbcTemplate named) {
        this.jdbc = jdbc;
        this.named = named;
    }

    @Override
    public List<Complemento> findAll() {
        return jdbc.query("SELECT id_complemento, nombre, tipo FROM complemento ORDER BY tipo DESC, id_complemento", MAPPER);
    }

    @Override
    public List<Complemento> findByIds(Collection<Integer> ids) {
        if (ids == null || ids.isEmpty()) return List.of();
        return named.query("SELECT id_complemento, nombre, tipo FROM complemento WHERE id_complemento IN (:ids)",
                new MapSqlParameterSource("ids", ids), MAPPER);
    }
}
