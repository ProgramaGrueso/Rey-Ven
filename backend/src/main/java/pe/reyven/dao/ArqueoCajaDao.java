package pe.reyven.dao;

import pe.reyven.model.ArqueoCaja;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** Cierres de caja de cada jornada (paquete Cobranza). */
public interface ArqueoCajaDao {
    ArqueoCaja insert(ArqueoCaja arqueo);
    Optional<ArqueoCaja> findByFecha(LocalDate fechaJornada);
    List<ArqueoCaja> findRecientes(int limite);
}
