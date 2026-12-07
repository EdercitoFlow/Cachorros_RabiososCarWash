package mx.edu.utez.carwash.exception.errorhandler;

import jakarta.servlet.http.HttpServletRequest;
import mx.edu.utez.carwash.exception.customExceptions.CustomBadRequestException;
import mx.edu.utez.carwash.exception.customExceptions.CustomNotFoundException;
import mx.edu.utez.carwash.exception.customExceptions.CustomUnauthorizedException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@ControllerAdvice
public class ErrorHandler {

    @ExceptionHandler(BindException.class)
    public String validar(BindException ex, HttpServletRequest request, RedirectAttributes redirect) {
        String mensaje = "Los datos enviados no son validos";
        FieldError error = ex.getBindingResult().getFieldError();
        if (error != null) {
            mensaje = error.isBindingFailure()
                    ? "El valor del campo " + error.getField() + " no es valido"
                    : error.getDefaultMessage();
        }
        return volver(request, redirect, mensaje);
    }

    @ExceptionHandler(CustomBadRequestException.class)
    public String badRequest(CustomBadRequestException ex, HttpServletRequest request, RedirectAttributes redirect) {
        return volver(request, redirect, ex.getMessage());
    }

    @ExceptionHandler(CustomUnauthorizedException.class)
    public String noAutorizado(CustomUnauthorizedException ex, HttpServletRequest request, RedirectAttributes redirect) {
        return volver(request, redirect, ex.getMessage());
    }

    @ExceptionHandler(CustomNotFoundException.class)
    public String noEncontrado(CustomNotFoundException ex, HttpServletRequest request, RedirectAttributes redirect) {
        return volver(request, redirect, ex.getMessage());
    }

    private String volver(HttpServletRequest request, RedirectAttributes redirect, String mensaje) {
        redirect.addFlashAttribute("error", mensaje);
        String origen = request.getHeader("Referer");
        return "redirect:" + (origen != null ? origen : "/inicio");
    }
}
