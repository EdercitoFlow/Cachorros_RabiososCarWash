package mx.edu.utez.carwash.service.servicio;

import mx.edu.utez.carwash.dto.servicio.RequestVentaDTO;
import mx.edu.utez.carwash.dto.servicio.ResponseHistorialTarjetaDTO;
import mx.edu.utez.carwash.dto.servicio.ResponseServicioDTO;
import mx.edu.utez.carwash.dto.servicio.ResponseVentasPaqueteDTO;
import mx.edu.utez.carwash.exception.customExceptions.CustomNotFoundException;
import mx.edu.utez.carwash.exception.customExceptions.CustomUnauthorizedException;
import mx.edu.utez.carwash.model.paquete.Paquete;
import mx.edu.utez.carwash.model.servicio.Servicio;
import mx.edu.utez.carwash.model.tarjeta.Tarjeta;
import mx.edu.utez.carwash.model.usuario.Usuario;
import mx.edu.utez.carwash.repository.paquete.PaqueteRepository;
import mx.edu.utez.carwash.repository.servicio.ServicioRepository;
import mx.edu.utez.carwash.repository.tarjeta.TarjetaRepository;
import mx.edu.utez.carwash.repository.usuario.UsuarioRepository;
import mx.edu.utez.carwash.service.tarjeta.TarjetaService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class ServicioService {

    public static final int SERVICIOS_PARA_GRATIS = 5;

    private final ServicioRepository servicioRepository;
    private final TarjetaRepository tarjetaRepository;
    private final PaqueteRepository paqueteRepository;
    private final UsuarioRepository usuarioRepository;
    private final TarjetaService tarjetaService;

    public ServicioService(ServicioRepository servicioRepository,
                           TarjetaRepository tarjetaRepository,
                           PaqueteRepository paqueteRepository,
                           UsuarioRepository usuarioRepository,
                           TarjetaService tarjetaService) {
        this.servicioRepository = servicioRepository;
        this.tarjetaRepository = tarjetaRepository;
        this.paqueteRepository = paqueteRepository;
        this.usuarioRepository = usuarioRepository;
        this.tarjetaService = tarjetaService;
    }

    @Transactional
    public ResponseServicioDTO registrarVenta(RequestVentaDTO payload, String nombreEmpleado) {
        Usuario empleado = usuarioRepository.findByUsuario(nombreEmpleado == null ? "" : nombreEmpleado)
                .orElseThrow(() -> new CustomUnauthorizedException("Inicia sesion para registrar ventas"));

        Paquete paquete = paqueteRepository.findByIdAndActivoTrue(payload.getPaqueteId())
                .orElseThrow(() -> new CustomNotFoundException("Paquete no encontrado"));

        Tarjeta tarjeta = tarjetaService.obtenerOCrear(payload.getTarjeta().trim());
        boolean gratis = esGratis(servicioRepository.countByTarjeta(tarjeta));

        Servicio servicio = new Servicio();
        servicio.setTarjeta(tarjeta);
        servicio.setEmpleado(empleado);
        servicio.setPaquete(paquete);
        servicio.setNombreCliente(payload.getNombreCliente().trim());
        servicio.setMatriculas(payload.getMatriculas().trim().toUpperCase());
        servicio.setPrecio(gratis ? 0.0 : paquete.getPrecio());
        servicio.setFecha(LocalDate.now());

        return ResponseServicioDTO.from(servicioRepository.save(servicio));
    }

    @Transactional(readOnly = true)
    public ResponseHistorialTarjetaDTO historialDeTarjeta(String numero) {
        boolean existe = tarjetaRepository.existsByNumeroBinario(numero);
        List<ResponseServicioDTO> servicios = servicioRepository.listarPorTarjeta(numero).stream()
                .map(ResponseServicioDTO::from)
                .toList();

        int total = servicios.size();
        String nombreCliente = servicios.isEmpty() ? null : servicios.get(0).getNombreCliente();

        return new ResponseHistorialTarjetaDTO(
                numero,
                existe,
                nombreCliente,
                total,
                total % SERVICIOS_PARA_GRATIS,
                esGratis(total),
                servicios
        );
    }

    @Transactional(readOnly = true)
    public ResponseServicioDTO ultimaVenta() {
        return servicioRepository.findFirstByOrderByIdDesc()
                .map(ResponseServicioDTO::from)
                .orElse(null);
    }

    @Transactional
    public ResponseServicioDTO deshacerUltima() {
        Servicio ultimo = servicioRepository.findFirstByOrderByIdDesc()
                .orElseThrow(() -> new CustomNotFoundException("No hay ventas para deshacer"));
        ResponseServicioDTO respuesta = ResponseServicioDTO.from(ultimo);
        servicioRepository.delete(ultimo);
        return respuesta;
    }

    @Transactional(readOnly = true)
    public List<ResponseVentasPaqueteDTO> resumenPorPaquete() {
        return servicioRepository.resumenPorPaquete().stream()
                .map(f -> new ResponseVentasPaqueteDTO((String) f[0], ((Number) f[1]).longValue(), ((Number) f[2]).doubleValue()))
                .toList();
    }

    private boolean esGratis(long totalServicios) {
        return totalServicios % SERVICIOS_PARA_GRATIS == SERVICIOS_PARA_GRATIS - 1;
    }
}
