package pe.reyven.controller.web;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import pe.reyven.config.SesionInterceptor;
import pe.reyven.model.Usuario;
import pe.reyven.service.AuthService;
import pe.reyven.service.NegocioException;

/** Controlador de CU12 Iniciar sesión. */
@Controller
public class LoginController {

    private final AuthService authService;

    public LoginController(AuthService authService) { this.authService = authService; }

    @GetMapping("/login")
    public String formulario() { return "login"; }

    @PostMapping("/login")
    public String ingresar(@RequestParam String usuario, @RequestParam String clave, HttpSession session, Model model) {
        try {
            Usuario u = authService.iniciarSesion(usuario, clave);
            session.setAttribute(SesionInterceptor.USUARIO, u);
            return "redirect:" + SesionInterceptor.inicioPara(u.getRol());
        } catch (NegocioException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("usuario", usuario);
            return "login";
        }
    }

    @GetMapping("/logout")
    public String salir(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

    @GetMapping("/")
    public String inicio(HttpSession session) {
        Usuario u = (Usuario) session.getAttribute(SesionInterceptor.USUARIO);
        return "redirect:" + SesionInterceptor.inicioPara(u.getRol());
    }
}
