package pe.reyven.dao.jdbc;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;
import pe.reyven.dao.ProductoDao;
import pe.reyven.model.Categoria;
import pe.reyven.model.Producto;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcProductoDao implements ProductoDao {

    private static final String SELECT = """
            SELECT p.id_producto, p.id_categoria, c.nombre AS categoria, p.nombre, p.descripcion, p.precio, p.disponible
            FROM producto p JOIN categoria c ON c.id_categoria = p.id_categoria
            """;

    private static final RowMapper<Producto> MAPPER = (rs, i) -> {
        Producto p = new Producto();
        p.setIdProducto(rs.getInt("id_producto"));
        p.setIdCategoria(rs.getInt("id_categoria"));
        p.setCategoria(rs.getString("categoria"));
        p.setNombre(rs.getString("nombre"));
        p.setDescripcion(rs.getString("descripcion"));
        p.setPrecio(rs.getBigDecimal("precio"));
        p.setDisponible(rs.getBoolean("disponible"));
        return p;
    };

    private final JdbcTemplate jdbc;

    public JdbcProductoDao(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @Override
    public List<Categoria> findCategorias() {
        return jdbc.query("SELECT id_categoria, nombre, orden FROM categoria ORDER BY orden", (rs, i) -> {
            Categoria c = new Categoria();
            c.setIdCategoria(rs.getInt("id_categoria"));
            c.setNombre(rs.getString("nombre"));
            c.setOrden(rs.getInt("orden"));
            return c;
        });
    }

    @Override
    public List<Producto> findAll() {
        return jdbc.query(SELECT + " ORDER BY c.orden, p.precio, p.nombre", MAPPER);
    }

    @Override
    public Optional<Producto> findById(int idProducto) {
        return jdbc.query(SELECT + " WHERE p.id_producto = ?", MAPPER, idProducto).stream().findFirst();
    }

    @Override
    public Producto insert(Producto p) {
        GeneratedKeyHolder kh = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO producto (id_categoria, nombre, descripcion, precio, disponible) VALUES (?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, p.getIdCategoria());
            ps.setString(2, p.getNombre());
            ps.setString(3, p.getDescripcion());
            ps.setBigDecimal(4, p.getPrecio());
            ps.setBoolean(5, p.isDisponible());
            return ps;
        }, kh);
        p.setIdProducto(kh.getKey().intValue());
        return p;
    }

    @Override
    public boolean update(int idProducto, String nombre, String descripcion, BigDecimal precio, int idCategoria) {
        return jdbc.update("UPDATE producto SET nombre = ?, descripcion = ?, precio = ?, id_categoria = ? WHERE id_producto = ?",
                nombre, descripcion, precio, idCategoria, idProducto) == 1;
    }

    @Override
    public boolean updateDisponible(int idProducto, boolean disponible) {
        return jdbc.update("UPDATE producto SET disponible = ? WHERE id_producto = ?", disponible, idProducto) == 1;
    }
}
