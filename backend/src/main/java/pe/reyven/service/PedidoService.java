package pe.reyven.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.reyven.dao.*;
import pe.reyven.model.*;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Lógica del ciclo de vida del pedido: CU01, CU02, CU03, CU04, CU05 y CU06.
 * Regla clave: el precio siempre se lee de la base de datos, nunca del cliente.
 */
@Service
public class PedidoService {

    private final PedidoDao pedidoDao;
    private final ProductoDao productoDao;
    private final ComplementoDao complementoDao;
    private final CatalogoAuxDao auxDao;
    private final HistorialEstadoDao historialDao;
    private final Clock clock;

    public PedidoService(PedidoDao pedidoDao, ProductoDao productoDao, ComplementoDao complementoDao,
                         CatalogoAuxDao auxDao, HistorialEstadoDao historialDao, Clock clock) {
        this.pedidoDao = pedidoDao;
        this.productoDao = productoDao;
        this.complementoDao = complementoDao;
        this.auxDao = auxDao;
        this.historialDao = historialDao;
        this.clock = clock;
    }

    /** CU01 / CU02: registra el pedido y lo envía a cocina (CU03, «include»). */
    @Transactional
    public Pedido registrar(PedidoForm form, Usuario usuario) {
        if (form.getCanal() == null) throw new NegocioException("Indique el canal del pedido.");
        Pedido p = new Pedido();
        p.setCanal(form.getCanal());
        p.setIdUsuario(usuario.getIdUsuario());
        if (form.getCanal() == Canal.DELIVERY) {
            if (form.getIdPlataforma() == null || auxDao.findPlataforma(form.getIdPlataforma()).isEmpty())
                throw new NegocioException("Seleccione la plataforma de delivery.");
            if (form.getCodigoExterno() == null || form.getCodigoExterno().isBlank())
                throw new NegocioException("Ingrese el código del pedido de la plataforma.");
            String codigo = form.getCodigoExterno().trim().toUpperCase();
            if (!form.isConfirmarDuplicado() && pedidoDao.existsCodigoExterno(form.getIdPlataforma(), codigo))
                throw new NegocioException("El código " + codigo + " ya fue registrado. Marque «confirmar duplicado» si es correcto.");
            p.setIdPlataforma(form.getIdPlataforma());
            p.setCodigoExterno(codigo);
            p.setReferencia(blankToDefault(form.getReferencia(),
                    auxDao.findPlataforma(form.getIdPlataforma()).get().getNombre() + " " + codigo));
        } else {
            if (form.getReferencia() == null || form.getReferencia().isBlank())
                throw new NegocioException("Ingrese la referencia del cliente (nombre o mesa).");
            p.setReferencia(form.getReferencia().trim());
        }
        p.setObservacion(blankToNull(form.getObservacion()));
        p.setDetalles(construirDetalles(form));
        p.setTotal(p.calcularTotal());
        LocalDateTime ahora = LocalDateTime.now(clock);
        p.setFechaHora(ahora);
        p.setEstado(EstadoPedido.REGISTRADO);
        p.setNumeroPedido(String.format("RV-%04d", pedidoDao.siguienteCorrelativo()));
        pedidoDao.insert(p);
        // CU03 Enviar pedido a cocina: queda en la cola (estado REGISTRADO) y se traza el evento.
        historialDao.insert(p.getIdPedido(), usuario.getIdUsuario(), EstadoPedido.REGISTRADO, ahora);
        return pedidoDao.findById(p.getIdPedido()).orElseThrow();
    }

    private List<DetallePedido> construirDetalles(PedidoForm form) {
        List<PedidoForm.Linea> lineas = form.getLineas() == null ? List.of()
                : form.getLineas().stream().filter(l -> l.getIdProducto() > 0).toList();
        if (lineas.isEmpty()) throw new NegocioException("El pedido no tiene productos.");
        return lineas.stream().map(l -> {
            if (l.getCantidad() <= 0 || l.getCantidad() > 50) throw new NegocioException("Cantidad no válida.");
            Producto pr = productoDao.findById(l.getIdProducto())
                    .orElseThrow(() -> new NegocioException("El producto seleccionado no existe."));
            if (!pr.isDisponible()) throw new NegocioException("«" + pr.getNombre() + "» no está disponible (agotado).");
            DetallePedido d = new DetallePedido();
            d.setIdProducto(pr.getIdProducto());
            d.setProducto(pr.getNombre());
            d.setCantidad(l.getCantidad());
            d.setPrecioUnitario(pr.getPrecio());           // precio leído de la BD
            d.setSubtotal(d.calcularSubtotal());
            d.setNota(blankToNull(l.getNota()));
            d.setComplementos(complementoDao.findByIds(l.getComplementos()));
            return d;
        }).toList();
    }

    /** CU04 Visualizar pedidos en cocina (orden de llegada). */
    public List<Pedido> colaDeCocina() { return pedidoDao.findActivos(); }

    public Pedido obtener(int idPedido) {
        return pedidoDao.findById(idPedido).orElseThrow(() -> new NegocioException("El pedido no existe."));
    }

    public Pedido buscarPorNumero(String numero) {
        return pedidoDao.findByNumero(numero.trim().toUpperCase())
                .orElseThrow(() -> new NegocioException("No se encontró el pedido " + numero + "."));
    }

    public List<HistorialEstado> historial(int idPedido) { return historialDao.findByPedido(idPedido); }

    public List<Pedido> pedidosDeLaJornada() {
        var hoy = Jornada.de(LocalDateTime.now(clock));
        return pedidoDao.findEntre(Jornada.inicio(hoy), Jornada.fin(hoy));
    }

    /** CU05 Actualizar estado del pedido (valida la transición con la máquina de estados del modelo). */
    @Transactional
    public Pedido cambiarEstado(int idPedido, EstadoPedido destino, Usuario usuario) {
        Pedido p = obtener(idPedido);
        if (destino == EstadoPedido.CANCELADO) throw new NegocioException("Use la opción «Cancelar pedido».");
        if (!p.getEstado().puedePasarA(destino))
            throw new NegocioException("Transición no permitida: " + p.getEstado().getEtiqueta() + " → " + destino.getEtiqueta() + ".");
        if (destino == EstadoPedido.ENTREGADO && usuario.getRol() == RolUsuario.COCINA)
            throw new NegocioException("La entrega la registra el personal de atención.");
        pedidoDao.updateEstado(idPedido, destino);
        historialDao.insert(idPedido, usuario.getIdUsuario(), destino, LocalDateTime.now(clock));
        return obtener(idPedido);
    }

    /** Avanza al siguiente estado operativo (botón único del KDS). */
    @Transactional
    public Pedido avanzar(int idPedido, Usuario usuario) {
        EstadoPedido siguiente = obtener(idPedido).getEstado().siguienteOperativo();
        if (siguiente == null) throw new NegocioException("El pedido ya está cerrado.");
        return cambiarEstado(idPedido, siguiente, usuario);
    }

    /** CU06 Modificar pedido. Si ya está en preparación, solo el propietario puede autorizarlo. */
    @Transactional
    public Pedido modificar(int idPedido, PedidoForm form, Usuario usuario) {
        Pedido p = obtener(idPedido);
        validarEditable(p, usuario);
        p.setDetalles(construirDetalles(form));
        p.setTotal(p.calcularTotal());
        String marca = "MODIFICADO " + LocalDateTime.now(clock).toLocalTime().withNano(0);
        p.setObservacion(blankToNull(form.getObservacion()) == null ? marca : form.getObservacion().trim() + " · " + marca);
        pedidoDao.replaceDetalles(p);
        historialDao.insert(idPedido, usuario.getIdUsuario(), p.getEstado(), LocalDateTime.now(clock));
        return obtener(idPedido);
    }

    /** CU06 Cancelar pedido registrando el motivo. */
    @Transactional
    public Pedido cancelar(int idPedido, String motivo, Usuario usuario) {
        Pedido p = obtener(idPedido);
        if (motivo == null || motivo.isBlank()) throw new NegocioException("Indique el motivo de la cancelación.");
        validarEditable(p, usuario);
        if (p.isPagado()) throw new NegocioException("El pedido ya fue cobrado; consulte con el propietario.");
        pedidoDao.updateEstado(idPedido, EstadoPedido.CANCELADO);
        pedidoDao.updateObservacion(idPedido, "CANCELADO: " + motivo.trim());
        historialDao.insert(idPedido, usuario.getIdUsuario(), EstadoPedido.CANCELADO, LocalDateTime.now(clock));
        return obtener(idPedido);
    }

    private void validarEditable(Pedido p, Usuario usuario) {
        if (p.getEstado().esFinal()) throw new NegocioException("El pedido ya está " + p.getEstado().getEtiqueta().toLowerCase() + ".");
        if (p.getEstado() != EstadoPedido.REGISTRADO && usuario.getRol() != RolUsuario.PROPIETARIO)
            throw new NegocioException("El pedido ya está en cocina: puede implicar rehacer el plato y requiere autorización del propietario.");
    }

    private static String blankToNull(String s) { return s == null || s.isBlank() ? null : s.trim(); }
    private static String blankToDefault(String s, String def) { return s == null || s.isBlank() ? def : s.trim(); }
}
