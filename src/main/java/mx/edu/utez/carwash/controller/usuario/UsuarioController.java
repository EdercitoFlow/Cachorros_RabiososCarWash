package mx.edu.utez.carwash.controller.usuario;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import mx.edu.utez.carwash.controller.accesibilidad.AccesibilidadController;
import mx.edu.utez.carwash.dto.usuario.PreferenciasDTO;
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
    public String login(HttpSession session, HttpServletResponse response) {
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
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
        sincronizarPreferencias(usuario.getUsuario(), session);
        return "redirect:/inicio";
    }

    /**
     * Lo guardado en la cuenta manda. Si la cuenta no tiene nada y la persona ya habia elegido algo
     * en la pantalla de login, eso se guarda en su cuenta. Despues se limpia la sesion: a partir de
     * aqui las preferencias se leen siempre de la cuenta.
     */
    private void sincronizarPreferencias(String nombre, HttpSession session) {
        PreferenciasDTO guardadas = usuarioService.obtenerPreferencias(nombre);

        String color = guardadas.colorBotones() != null ? guardadas.colorBotones()
                : (session.getAttribute(AccesibilidadController.ATTR_COLOR) instanceof String c ? c : null);
        Integer fuente = guardadas.tamanoFuente() != null ? guardadas.tamanoFuente()
                : (session.getAttribute(AccesibilidadController.ATTR_FUENTE) instanceof Integer f ? f : null);

        if (!java.util.Objects.equals(color, guardadas.colorBotones())
                || !java.util.Objects.equals(fuente, guardadas.tamanoFuente())) {
            usuarioService.guardarPreferencias(nombre, color, fuente);
        }

        session.removeAttribute(AccesibilidadController.ATTR_COLOR);
        session.removeAttribute(AccesibilidadController.ATTR_FUENTE);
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
