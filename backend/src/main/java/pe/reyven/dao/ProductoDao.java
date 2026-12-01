package pe.reyven.dao;

import pe.reyven.model.Categoria;
import pe.reyven.model.Producto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/** Acceso a datos de la carta (paquete Catálogo). */
public interface ProductoDao {
    List<Categoria> findCategorias();
    List<Producto> findAll();
    Optional<Producto> findById(int idProducto);
    Producto insert(Producto producto);
    boolean update(int idProducto, String nombre, String descripcion, BigDecimal precio, int idCategoria);
    boolean updateDisponible(int idProducto, boolean disponible);
}
