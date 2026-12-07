package mx.edu.utez.carwash.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class DatosGlobalesAdvice {

    @ModelAttribute("tema")
    public String tema(@CookieValue(name = "tema", defaultValue = "claro") String tema) {
        return "oscuro".equals(tema) ? "oscuro" : "claro";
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
