package mx.edu.utez.carwash.controller.tarjeta;

import jakarta.validation.Valid;
import mx.edu.utez.carwash.dto.tarjeta.RequestTarjetaDTO;
import mx.edu.utez.carwash.service.servicio.ServicioService;
import mx.edu.utez.carwash.service.tarjeta.TarjetaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class TarjetaController {

    private final TarjetaService tarjetaService;
    private final ServicioService servicioService;

    public TarjetaController(TarjetaService tarjetaService, ServicioService servicioService) {
        this.tarjetaService = tarjetaService;
        this.servicioService = servicioService;
    }

    @GetMapping("/tarjetas")
    public String listar(Model model) {
        model.addAttribute("tarjetas", tarjetaService.listar());
        return "tarjetas";
    }

    @PostMapping("/tarjetas")
    public String registrar(@Valid RequestTarjetaDTO payload, RedirectAttributes redirect) {
        tarjetaService.registrar(payload);
        redirect.addFlashAttribute("exito", "Tarjeta " + payload.getNumeroBinario().trim() + " registrada correctamente");
        return "redirect:/tarjetas";
    }

    @GetMapping("/buscador")
    public String buscar(@RequestParam(required = false) String tarjeta, Model model) {
        if (tarjeta != null && !tarjeta.isBlank()) {
            String codigo = tarjeta.trim();
            model.addAttribute("codigo", codigo);
            if (tarjetaService.esBinarioValido(codigo)) {
                model.addAttribute("resultado", servicioService.historialDeTarjeta(codigo));
            } else {
                model.addAttribute("error", "Tarjeta invalida: debe tener exactamente 8 digitos, solo 0 y 1");
            }
        }
        return "buscador";
    }
}
