package mx.edu.utez.carwash.dto.tarjeta;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RequestTarjetaDTO {

    @NotBlank(message = "El numero de tarjeta es requerido")
    @Pattern(regexp = "[01]{8}", message = "Debe ingresar exactamente 8 digitos compuestos solo por 0 y 1")
    private String numeroBinario;
}
