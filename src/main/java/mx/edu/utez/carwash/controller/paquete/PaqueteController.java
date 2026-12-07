package mx.edu.utez.carwash.controller.paquete;

import jakarta.validation.Valid;
import mx.edu.utez.carwash.dto.paquete.RequestPaqueteDTO;
import mx.edu.utez.carwash.service.paquete.PaqueteService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/paquetes")
public class PaqueteController {

    private final PaqueteService paqueteService;

    public PaqueteController(PaqueteService paqueteService) {
        this.paqueteService = paqueteService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("paquetes", paqueteService.listarActivos());
        return "paquetes";
    }

    @PostMapping
    public String crear(@Valid RequestPaqueteDTO payload, RedirectAttributes redirect) {
        paqueteService.crear(payload);
        redirect.addFlashAttribute("exito", "Paquete publicado correctamente");
        return "redirect:/paquetes";
    }

    @GetMapping("/{id}/editar")
    public String formularioEditar(@PathVariable Long id, Model model) {
        model.addAttribute("paquete", paqueteService.obtenerPorId(id));
        return "paquete-editar";
    }

    @PostMapping("/{id}/editar")
    public String actualizar(@PathVariable Long id, @Valid RequestPaqueteDTO payload, RedirectAttributes redirect) {
        paqueteService.actualizar(id, payload);
        redirect.addFlashAttribute("exito", "Paquete actualizado correctamente");
        return "redirect:/paquetes";
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes redirect) {
        paqueteService.eliminar(id);
        redirect.addFlashAttribute("exito", "Paquete eliminado correctamente");
        return "redirect:/paquetes";
    }
}
