package pe.reyven.dao.jdbc;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;
import pe.reyven.dao.UsuarioDao;
import pe.reyven.model.RolUsuario;
import pe.reyven.model.Usuario;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcUsuarioDao implements UsuarioDao {

    private static final String SELECT = """
            SELECT u.id_usuario, r.nombre AS rol, u.nombres, u.apellidos, u.nombre_usuario, u.clave_hash, u.activo
            FROM usuario u JOIN rol r ON r.id_rol = u.id_rol
            """;

    private static final RowMapper<Usuario> MAPPER = (rs, i) -> {
        Usuario u = new Usuario();
        u.setIdUsuario(rs.getInt("id_usuario"));
        u.setRol(RolUsuario.valueOf(rs.getString("rol")));
        u.setNombres(rs.getString("nombres"));
        u.setApellidos(rs.getString("apellidos"));
        u.setNombreUsuario(rs.getString("nombre_usuario"));
        u.setClaveHash(rs.getString("clave_hash"));
        u.setActivo(rs.getBoolean("activo"));
        return u;
    };

    private final JdbcTemplate jdbc;

    public JdbcUsuarioDao(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @Override
    public Optional<Usuario> findByNombreUsuario(String nombreUsuario) {
        return jdbc.query(SELECT + " WHERE u.nombre_usuario = ?", MAPPER, nombreUsuario).stream().findFirst();
    }

    @Override
    public Optional<Usuario> findById(int idUsuario) {
        return jdbc.query(SELECT + " WHERE u.id_usuario = ?", MAPPER, idUsuario).stream().findFirst();
    }

    @Override
    public List<Usuario> findAll() {
        return jdbc.query(SELECT + " ORDER BY r.id_rol, u.nombres", MAPPER);
    }

    @Override
    public Usuario insert(Usuario u) {
        GeneratedKeyHolder kh = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement("""
                    INSERT INTO usuario (id_rol, nombres, apellidos, nombre_usuario, clave_hash, activo)
                    VALUES ((SELECT id_rol FROM rol WHERE nombre = ?), ?, ?, ?, ?, ?)""",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, u.getRol().name());
            ps.setString(2, u.getNombres());
            ps.setString(3, u.getApellidos());
            ps.setString(4, u.getNombreUsuario());
            ps.setString(5, u.getClaveHash());
            ps.setBoolean(6, u.isActivo());
            return ps;
        }, kh);
        u.setIdUsuario(kh.getKey().intValue());
        return u;
    }

    @Override
    public boolean updateActivo(int idUsuario, boolean activo) {
        return jdbc.update("UPDATE usuario SET activo = ? WHERE id_usuario = ?", activo, idUsuario) == 1;
    }

    @Override
    public int countActivosPorRol(RolUsuario rol) {
        Integer n = jdbc.queryForObject("""
                SELECT COUNT(*) FROM usuario u JOIN rol r ON r.id_rol = u.id_rol
                WHERE r.nombre = ? AND u.activo = TRUE""", Integer.class, rol.name());
        return n == null ? 0 : n;
    }
}
