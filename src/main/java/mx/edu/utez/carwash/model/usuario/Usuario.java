package mx.edu.utez.carwash.model.usuario;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "usuarios")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "usuario", length = 50, nullable = false, unique = true)
    private String usuario;

    @Column(name = "password", length = 255, nullable = false)
    private String password;

    @Column(name = "rol", length = 20, nullable = false, columnDefinition = "varchar(20) default 'EMPLEADO'")
    private String rol = "EMPLEADO";

    @Column(name = "activo", nullable = false, columnDefinition = "boolean default true")
    private Boolean activo = true;
}
