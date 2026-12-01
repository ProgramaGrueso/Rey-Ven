package pe.reyven.controller.api;

import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import pe.reyven.config.SesionInterceptor;
import pe.reyven.model.Pedido;
import pe.reyven.model.Usuario;
import pe.reyven.service.PedidoForm;
import pe.reyven.service.PedidoService;

import java.util.List;

/** API REST de pedidos (JSON) para clientes externos: tablet de cocina, carta React o integraciones. */
@RestController
@RequestMapping("/api/pedidos")
public class PedidoApiController {

    private final PedidoService pedidoService;

    public PedidoApiController(PedidoService pedidoService) { this.pedidoService = pedidoService; }

    @GetMapping("/activos")
    public List<Pedido> activos() { return pedidoService.colaDeCocina(); }

    @GetMapping("/{id}")
    public Pedido obtener(@PathVariable int id) { return pedidoService.obtener(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Pedido registrar(@RequestBody PedidoForm form, HttpSession session) {
        return pedidoService.registrar(form, (Usuario) session.getAttribute(SesionInterceptor.USUARIO));
    }

    @PatchMapping("/{id}/avanzar")
    public Pedido avanzar(@PathVariable int id, HttpSession session) {
        return pedidoService.avanzar(id, (Usuario) session.getAttribute(SesionInterceptor.USUARIO));
    }
}
