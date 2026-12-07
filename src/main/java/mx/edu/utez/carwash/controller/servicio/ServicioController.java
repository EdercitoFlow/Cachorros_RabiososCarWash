package mx.edu.utez.carwash.controller.servicio;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import mx.edu.utez.carwash.dto.servicio.RequestVentaDTO;
import mx.edu.utez.carwash.dto.servicio.ResponseHistorialTarjetaDTO;
import mx.edu.utez.carwash.dto.servicio.ResponseServicioDTO;
import mx.edu.utez.carwash.service.paquete.PaqueteService;
import mx.edu.utez.carwash.service.servicio.ServicioService;
import mx.edu.utez.carwash.service.tarjeta.TarjetaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ServicioController {

    private final ServicioService servicioService;
    private final PaqueteService paqueteService;
    private final TarjetaService tarjetaService;

    public ServicioController(ServicioService servicioService,
                              PaqueteService paqueteService,
                              TarjetaService tarjetaService) {
        this.servicioService = servicioService;
        this.paqueteService = paqueteService;
        this.tarjetaService = tarjetaService;
    }

    @GetMapping("/ventas/nueva")
    public String formulario(@RequestParam(required = false) String tarjeta,
                             @RequestParam(required = false) String nombreCliente,
                             @RequestParam(required = false) String matriculas,
                             @RequestParam(required = false) Long paqueteId,
                             Model model) {
        model.addAttribute("paquetes", paqueteService.listarActivos());
        model.addAttribute("ultima", servicioService.ultimaVenta());
        model.addAttribute("nombre", nombreCliente);
        model.addAttribute("placas", matriculas);
        model.addAttribute("paqueteSel", paqueteId);
        model.addAttribute("gratis", false);

        if (tarjeta != null && !tarjeta.isBlank()) {
            String codigo = tarjeta.trim();
            model.addAttribute("codigo", codigo);
            if (tarjetaService.esBinarioValido(codigo)) {
                ResponseHistorialTarjetaDTO resultado = servicioService.historialDeTarjeta(codigo);
                model.addAttribute("resultado", resultado);
                model.addAttribute("gratis", resultado.isProximaGratis());
            } else {
                model.addAttribute("error", "Tarjeta invalida: debe tener exactamente 8 digitos, solo 0 y 1");
            }
        }

        return "ventas";
    }

    @PostMapping("/ventas")
    public String registrar(@Valid RequestVentaDTO payload, HttpSession session, RedirectAttributes redirect) {
        String empleado = (String) session.getAttribute("usuarioLogueado");
        ResponseServicioDTO servicio = servicioService.registrarVenta(payload, empleado);

        redirect.addFlashAttribute("exito", "Servicio registrado en el historial");
        redirect.addFlashAttribute("tarjetaVenta", servicio.getNumeroTarjeta());
        redirect.addFlashAttribute("ventaGratis", servicio.getPrecio() == 0.0);
        return "redirect:/ventas/nueva";
    }

    @PostMapping("/ventas/deshacer")
    public String deshacer(RedirectAttributes redirect) {
        ResponseServicioDTO servicio = servicioService.deshacerUltima();
        redirect.addFlashAttribute("exito", "Se deshizo la venta de " + servicio.getNombreCliente() + " en la tarjeta " + servicio.getNumeroTarjeta());
        return "redirect:/ventas/nueva";
    }
}
