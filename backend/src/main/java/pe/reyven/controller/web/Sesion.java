package pe.reyven.controller.web;

import jakarta.servlet.http.HttpSession;
import pe.reyven.config.SesionInterceptor;
import pe.reyven.model.Usuario;

final class Sesion {
    private Sesion() { }
    static Usuario usuario(HttpSession s) { return (Usuario) s.getAttribute(SesionInterceptor.USUARIO); }
}
