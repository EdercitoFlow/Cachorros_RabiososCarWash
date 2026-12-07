package mx.edu.utez.carwash.service.paquete;

import mx.edu.utez.carwash.dto.paquete.RequestPaqueteDTO;
import mx.edu.utez.carwash.dto.paquete.ResponsePaqueteDTO;
import mx.edu.utez.carwash.exception.customExceptions.CustomBadRequestException;
import mx.edu.utez.carwash.exception.customExceptions.CustomNotFoundException;
import mx.edu.utez.carwash.model.paquete.Paquete;
import mx.edu.utez.carwash.repository.paquete.PaqueteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PaqueteService {

    private final PaqueteRepository paqueteRepository;

    public PaqueteService(PaqueteRepository paqueteRepository) {
        this.paqueteRepository = paqueteRepository;
    }

    @Transactional(readOnly = true)
    public List<ResponsePaqueteDTO> listarActivos() {
        return paqueteRepository.findByActivoTrueOrderByIdAsc().stream()
                .map(ResponsePaqueteDTO::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public ResponsePaqueteDTO obtenerPorId(Long id) {
        return ResponsePaqueteDTO.from(buscarActivo(id));
    }

    @Transactional
    public ResponsePaqueteDTO crear(RequestPaqueteDTO payload) {
        String nombre = payload.getNombre().trim();

        if (paqueteRepository.existsByNombreIgnoreCaseAndActivoTrue(nombre)) {
            throw new CustomBadRequestException("Ya existe un paquete con el nombre " + nombre);
        }

        Paquete paquete = new Paquete();
        llenar(paquete, payload, nombre);

        return ResponsePaqueteDTO.from(paqueteRepository.save(paquete));
    }

    @Transactional
    public ResponsePaqueteDTO actualizar(Long id, RequestPaqueteDTO payload) {
        Paquete paquete = buscarActivo(id);
        String nombre = payload.getNombre().trim();

        if (paqueteRepository.existsByNombreIgnoreCaseAndActivoTrueAndIdNot(nombre, id)) {
            throw new CustomBadRequestException("Ya existe otro paquete con el nombre " + nombre);
        }

        llenar(paquete, payload, nombre);

        return ResponsePaqueteDTO.from(paqueteRepository.save(paquete));
    }

    @Transactional
    public void eliminar(Long id) {
        Paquete paquete = buscarActivo(id);
        paquete.setActivo(false);
        paqueteRepository.save(paquete);
    }

    private Paquete buscarActivo(Long id) {
        return paqueteRepository.findByIdAndActivoTrue(id)
                .orElseThrow(() -> new CustomNotFoundException("Paquete no encontrado"));
    }

    private void llenar(Paquete paquete, RequestPaqueteDTO payload, String nombre) {
        paquete.setNombre(nombre);
        paquete.setDescripcion(payload.getDescripcion().trim());
        paquete.setPrecio(payload.getPrecio());
        paquete.setDuracionMinutos(payload.getDuracionMinutos());
    }
}
