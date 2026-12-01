package pe.reyven.controller.api;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.reyven.model.Categoria;
import pe.reyven.model.Producto;
import pe.reyven.service.CatalogoService;

import java.util.List;

/** API pública de la carta, consumida por la carta digital React (frontend del repositorio). */
@RestController
@RequestMapping("/api/menu")
public class MenuApiController {

    private final CatalogoService catalogoService;

    public MenuApiController(CatalogoService catalogoService) { this.catalogoService = catalogoService; }

    @GetMapping
    public List<Producto> productos() { return catalogoService.productos(); }

    @GetMapping("/categorias")
    public List<Categoria> categorias() { return catalogoService.categorias(); }
}
