package pe.reyven.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import pe.reyven.dao.*;
import pe.reyven.model.*;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.Connection;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Crea el esquema y los datos maestros si la base de datos está vacía.
 * Con reyven.datos-demo=true genera además 7 jornadas de pedidos SIMULADOS para poblar los reportes.
 */
@Component
public class DataInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);
    public static final String CLAVE_DEMO = "reyven2026";

    private final DataSource dataSource;
    private final JdbcTemplate jdbc;
    private final UsuarioDao usuarioDao;
    private final ProductoDao productoDao;
    private final ComplementoDao complementoDao;
    private final PedidoDao pedidoDao;
    private final HistorialEstadoDao historialDao;
    private final PagoDao pagoDao;
    private final BCryptPasswordEncoder encoder;
    private final Clock clock;
    private final boolean datosDemo;

    public DataInitializer(DataSource dataSource, JdbcTemplate jdbc, UsuarioDao usuarioDao, ProductoDao productoDao,
                           ComplementoDao complementoDao, PedidoDao pedidoDao, HistorialEstadoDao historialDao,
                           PagoDao pagoDao, BCryptPasswordEncoder encoder, Clock clock,
                           @Value("${reyven.datos-demo:false}") boolean datosDemo) {
        this.dataSource = dataSource; this.jdbc = jdbc; this.usuarioDao = usuarioDao; this.productoDao = productoDao;
        this.complementoDao = complementoDao; this.pedidoDao = pedidoDao; this.historialDao = historialDao;
        this.pagoDao = pagoDao; this.encoder = encoder; this.clock = clock; this.datosDemo = datosDemo;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        if (existeTabla("rol")) return;
        log.info("Base de datos vacía: creando esquema y datos maestros de REY-VEN");
        new ResourceDatabasePopulator(new ClassPathResource("db/schema.sql"), new ClassPathResource("db/data.sql"))
                .execute(dataSource);
        crearUsuario("Aldo", "Salinas Bocanegra", "aldo", RolUsuario.PROPIETARIO);
        crearUsuario("Personal", "de atención", "atencion", RolUsuario.MESERO);
        crearUsuario("Personal", "de cocina", "cocina", RolUsuario.COCINA);
        if (datosDemo) generarPedidosSimulados();
    }

    private boolean existeTabla(String tabla) throws Exception {
        try (Connection c = dataSource.getConnection();
             var rs = c.getMetaData().getTables(c.getCatalog(), null, null, new String[]{"TABLE"})) {
            while (rs.next()) if (tabla.equalsIgnoreCase(rs.getString("TABLE_NAME"))) return true;
        }
        return false;
    }

    private void crearUsuario(String nombres, String apellidos, String usuario, RolUsuario rol) {
        Usuario u = new Usuario();
        u.setNombres(nombres); u.setApellidos(apellidos); u.setNombreUsuario(usuario);
        u.setClaveHash(encoder.encode(CLAVE_DEMO)); u.setRol(rol); u.setActivo(true);
        usuarioDao.insert(u);
    }

    // ------------------------------------------------------------------ datos simulados de demostración
    private void generarPedidosSimulados() {
        Random rnd = new Random(2026);
        List<Producto> carta = productoDao.findAll().stream().filter(Producto::isDisponible).toList();
        List<Complemento> cremas = complementoDao.findAll().stream().filter(c -> c.getTipo() == TipoComplemento.CREMA).toList();
        int atencion = usuarioDao.findByNombreUsuario("atencion").orElseThrow().getIdUsuario();
        int cocina = usuarioDao.findByNombreUsuario("cocina").orElseThrow().getIdUsuario();
        int aldo = usuarioDao.findByNombreUsuario("aldo").orElseThrow().getIdUsuario();
        // Pesos por hora (18 h … 1 h) y popularidad por producto, para que los KPI tengan forma realista.
        int[] horas = {18, 19, 20, 21, 22, 23, 0, 1};
        int[] pesoHora = {4, 8, 13, 16, 14, 10, 6, 3};
        double[] popularidad = carta.stream().mapToDouble(p -> {
            String n = p.getNombre();
            if (n.contains("Salchipapa Clásica") || n.equals("Pecho") || n.contains("Hamburguesa Clásica")) return 9;
            if (n.contains("Inca Kola") || n.contains("Coca Cola") || n.contains("Salchi Pollo Rey Ven")) return 7;
            if (n.startsWith("Salchi") || n.startsWith("Hamburguesa") || n.startsWith("Encuentro")) return 4;
            if (n.contains("Agua") || n.contains("Jugo")) return 2;
            return 1.2;
        }).toArray();

        LocalDate hoy = pe.reyven.service.Jornada.de(LocalDateTime.now(clock));
        int correlativo = 1;
        for (int dia = 7; dia >= 1; dia--) {
            LocalDate jornada = hoy.minusDays(dia);
            boolean finDeSemana = jornada.getDayOfWeek().getValue() >= 5;
            int total = finDeSemana ? 55 + rnd.nextInt(20) : 32 + rnd.nextInt(15);
            for (int k = 0; k < total; k++) {
                int hora = horas[elegir(rnd, Arrays.stream(pesoHora).asDoubleStream().toArray())];
                LocalDateTime t = (hora < 6 ? jornada.plusDays(1) : jornada).atTime(hora, rnd.nextInt(60), rnd.nextInt(60));
                Pedido p = nuevoPedido(rnd, carta, cremas, popularidad, atencion, t, correlativo++);
                boolean cancelado = rnd.nextInt(100) < 3;
                p.setEstado(cancelado ? EstadoPedido.CANCELADO : EstadoPedido.ENTREGADO);
                if (cancelado) p.setObservacion("CANCELADO: cliente desistió");
                pedidoDao.insert(p);
                historialDao.insert(p.getIdPedido(), atencion, EstadoPedido.REGISTRADO, t);
                if (cancelado) { historialDao.insert(p.getIdPedido(), atencion, EstadoPedido.CANCELADO, t.plusMinutes(2)); continue; }
                int cola = 1 + rnd.nextInt(finDeSemana ? 6 : 3);
                int prep = 7 + rnd.nextInt(9);
                LocalDateTime t1 = t.plusMinutes(cola), t2 = t1.plusMinutes(prep), t3 = t2.plusMinutes(1 + rnd.nextInt(3));
                historialDao.insert(p.getIdPedido(), cocina, EstadoPedido.EN_PREPARACION, t1);
                historialDao.insert(p.getIdPedido(), cocina, EstadoPedido.LISTO, t2);
                historialDao.insert(p.getIdPedido(), atencion, EstadoPedido.ENTREGADO, t3);
                Pago pago = new Pago();
                pago.setIdPedido(p.getIdPedido());
                int medio = 1 + elegir(rnd, new double[]{40, 38, 15, 7});
                pago.setIdMedioPago(medio);
                pago.setIdUsuario(aldo);
                pago.setMonto(p.getTotal());
                pago.setMontoRecibido(medio == 1 ? p.getTotal() : null);
                pago.setFechaHora(t3);
                pagoDao.insert(pago);
            }
        }
        // Cola actual de cocina para la demostración del KDS
        LocalDateTime ahora = LocalDateTime.now(clock);
        EstadoPedido[] estados = {EstadoPedido.LISTO, EstadoPedido.EN_PREPARACION, EstadoPedido.EN_PREPARACION,
                EstadoPedido.REGISTRADO, EstadoPedido.REGISTRADO, EstadoPedido.REGISTRADO};
        int[] minutosAtras = {16, 11, 8, 5, 3, 1};
        for (int k = 0; k < estados.length; k++) {
            LocalDateTime t = ahora.minusMinutes(minutosAtras[k]).withNano(0);
            Pedido p = nuevoPedido(rnd, carta, cremas, popularidad, atencion, t, correlativo++);
            if (k == 2 || k == 4) {
                p.setCanal(Canal.DELIVERY);
                p.setIdPlataforma(k == 2 ? 1 : 2);
                p.setCodigoExterno(k == 2 ? "PY-58213" : "DD-90417");
                p.setReferencia(k == 2 ? "Pedidos Ya PY-58213" : "Didi Food DD-90417");
            }
            if (k == 3) p.getDetalles().get(0).setNota("Sin ensalada, cremas aparte");
            p.setEstado(estados[k]);
            pedidoDao.insert(p);
            historialDao.insert(p.getIdPedido(), atencion, EstadoPedido.REGISTRADO, t);
            if (estados[k] != EstadoPedido.REGISTRADO) historialDao.insert(p.getIdPedido(), cocina, EstadoPedido.EN_PREPARACION, t.plusMinutes(2));
            if (estados[k] == EstadoPedido.LISTO) historialDao.insert(p.getIdPedido(), cocina, EstadoPedido.LISTO, t.plusMinutes(13));
        }
        log.info("Se generaron {} pedidos SIMULADOS de demostración", correlativo - 1);
    }

    private Pedido nuevoPedido(Random rnd, List<Producto> carta, List<Complemento> cremas, double[] pop,
                               int idUsuario, LocalDateTime t, int correlativo) {
        Pedido p = new Pedido();
        p.setNumeroPedido(String.format("RV-%04d", correlativo));
        p.setIdUsuario(idUsuario);
        p.setFechaHora(t);
        boolean delivery = rnd.nextInt(100) < 30;
        p.setCanal(delivery ? Canal.DELIVERY : Canal.LOCAL);
        if (delivery) {
            int plat = 1 + rnd.nextInt(2);
            p.setIdPlataforma(plat);
            p.setCodigoExterno((plat == 1 ? "PY-" : "DD-") + (10000 + rnd.nextInt(89999)));
            p.setReferencia((plat == 1 ? "Pedidos Ya " : "Didi Food ") + p.getCodigoExterno());
        } else {
            p.setReferencia(rnd.nextBoolean() ? "Mesa " + (1 + rnd.nextInt(8)) : "Para llevar");
        }
        int lineas = 1 + rnd.nextInt(3);
        Set<Integer> usados = new HashSet<>();
        for (int i = 0; i < lineas; i++) {
            int idx = elegir(rnd, pop);
            if (!usados.add(idx)) continue;
            Producto pr = carta.get(idx);
            DetallePedido d = new DetallePedido();
            d.setIdProducto(pr.getIdProducto());
            d.setCantidad(1 + (rnd.nextInt(10) < 2 ? 1 : 0));
            d.setPrecioUnitario(pr.getPrecio());
            d.setSubtotal(d.calcularSubtotal());
            if (pr.getIdCategoria() <= 4) {
                List<Complemento> cs = new ArrayList<>(cremas);
                Collections.shuffle(cs, rnd);
                d.setComplementos(cs.subList(0, 1 + rnd.nextInt(3)));
            }
            p.getDetalles().add(d);
        }
        p.setTotal(p.calcularTotal());
        return p;
    }

    private static int elegir(Random rnd, double[] pesos) {
        double total = Arrays.stream(pesos).sum(), r = rnd.nextDouble() * total;
        for (int i = 0; i < pesos.length; i++) { r -= pesos[i]; if (r <= 0) return i; }
        return pesos.length - 1;
    }
}
