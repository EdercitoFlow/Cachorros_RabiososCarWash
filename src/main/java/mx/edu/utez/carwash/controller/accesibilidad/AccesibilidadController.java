package mx.edu.utez.carwash.controller.accesibilidad;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import mx.edu.utez.carwash.config.ColoresAccesibles;
import mx.edu.utez.carwash.dto.usuario.PreferenciasDTO;
import mx.edu.utez.carwash.service.usuario.UsuarioService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Objects;

/**
 * Preferencias de accesibilidad: color de los botones y tamano de letra.
 *
 * - Con una cuenta iniciada, la unica fuente de verdad es la base de datos de ESA cuenta.
 * - Sin cuenta (pantalla de login/registro), se guardan temporalmente en la sesion y se pasan
 *   a la cuenta al iniciar sesion.
 */
@Controller
public class AccesibilidadController {

    public static final String ATTR_COLOR = "colorBotones";
    public static final String ATTR_FUENTE = "tamanoFuente";

    public static final int FUENTE_MIN = -1;
    public static final int FUENTE_MAX = 3;
    public static final int FUENTE_DEFECTO = 0;

    private final UsuarioService usuarioService;

    public AccesibilidadController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @PostMapping("/accesibilidad")
    public String guardar(@RequestParam(required = false) String color,
                          @RequestParam(required = false) String restablecerColor,
                          @RequestParam(required = false) String fuente,
                          @RequestParam(required = false) String usuario,
                          HttpServletRequest request,
                          HttpSession session,
                          RedirectAttributes redirect) {

        String nombre = session.getAttribute("usuarioLogueado") instanceof String n ? n : null;
        String paginaDe = (usuario == null || usuario.isBlank()) ? null : usuario;

        // La pagina fue mostrada a otra cuenta (p. ej. una pestana vieja y la sesion cambio): no tocar nada.
        if (!Objects.equals(nombre, paginaDe)) {
            redirect.addFlashAttribute("error",
                    "Tu sesion cambio en otra pestana. Los cambios de accesibilidad no se aplicaron.");
            return "redirect:" + destino(request);
        }

        PreferenciasDTO actual = nombre != null
                ? usuarioService.obtenerPreferencias(nombre)
                : new PreferenciasDTO(
                        session.getAttribute(ATTR_COLOR) instanceof String c ? c : null,
                        session.getAttribute(ATTR_FUENTE) instanceof Integer f ? f : null);

        String nuevoColor = actual.colorBotones();
        if (restablecerColor != null) {
            nuevoColor = null;
        } else if (ColoresAccesibles.esValido(color)) {
            nuevoColor = color.toLowerCase();
        }

        Integer nuevaFuente = actual.tamanoFuente();
        if (fuente != null) {
            int nivel = normalizarFuente(actual.tamanoFuente());
            switch (fuente) {
                case "mas" -> nivel++;
                case "menos" -> nivel--;
                case "normal" -> nivel = FUENTE_DEFECTO;
                default -> { }
            }
            nuevaFuente = Math.max(FUENTE_MIN, Math.min(FUENTE_MAX, nivel));
        }

        if (nombre != null) {
            usuarioService.guardarPreferencias(nombre, nuevoColor, nuevaFuente);
        } else {
            guardarEnSesion(session, nuevoColor, nuevaFuente);
        }

        // Para que el menu siga abierto despues de recargar la pagina.
        redirect.addFlashAttribute("menuAccesibilidadAbierto", true);
        return "redirect:" + destino(request);
    }

    public static void guardarEnSesion(HttpSession session, String color, Integer fuente) {
        if (color != null) {
            session.setAttribute(ATTR_COLOR, color);
        } else {
            session.removeAttribute(ATTR_COLOR);
        }
        if (fuente != null) {
            session.setAttribute(ATTR_FUENTE, fuente);
        } else {
            session.removeAttribute(ATTR_FUENTE);
        }
    }

    /** Devuelve un nivel valido (-1 a 3); null o fuera de rango = normal. */
    public static int normalizarFuente(Integer valor) {
        if (valor != null && valor >= FUENTE_MIN && valor <= FUENTE_MAX) {
            return valor;
        }
        return FUENTE_DEFECTO;
    }

    /** Vuelve a la pagina de origen, solo si es de este mismo servidor (evita open redirect). */
    private String destino(HttpServletRequest request) {
        String referer = request.getHeader("Referer");
        if (referer == null) {
            return "/";
        }
        try {
            URI uri = new URI(referer);
            if (uri.getHost() != null && !uri.getHost().equalsIgnoreCase(request.getServerName())) {
                return "/";
            }
            String ruta = uri.getRawPath();
            String contexto = request.getContextPath();
            if (ruta != null && !contexto.isEmpty() && ruta.startsWith(contexto)) {
                ruta = ruta.substring(contexto.length());
            }
            if (ruta == null || !ruta.startsWith("/") || ruta.startsWith("//")) {
                return "/";
            }
            return uri.getRawQuery() != null ? ruta + "?" + uri.getRawQuery() : ruta;
        } catch (URISyntaxException e) {
            return "/";
        }
    }
}
