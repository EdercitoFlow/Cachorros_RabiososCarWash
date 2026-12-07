package mx.edu.utez.carwash.controller.usuario;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import mx.edu.utez.carwash.dto.usuario.RequestLoginDTO;
import mx.edu.utez.carwash.dto.usuario.RequestRegistroDTO;
import mx.edu.utez.carwash.dto.usuario.ResponseUsuarioDTO;
import mx.edu.utez.carwash.service.usuario.UsuarioService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/")
    public String login(HttpSession session) {
        if (session.getAttribute("usuarioLogueado") != null) {
            return "redirect:/inicio";
        }
        return "login";
    }

    @PostMapping("/login")
    public String entrar(@Valid RequestLoginDTO payload, HttpSession session) {
        ResponseUsuarioDTO usuario = usuarioService.login(payload);
        session.setAttribute("usuarioLogueado", usuario.getUsuario());
        session.setAttribute("rolLogueado", usuario.getRol());
        return "redirect:/inicio";
    }

    @GetMapping("/registro")
    public String formularioRegistro() {
        return "registro";
    }

    @PostMapping("/registro")
    public String registrar(@Valid RequestRegistroDTO payload, RedirectAttributes redirect) {
        usuarioService.registrar(payload);
        redirect.addFlashAttribute("exito", "Cuenta creada con exito. Ya puedes entrar.");
        return "redirect:/";
    }

    @GetMapping("/logout")
    public String salir(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }

    @GetMapping("/inicio")
    public String inicio() {
        return "inicio";
    }
}
