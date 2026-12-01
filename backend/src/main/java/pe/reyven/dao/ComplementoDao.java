package pe.reyven.dao;

import pe.reyven.model.Complemento;

import java.util.Collection;
import java.util.List;

/** Cremas y acompañamientos (paquete Catálogo). */
public interface ComplementoDao {
    List<Complemento> findAll();
    List<Complemento> findByIds(Collection<Integer> ids);
}
