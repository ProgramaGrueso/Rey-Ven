package pe.reyven.controller.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.reyven.model.RolUsuario;
import pe.reyven.service.NegocioException;
import pe.reyven.service.UsuarioService;

/** CU10 Gestionar usuarios y roles. */
@Controller
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) { this.usuarioService = usuarioService; }

    @GetMapping
    public String lista(Model model) {
        model.addAttribute("usuarios", usuarioService.listar());
        model.addAttribute("roles", RolUsuario.values());
        return "usuarios";
    }

    @PostMapping
    public String registrar(@RequestParam String nombres, @RequestParam String apellidos, @RequestParam String nombreUsuario,
                            @RequestParam String clave, @RequestParam RolUsuario rol, RedirectAttributes ra) {
        try {
            usuarioService.registrar(nombres, apellidos, nombreUsuario, clave, rol);
            ra.addFlashAttribute("ok", "Usuario creado.");
        } catch (NegocioException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/usuarios";
    }

    @PostMapping("/{id}/estado")
    public String estado(@PathVariable int id, @RequestParam boolean activo, RedirectAttributes ra) {
        try {
            usuarioService.cambiarEstado(id, activo);
            ra.addFlashAttribute("ok", activo ? "Usuario activado." : "Usuario desactivado.");
        } catch (NegocioException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/usuarios";
    }
}
