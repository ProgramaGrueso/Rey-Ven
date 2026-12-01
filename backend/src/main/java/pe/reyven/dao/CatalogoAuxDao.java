package pe.reyven.dao;

import pe.reyven.model.MedioPago;
import pe.reyven.model.PlataformaDelivery;

import java.util.List;
import java.util.Optional;

/** Tablas maestras pequeñas: plataformas de delivery y medios de pago. */
public interface CatalogoAuxDao {
    List<PlataformaDelivery> findPlataformas();
    Optional<PlataformaDelivery> findPlataforma(int idPlataforma);
    List<MedioPago> findMediosPago();
    Optional<MedioPago> findMedioPago(int idMedioPago);
}
