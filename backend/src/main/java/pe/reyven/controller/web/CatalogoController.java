package pe.reyven.controller.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.reyven.service.CatalogoService;
import pe.reyven.service.NegocioException;

import java.math.BigDecimal;

/** CU09 Gestionar catálogo de productos. */
@Controller
@RequestMapping("/catalogo")
public class CatalogoController {

    private final CatalogoService catalogoService;

    public CatalogoController(CatalogoService catalogoService) { this.catalogoService = catalogoService; }

    @GetMapping
    public String lista(Model model) {
        model.addAttribute("carta", catalogoService.cartaPorCategoria());
        model.addAttribute("categorias", catalogoService.categorias());
        return "catalogo";
    }

    @PostMapping("/{id}/disponible")
    public String disponibilidad(@PathVariable int id, @RequestParam boolean disponible, RedirectAttributes ra) {
        catalogoService.cambiarDisponibilidad(id, disponible);
        ra.addFlashAttribute("ok", disponible ? "Producto disponible nuevamente." : "Producto marcado como agotado.");
        return "redirect:/catalogo";
    }

    @PostMapping
    public String guardar(@RequestParam(required = false) Integer idProducto, @RequestParam String nombre,
                          @RequestParam(required = false) String descripcion,
                          @RequestParam(required = false) BigDecimal precio, @RequestParam int idCategoria,
                          RedirectAttributes ra) {
        try {
            var p = catalogoService.guardar(idProducto, nombre, descripcion, precio, idCategoria);
            ra.addFlashAttribute("ok", "«" + p.getNombre() + "» guardado.");
        } catch (NegocioException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/catalogo";
    }
}
