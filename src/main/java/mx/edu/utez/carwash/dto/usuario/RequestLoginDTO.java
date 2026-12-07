package mx.edu.utez.carwash.dto.usuario;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RequestLoginDTO {

    @NotBlank(message = "El usuario es requerido")
    private String usuario;

    @NotBlank(message = "La contrasena es requerida")
    private String password;
}
