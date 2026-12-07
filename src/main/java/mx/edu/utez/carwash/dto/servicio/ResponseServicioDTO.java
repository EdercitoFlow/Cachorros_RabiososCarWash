package mx.edu.utez.carwash.dto.servicio;

import lombok.AllArgsConstructor;
import lombok.Getter;
import mx.edu.utez.carwash.model.servicio.Servicio;

import java.time.LocalDate;

@Getter
@AllArgsConstructor
public class ResponseServicioDTO {

    private Long id;
    private String numeroTarjeta;
    private String nombreCliente;
    private String nombreEmpleado;
    private String matriculas;
    private String paquete;
    private Double precio;
    private LocalDate fecha;

    public static ResponseServicioDTO from(Servicio servicio) {
        return new ResponseServicioDTO(
                servicio.getId(),
                servicio.getTarjeta().getNumeroBinario(),
                servicio.getNombreCliente(),
                servicio.getEmpleado().getUsuario(),
                servicio.getMatriculas(),
                servicio.getPaquete().getNombre(),
                servicio.getPrecio(),
                servicio.getFecha()
        );
    }
}
