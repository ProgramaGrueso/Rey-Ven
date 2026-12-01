package pe.reyven.dao.jdbc;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import pe.reyven.dao.CatalogoAuxDao;
import pe.reyven.model.MedioPago;
import pe.reyven.model.PlataformaDelivery;

import java.util.List;
import java.util.Optional;

@Repository
public class JdbcCatalogoAuxDao implements CatalogoAuxDao {

    private final JdbcTemplate jdbc;

    public JdbcCatalogoAuxDao(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @Override
    public List<PlataformaDelivery> findPlataformas() {
        return jdbc.query("SELECT id_plataforma, nombre FROM plataforma_delivery ORDER BY id_plataforma", (rs, i) -> {
            PlataformaDelivery p = new PlataformaDelivery();
            p.setIdPlataforma(rs.getInt(1));
            p.setNombre(rs.getString(2));
            return p;
        });
    }

    @Override
    public Optional<PlataformaDelivery> findPlataforma(int id) {
        return findPlataformas().stream().filter(p -> p.getIdPlataforma() == id).findFirst();
    }

    @Override
    public List<MedioPago> findMediosPago() {
        return jdbc.query("SELECT id_medio_pago, nombre FROM medio_pago ORDER BY id_medio_pago", (rs, i) -> {
            MedioPago m = new MedioPago();
            m.setIdMedioPago(rs.getInt(1));
            m.setNombre(rs.getString(2));
            return m;
        });
    }

    @Override
    public Optional<MedioPago> findMedioPago(int id) {
        return findMediosPago().stream().filter(m -> m.getIdMedioPago() == id).findFirst();
    }
}
