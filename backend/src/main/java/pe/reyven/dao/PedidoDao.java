package pe.reyven.dao;

import pe.reyven.model.EstadoPedido;
import pe.reyven.model.Pedido;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/** Acceso a datos de pedidos y sus detalles (paquete Pedidos). */
public interface PedidoDao {
    /** Inserta el pedido con todos sus detalles y complementos. */
    Pedido insert(Pedido pedido);
    Optional<Pedido> findById(int idPedido);
    Optional<Pedido> findByNumero(String numeroPedido);
    /** Pedidos visibles en cocina y atención: no entregados ni cancelados, en orden de llegada. */
    List<Pedido> findActivos();
    /** Pedidos no cancelados y sin pago registrado. */
    List<Pedido> findPorCobrar();
    List<Pedido> findEntre(LocalDateTime desde, LocalDateTime hasta);
    boolean updateEstado(int idPedido, EstadoPedido estado);
    /** Reemplaza los detalles del pedido (modificación, CU06). */
    void replaceDetalles(Pedido pedido);
    void updateObservacion(int idPedido, String observacion);
    boolean existsCodigoExterno(int idPlataforma, String codigoExterno);
    int siguienteCorrelativo();
}
