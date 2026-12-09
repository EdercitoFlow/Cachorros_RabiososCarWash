package mx.edu.utez.carwash.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import mx.edu.utez.carwash.controller.accesibilidad.AccesibilidadController;
import mx.edu.utez.carwash.dto.usuario.PreferenciasDTO;
import mx.edu.utez.carwash.service.usuario.UsuarioService;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class DatosGlobalesAdvice {

    private static final String ATTR_PREFERENCIAS = "preferenciasAccesibilidad";

    private final UsuarioService usuarioService;

    public DatosGlobalesAdvice(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @ModelAttribute("tema")
    public String tema(@CookieValue(name = "tema", defaultValue = "claro") String tema) {
        return "oscuro".equals(tema) ? "oscuro" : "claro";
    }

    /**
     * Preferencias de esta peticion. Con una cuenta iniciada salen SIEMPRE de la base de datos de esa cuenta;
     * sin cuenta (login/registro) salen de la sesion. Se calculan una sola vez por peticion.
     */
    private PreferenciasDTO preferencias(HttpServletRequest request) {
        if (request.getAttribute(ATTR_PREFERENCIAS) instanceof PreferenciasDTO cacheadas) {
            return cacheadas;
        }
        PreferenciasDTO resultado = new PreferenciasDTO(null, null);
        HttpSession session = request.getSession(false);
        if (session != null) {
            if (session.getAttribute("usuarioLogueado") instanceof String nombre) {
                resultado = usuarioService.obtenerPreferencias(nombre);
            } else {
                resultado = new PreferenciasDTO(
                        session.getAttribute(AccesibilidadController.ATTR_COLOR) instanceof String c ? c : null,
                        session.getAttribute(AccesibilidadController.ATTR_FUENTE) instanceof Integer f ? f : null);
            }
        }
        request.setAttribute(ATTR_PREFERENCIAS, resultado);
        return resultado;
    }

    /** Color de botones elegido (ya validado) o null si usa el predeterminado. */
    @ModelAttribute("colorBotones")
    public String colorBotones(HttpServletRequest request) {
        String color = preferencias(request).colorBotones();
        return ColoresAccesibles.esValido(color) ? color : null;
    }

    /** "personal" si hay color elegido; el CSS solo aplica el estilo en ese caso. */
    @ModelAttribute("paleta")
    public String paleta(HttpServletRequest request) {
        return colorBotones(request) != null ? "personal" : "naranja";
    }

    /** Variables CSS del color elegido, o null. Se inyectan en un bloque style del head. */
    @ModelAttribute("estiloAcento")
    public String estiloAcento(HttpServletRequest request) {
        String color = colorBotones(request);
        return color != null ? ColoresAccesibles.estilo(color) : null;
    }

    @ModelAttribute("tamanoFuente")
    public int tamanoFuente(HttpServletRequest request) {
        return AccesibilidadController.normalizarFuente(preferencias(request).tamanoFuente());
    }

    @ModelAttribute("usuarioLogueado")
    public String usuarioLogueado(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        return (String) session.getAttribute("usuarioLogueado");
    }

    @ModelAttribute("rolLogueado")
    public String rolLogueado(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        return (String) session.getAttribute("rolLogueado");
    }
}
