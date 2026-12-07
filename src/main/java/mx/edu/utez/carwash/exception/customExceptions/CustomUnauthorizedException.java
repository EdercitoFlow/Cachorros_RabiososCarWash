package mx.edu.utez.carwash.exception.customExceptions;

public class CustomUnauthorizedException extends RuntimeException {
    public CustomUnauthorizedException(String mensaje) {
        super(mensaje);
    }
}
