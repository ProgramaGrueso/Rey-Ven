package pe.reyven.controller.web;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/** Atributos disponibles en todas las vistas. */
@ControllerAdvice(basePackages = "pe.reyven.controller.web")
public class ModeloGlobal {

    private final boolean datosDemo;

    public ModeloGlobal(@Value("${reyven.datos-demo:false}") boolean datosDemo) { this.datosDemo = datosDemo; }

    @ModelAttribute("modoDemo")
    public boolean modoDemo() { return datosDemo; }
}
