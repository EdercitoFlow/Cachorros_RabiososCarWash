package mx.edu.utez.carwash.dto.servicio;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RequestVentaDTO {

    @NotBlank(message = "El numero de tarjeta es requerido")
    @Pattern(regexp = "[01]{8}", message = "Tarjeta invalida: debe tener exactamente 8 digitos, solo 0 y 1")
    private String tarjeta;

    @NotBlank(message = "El nombre del cliente es requerido")
    @Size(max = 100, message = "El nombre del cliente no puede pasar de 100 caracteres")
    private String nombreCliente;

    @NotBlank(message = "Las matriculas son requeridas")
    @Size(max = 50, message = "Las matriculas no pueden pasar de 50 caracteres")
    private String matriculas;

    @NotNull(message = "Debes elegir un paquete")
    private Long paqueteId;
}
