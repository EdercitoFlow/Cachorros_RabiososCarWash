package mx.edu.utez.carwash.dto.servicio;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class ResponseHistorialTarjetaDTO {

    private String numeroBinario;
    private boolean existe;
    private String nombreCliente;
    private int totalServicios;
    private int visitas;
    private boolean proximaGratis;
    private List<ResponseServicioDTO> servicios;
}
