package pe.reyven.dao;

import pe.reyven.model.EstadoPedido;
import pe.reyven.model.HistorialEstado;

import java.time.LocalDateTime;
import java.util.List;

/** Trazabilidad de los cambios de estado (RNF05). */
public interface HistorialEstadoDao {
    void insert(int idPedido, int idUsuario, EstadoPedido estado, LocalDateTime fechaHora);
    List<HistorialEstado> findByPedido(int idPedido);
}
