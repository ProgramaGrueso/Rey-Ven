package pe.reyven.controller.web;

import jakarta.servlet.http.HttpSession;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.reyven.service.CajaService;
import pe.reyven.service.CatalogoService;
import pe.reyven.service.NegocioException;
import pe.reyven.service.PedidoService;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Caja del propietario: CU07 Registrar pago y comprobante · CU08 Arqueo de caja. */
@Controller
@RequestMapping("/caja")
public class CajaController {

    private final CajaService cajaService;
    private final PedidoService pedidoService;
    private final CatalogoService catalogoService;

    public CajaController(CajaService cajaService, PedidoService pedidoService, CatalogoService catalogoService) {
        this.cajaService = cajaService;
        this.pedidoService = pedidoService;
        this.catalogoService = catalogoService;
    }

    @GetMapping
    public String porCobrar(Model model) {
        model.addAttribute("pedidos", cajaService.porCobrar());
        return "caja/lista";
    }

    @GetMapping("/{id}")
    public String formCobro(@PathVariable int id, Model model) {
        model.addAttribute("pedido", pedidoService.obtener(id));
        model.addAttribute("medios", catalogoService.mediosPago());
        return "caja/cobrar";
    }

    @PostMapping("/{id}")
    public String cobrar(@PathVariable int id, @RequestParam int idMedioPago,
                         @RequestParam(required = false) BigDecimal montoRecibido,
                         @RequestParam(required = false) String serie, @RequestParam(required = false) String numero,
                         HttpSession session, Model model, RedirectAttributes ra) {
        try {
            var r = cajaService.cobrar(id, idMedioPago, montoRecibido, serie, numero, Sesion.usuario(session));
            String msg = "Cobro registrado (" + r.pago().getMedioPago() + ", S/ " + r.pago().getMonto() + ").";
            if (r.vuelto().signum() > 0) msg += " Vuelto: S/ " + r.vuelto() + ".";
            if (r.comprobante() != null) msg += " Boleta " + r.comprobante().getSerie() + "-" + r.comprobante().getNumero() + " asociada.";
            ra.addFlashAttribute("ok", msg);
            return "redirect:/caja";
        } catch (NegocioException e) {
            model.addAttribute("error", e.getMessage());
            return formCobro(id, model);
        }
    }

    @GetMapping("/arqueo")
    public String arqueo(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate jornada,
                         Model model) {
        LocalDate j = jornada == null ? cajaService.jornadaActual() : jornada;
        var totales = cajaService.totalesJornada(j);
        model.addAttribute("jornada", j);
        model.addAttribute("totales", totales);
        model.addAttribute("totalGeneral", totales.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add));
        model.addAttribute("efectivo", totales.getOrDefault(CajaService.EFECTIVO, BigDecimal.ZERO));
        model.addAttribute("arqueos", cajaService.arqueosRecientes());
        return "caja/arqueo";
    }

    @PostMapping("/arqueo")
    public String registrarArqueo(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate jornada,
                                  @RequestParam(required = false) BigDecimal montoContado,
                                  @RequestParam(required = false) String observacion,
                                  HttpSession session, RedirectAttributes ra) {
        try {
            var a = cajaService.registrarArqueo(jornada, montoContado, observacion, Sesion.usuario(session));
            ra.addFlashAttribute("ok", "Arqueo guardado. Diferencia: S/ " + a.getDiferencia() + ".");
        } catch (NegocioException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/caja/arqueo?jornada=" + jornada;
    }
}
