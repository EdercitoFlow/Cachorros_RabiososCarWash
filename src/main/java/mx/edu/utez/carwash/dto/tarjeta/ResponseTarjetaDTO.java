package mx.edu.utez.carwash.dto.tarjeta;

import lombok.AllArgsConstructor;
import lombok.Getter;
import mx.edu.utez.carwash.model.tarjeta.Tarjeta;

@Getter
@AllArgsConstructor
public class ResponseTarjetaDTO {

    private Long id;
    private String numeroBinario;
    private Integer valorDecimal;

    public static ResponseTarjetaDTO from(Tarjeta tarjeta) {
        return new ResponseTarjetaDTO(
                tarjeta.getId(),
                tarjeta.getNumeroBinario(),
                Integer.parseInt(tarjeta.getNumeroBinario(), 2)
        );
    }
}
