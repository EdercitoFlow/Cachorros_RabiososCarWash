package mx.edu.utez.carwash.dto.usuario;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RequestRegistroDTO {

    @NotBlank(message = "El usuario es requerido")
    @Size(max = 50, message = "El usuario no puede pasar de 50 caracteres")
    private String usuario;

    @NotBlank(message = "La contrasena es requerida")
    @Size(min = 4, max = 100, message = "La contrasena debe tener entre 4 y 100 caracteres")
    private String password;
}
