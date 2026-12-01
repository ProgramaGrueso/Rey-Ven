package pe.reyven.controller.web;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import pe.reyven.service.NegocioException;

/** Muestra las reglas de negocio no capturadas como una página de aviso amigable. */
@ControllerAdvice(basePackages = "pe.reyven.controller.web")
public class WebErrores {
    @ExceptionHandler(NegocioException.class)
    public String negocio(NegocioException e, Model model) {
        model.addAttribute("mensaje", e.getMessage());
        return "aviso";
    }
}
