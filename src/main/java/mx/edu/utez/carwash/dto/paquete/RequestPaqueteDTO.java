package mx.edu.utez.carwash.dto.paquete;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RequestPaqueteDTO {

    @NotBlank(message = "El nombre del paquete es requerido")
    @Size(max = 100, message = "El nombre no puede pasar de 100 caracteres")
    private String nombre;

    @NotBlank(message = "La descripcion es requerida")
    @Size(max = 300, message = "La descripcion no puede pasar de 300 caracteres")
    private String descripcion;

    @NotNull(message = "El precio es requerido")
    @Positive(message = "El precio debe ser mayor a cero")
    private Double precio;

    @NotNull(message = "La duracion es requerida")
    @Positive(message = "La duracion debe ser mayor a cero")
    private Integer duracionMinutos;
}
