package pe.reyven.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.reyven.dao.CatalogoAuxDao;
import pe.reyven.dao.ComplementoDao;
import pe.reyven.dao.ProductoDao;
import pe.reyven.model.*;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** CU09 Gestionar catálogo de productos y consultas de tablas maestras. */
@Service
public class CatalogoService {

    private final ProductoDao productoDao;
    private final ComplementoDao complementoDao;
    private final CatalogoAuxDao auxDao;

    public CatalogoService(ProductoDao productoDao, ComplementoDao complementoDao, CatalogoAuxDao auxDao) {
        this.productoDao = productoDao;
        this.complementoDao = complementoDao;
        this.auxDao = auxDao;
    }

    /** Carta agrupada por categoría, en el orden del menú. */
    public Map<String, List<Producto>> cartaPorCategoria() {
        Map<String, List<Producto>> carta = new LinkedHashMap<>();
        for (Categoria c : productoDao.findCategorias()) carta.put(c.getNombre(), new java.util.ArrayList<>());
        for (Producto p : productoDao.findAll()) carta.get(p.getCategoria()).add(p);
        return carta;
    }

    public List<Producto> productos() { return productoDao.findAll(); }
    public List<Categoria> categorias() { return productoDao.findCategorias(); }
    public List<Complemento> complementos() { return complementoDao.findAll(); }
    public List<PlataformaDelivery> plataformas() { return auxDao.findPlataformas(); }
    public List<MedioPago> mediosPago() { return auxDao.findMediosPago(); }

    @Transactional
    public void cambiarDisponibilidad(int idProducto, boolean disponible) {
        if (!productoDao.updateDisponible(idProducto, disponible)) throw new NegocioException("El producto no existe.");
    }

    @Transactional
    public Producto guardar(Integer idProducto, String nombre, String descripcion, BigDecimal precio, int idCategoria) {
        if (nombre == null || nombre.isBlank()) throw new NegocioException("Ingrese el nombre del producto.");
        if (precio == null || precio.signum() <= 0) throw new NegocioException("El precio debe ser mayor que cero.");
        if (productoDao.findCategorias().stream().noneMatch(c -> c.getIdCategoria() == idCategoria))
            throw new NegocioException("Seleccione una categoría válida.");
        if (idProducto == null) {
            Producto p = new Producto();
            p.setNombre(nombre.trim());
            p.setDescripcion(descripcion);
            p.setPrecio(precio);
            p.setIdCategoria(idCategoria);
            p.setDisponible(true);
            return productoDao.insert(p);
        }
        if (!productoDao.update(idProducto, nombre.trim(), descripcion, precio, idCategoria))
            throw new NegocioException("El producto no existe.");
        return productoDao.findById(idProducto).orElseThrow();
    }
}
