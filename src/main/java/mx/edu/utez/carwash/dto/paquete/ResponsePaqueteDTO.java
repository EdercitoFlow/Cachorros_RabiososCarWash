package mx.edu.utez.carwash.dto.paquete;

import lombok.AllArgsConstructor;
import lombok.Getter;
import mx.edu.utez.carwash.model.paquete.Paquete;

@Getter
@AllArgsConstructor
public class ResponsePaqueteDTO {

    private Long id;
    private String nombre;
    private String descripcion;
    private Double precio;
    private Integer duracionMinutos;

    public static ResponsePaqueteDTO from(Paquete paquete) {
        return new ResponsePaqueteDTO(
                paquete.getId(),
                paquete.getNombre(),
                paquete.getDescripcion(),
                paquete.getPrecio(),
                paquete.getDuracionMinutos()
        );
    }
}
