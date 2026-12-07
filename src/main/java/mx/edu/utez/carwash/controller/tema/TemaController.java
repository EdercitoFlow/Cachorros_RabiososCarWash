package mx.edu.utez.carwash.controller.tema;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class TemaController {

    @GetMapping("/tema")
    public String cambiar(@CookieValue(name = "tema", defaultValue = "claro") String tema,
                          HttpServletRequest request,
                          HttpServletResponse response) {
        Cookie cookie = new Cookie("tema", "oscuro".equals(tema) ? "claro" : "oscuro");
        cookie.setPath("/");
        cookie.setMaxAge(60 * 60 * 24 * 365);
        response.addCookie(cookie);

        String origen = request.getHeader("Referer");
        return "redirect:" + (origen != null ? origen : "/");
    }
}
