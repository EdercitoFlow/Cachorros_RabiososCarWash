package mx.edu.utez.carwash.dto.servicio;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ResponseVentasPaqueteDTO {

    private String paquete;
    private long vendidos;
    private double ingresos;
}
