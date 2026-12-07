package mx.edu.utez.carwash.controller.admin;

import mx.edu.utez.carwash.dto.servicio.ResponseVentasPaqueteDTO;
import mx.edu.utez.carwash.service.servicio.ServicioService;
import mx.edu.utez.carwash.service.usuario.UsuarioService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final ServicioService servicioService;
    private final UsuarioService usuarioService;

    public AdminController(ServicioService servicioService, UsuarioService usuarioService) {
        this.servicioService = servicioService;
        this.usuarioService = usuarioService;
    }

    @GetMapping("/ventas")
    public String panel(Model model) {
        List<ResponseVentasPaqueteDTO> resumen = servicioService.resumenPorPaquete();
        model.addAttribute("resumen", resumen);
        model.addAttribute("totalVendidos", resumen.stream().mapToLong(ResponseVentasPaqueteDTO::getVendidos).sum());
        model.addAttribute("totalIngresos", resumen.stream().mapToDouble(ResponseVentasPaqueteDTO::getIngresos).sum());
        model.addAttribute("empleados", usuarioService.listarEmpleados());
        return "admin-ventas";
    }

    @PostMapping("/usuarios/{id}/baja")
    public String baja(@PathVariable Long id, RedirectAttributes redirect) {
        usuarioService.darDeBaja(id);
        redirect.addFlashAttribute("exito", "Usuario dado de baja");
        return "redirect:/admin/ventas";
    }

    @PostMapping("/usuarios/{id}/alta")
    public String alta(@PathVariable Long id, RedirectAttributes redirect) {
        usuarioService.reactivar(id);
        redirect.addFlashAttribute("exito", "Usuario reactivado");
        return "redirect:/admin/ventas";
    }
}
