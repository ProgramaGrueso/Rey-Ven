package pe.reyven.controller.web;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.reyven.service.NegocioException;
import pe.reyven.service.PedidoService;

import java.time.Clock;
import java.time.LocalDateTime;

/** Pantalla de cocina (KDS): CU04 Visualizar pedidos y CU05 Actualizar estado. Sin precios ni ventas. */
@Controller
@RequestMapping("/cocina")
public class CocinaController {

    private final PedidoService pedidoService;
    private final Clock clock;

    public CocinaController(PedidoService pedidoService, Clock clock) {
        this.pedidoService = pedidoService;
        this.clock = clock;
    }

    @GetMapping
    public String cola(Model model) {
        model.addAttribute("pedidos", pedidoService.colaDeCocina());
        model.addAttribute("ahora", LocalDateTime.now(clock));
        return "cocina";
    }

    @PostMapping("/{id}/avanzar")
    public String avanzar(@PathVariable int id, HttpSession session, RedirectAttributes ra) {
        try {
            pedidoService.avanzar(id, Sesion.usuario(session));
        } catch (NegocioException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/cocina";
    }
}
