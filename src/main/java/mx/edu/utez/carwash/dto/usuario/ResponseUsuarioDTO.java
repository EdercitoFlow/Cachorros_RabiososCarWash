package mx.edu.utez.carwash.dto.usuario;

import lombok.AllArgsConstructor;
import lombok.Getter;
import mx.edu.utez.carwash.model.usuario.Usuario;

@Getter
@AllArgsConstructor
public class ResponseUsuarioDTO {

    private Long id;
    private String usuario;
    private String rol;
    private Boolean activo;

    public static ResponseUsuarioDTO from(Usuario usuario) {
        return new ResponseUsuarioDTO(usuario.getId(), usuario.getUsuario(), usuario.getRol(), usuario.getActivo());
    }
}
