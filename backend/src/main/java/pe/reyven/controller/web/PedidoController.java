package pe.reyven.controller.web;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.reyven.model.Canal;
import pe.reyven.model.EstadoPedido;
import pe.reyven.model.Pedido;
import pe.reyven.service.CatalogoService;
import pe.reyven.service.NegocioException;
import pe.reyven.service.PedidoForm;
import pe.reyven.service.PedidoService;

import java.util.ArrayList;

/** Controlador de atención: CU01, CU02, CU05 (entrega) y CU06. */
@Controller
@RequestMapping("/pedidos")
public class PedidoController {

    private final PedidoService pedidoService;
    private final CatalogoService catalogoService;

    public PedidoController(PedidoService pedidoService, CatalogoService catalogoService) {
        this.pedidoService = pedidoService;
        this.catalogoService = catalogoService;
    }

    @GetMapping
    public String lista(Model model) {
        model.addAttribute("activos", pedidoService.colaDeCocina());
        model.addAttribute("jornada", pedidoService.pedidosDeLaJornada());
        return "pedidos/lista";
    }

    @GetMapping("/buscar")
    public String buscar(@RequestParam String numero, RedirectAttributes ra) {
        try {
            return "redirect:/pedidos/" + pedidoService.buscarPorNumero(numero).getIdPedido();
        } catch (NegocioException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/pedidos";
        }
    }

    @GetMapping("/nuevo")
    public String nuevo(@RequestParam(defaultValue = "LOCAL") Canal canal, Model model) {
        PedidoForm form = new PedidoForm();
        form.setCanal(canal);
        return formulario(model, form, null);
    }

    @PostMapping
    public String registrar(@ModelAttribute("form") PedidoForm form, HttpSession session, Model model, RedirectAttributes ra) {
        try {
            Pedido p = pedidoService.registrar(form, Sesion.usuario(session));
            ra.addFlashAttribute("ok", "Pedido " + p.getNumeroPedido() + " registrado y enviado a cocina.");
            return "redirect:/pedidos/" + p.getIdPedido();
        } catch (NegocioException e) {
            model.addAttribute("error", e.getMessage());
            return formulario(model, form, null);
        }
    }

    @GetMapping("/{id}")
    public String detalle(@PathVariable int id, Model model) {
        model.addAttribute("pedido", pedidoService.obtener(id));
        model.addAttribute("historial", pedidoService.historial(id));
        return "pedidos/detalle";
    }

    @PostMapping("/{id}/entregar")
    public String entregar(@PathVariable int id, HttpSession session, RedirectAttributes ra) {
        try {
            pedidoService.cambiarEstado(id, EstadoPedido.ENTREGADO, Sesion.usuario(session));
            ra.addFlashAttribute("ok", "Pedido marcado como entregado.");
        } catch (NegocioException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/pedidos/" + id;
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable int id, Model model) {
        Pedido p = pedidoService.obtener(id);
        PedidoForm form = new PedidoForm();
        form.setCanal(p.getCanal());
        form.setReferencia(p.getReferencia());
        form.setIdPlataforma(p.getIdPlataforma());
        form.setCodigoExterno(p.getCodigoExterno());
        form.setLineas(new ArrayList<>(p.getDetalles().stream().map(d -> new PedidoForm.Linea(d.getIdProducto(),
                d.getCantidad(), d.getComplementos().stream().map(c -> c.getIdComplemento()).toList(), d.getNota())).toList()));
        return formulario(model, form, p);
    }

    @PostMapping("/{id}/editar")
    public String guardarCambios(@PathVariable int id, @ModelAttribute("form") PedidoForm form, HttpSession session,
                                 Model model, RedirectAttributes ra) {
        try {
            pedidoService.modificar(id, form, Sesion.usuario(session));
            ra.addFlashAttribute("ok", "Cambios guardados. Cocina recibió el pedido con la marca MODIFICADO.");
            return "redirect:/pedidos/" + id;
        } catch (NegocioException e) {
            model.addAttribute("error", e.getMessage());
            return formulario(model, form, pedidoService.obtener(id));
        }
    }

    @PostMapping("/{id}/cancelar")
    public String cancelar(@PathVariable int id, @RequestParam(required = false) String motivo, HttpSession session,
                           RedirectAttributes ra) {
        try {
            pedidoService.cancelar(id, motivo, Sesion.usuario(session));
            ra.addFlashAttribute("ok", "Pedido cancelado y cocina notificada.");
        } catch (NegocioException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/pedidos/" + id;
    }

    private String formulario(Model model, PedidoForm form, Pedido editando) {
        model.addAttribute("form", form);
        model.addAttribute("editando", editando);
        model.addAttribute("carta", catalogoService.cartaPorCategoria());
        model.addAttribute("productos", catalogoService.productos());
        model.addAttribute("complementos", catalogoService.complementos());
        model.addAttribute("plataformas", catalogoService.plataformas());
        return "pedidos/form";
    }
}
