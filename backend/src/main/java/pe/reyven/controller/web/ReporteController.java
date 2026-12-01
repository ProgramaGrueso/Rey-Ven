package pe.reyven.controller.web;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import pe.reyven.service.CajaService;
import pe.reyven.service.NegocioException;
import pe.reyven.service.ReporteService;

import java.time.LocalDate;

/** CU11 Generar reportes e indicadores (KPI). Panel inicial del propietario. */
@Controller
@RequestMapping("/reportes")
public class ReporteController {

    private final ReporteService reporteService;
    private final CajaService cajaService;

    public ReporteController(ReporteService reporteService, CajaService cajaService) {
        this.reporteService = reporteService;
        this.cajaService = cajaService;
    }

    @GetMapping
    public String panel(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
                        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
                        Model model) {
        LocalDate h = hasta == null ? cajaService.jornadaActual().minusDays(1) : hasta;
        LocalDate d = desde == null ? h.minusDays(6) : desde;
        model.addAttribute("desde", d);
        model.addAttribute("hasta", h);
        try {
            model.addAttribute("k", reporteService.calcular(d, h));
        } catch (NegocioException e) {
            model.addAttribute("error", e.getMessage());
        }
        return "reportes";
    }
}
