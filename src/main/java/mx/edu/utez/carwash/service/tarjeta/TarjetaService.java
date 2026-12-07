package mx.edu.utez.carwash.service.tarjeta;

import mx.edu.utez.carwash.dto.tarjeta.RequestTarjetaDTO;
import mx.edu.utez.carwash.dto.tarjeta.ResponseTarjetaDTO;
import mx.edu.utez.carwash.exception.customExceptions.CustomBadRequestException;
import mx.edu.utez.carwash.model.tarjeta.Tarjeta;
import mx.edu.utez.carwash.repository.tarjeta.TarjetaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TarjetaService {

    private final TarjetaRepository tarjetaRepository;

    public TarjetaService(TarjetaRepository tarjetaRepository) {
        this.tarjetaRepository = tarjetaRepository;
    }

    public boolean esBinarioValido(String numeroBinario) {
        return numeroBinario != null && numeroBinario.matches("[01]{8}");
    }

    @Transactional(readOnly = true)
    public List<ResponseTarjetaDTO> listar() {
        return tarjetaRepository.findAllByOrderByNumeroBinarioAsc().stream()
                .map(ResponseTarjetaDTO::from)
                .toList();
    }

    @Transactional
    public ResponseTarjetaDTO registrar(RequestTarjetaDTO payload) {
        String numero = payload.getNumeroBinario().trim();

        if (!esBinarioValido(numero)) {
            throw new CustomBadRequestException("Debe ingresar exactamente 8 digitos compuestos solo por 0 y 1");
        }

        if (tarjetaRepository.existsByNumeroBinario(numero)) {
            throw new CustomBadRequestException("La tarjeta " + numero + " ya se encuentra registrada");
        }

        Tarjeta tarjeta = new Tarjeta();
        tarjeta.setNumeroBinario(numero);

        return ResponseTarjetaDTO.from(tarjetaRepository.save(tarjeta));
    }

    @Transactional
    public Tarjeta obtenerOCrear(String numero) {
        if (!esBinarioValido(numero)) {
            throw new CustomBadRequestException("Tarjeta invalida: debe tener exactamente 8 digitos, solo 0 y 1");
        }

        return tarjetaRepository.findByNumeroBinario(numero).orElseGet(() -> {
            Tarjeta nueva = new Tarjeta();
            nueva.setNumeroBinario(numero);
            return tarjetaRepository.save(nueva);
        });
    }
}
