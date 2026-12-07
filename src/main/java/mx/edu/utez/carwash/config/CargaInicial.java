package mx.edu.utez.carwash.config;

import mx.edu.utez.carwash.model.paquete.Paquete;
import mx.edu.utez.carwash.model.servicio.Servicio;
import mx.edu.utez.carwash.model.tarjeta.Tarjeta;
import mx.edu.utez.carwash.model.usuario.Usuario;
import mx.edu.utez.carwash.repository.paquete.PaqueteRepository;
import mx.edu.utez.carwash.repository.servicio.ServicioRepository;
import mx.edu.utez.carwash.repository.tarjeta.TarjetaRepository;
import mx.edu.utez.carwash.repository.usuario.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class CargaInicial implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final PaqueteRepository paqueteRepository;
    private final TarjetaRepository tarjetaRepository;
    private final ServicioRepository servicioRepository;
    private final PasswordEncoder passwordEncoder;

    public CargaInicial(UsuarioRepository usuarioRepository,
                        PaqueteRepository paqueteRepository,
                        TarjetaRepository tarjetaRepository,
                        ServicioRepository servicioRepository,
                        PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.paqueteRepository = paqueteRepository;
        this.tarjetaRepository = tarjetaRepository;
        this.servicioRepository = servicioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        Usuario admin = usuarioRepository.findByUsuario("admin").orElseGet(Usuario::new);
        admin.setUsuario("admin");
        admin.setPassword(passwordEncoder.encode("1234"));
        admin.setRol("ADMIN");
        admin.setActivo(true);
        usuarioRepository.save(admin);

        if (usuarioRepository.count() > 1) {
            return;
        }

        Usuario frank = crearUsuario("Frank", "paco123");
        Usuario irvin = crearUsuario("irvin", "1234");
        Usuario manu = crearUsuario("manu", "1234");
        Usuario eder = crearUsuario("eder", "1234");
        crearUsuario("andrew", "1234");

        Paquete basico = crearPaquete("Lavado Basico", "Lavado exterior, aspirado interior y brillo en llantas", 120.0, 20);
        Paquete completo = crearPaquete("Lavado Completo", "Lavado exterior, aspirado profundo, limpieza de tablero y aromatizante", 200.0, 35);
        Paquete encerado = crearPaquete("Encerado Premium", "Lavado completo mas aplicacion de cera protectora y limpieza de motor", 350.0, 60);
        crearPaquete("Lavado de Vestiduras", "Lavado profundo de asientos, alfombras y cielo con desinfeccion", 500.0, 90);

        Tarjeta tarjeta1 = crearTarjeta("00000001");
        Tarjeta tarjeta2 = crearTarjeta("00000010");
        crearTarjeta("00000011");
        crearTarjeta("00000100");

        crearServicio(tarjeta1, irvin, basico, "Carlos Perez", "PXA-123-A", LocalDate.of(2026, 11, 20));
        crearServicio(tarjeta2, manu, completo, "Ana Gomez", "RTM-894-B", LocalDate.of(2026, 11, 21));
        crearServicio(tarjeta1, eder, encerado, "Carlos Perez", "PXA-123-A", LocalDate.of(2026, 11, 21));
    }

    private Usuario crearUsuario(String nombre, String password) {
        Usuario usuario = new Usuario();
        usuario.setUsuario(nombre);
        usuario.setPassword(passwordEncoder.encode(password));
        return usuarioRepository.save(usuario);
    }

    private Paquete crearPaquete(String nombre, String descripcion, Double precio, Integer duracion) {
        Paquete paquete = new Paquete();
        paquete.setNombre(nombre);
        paquete.setDescripcion(descripcion);
        paquete.setPrecio(precio);
        paquete.setDuracionMinutos(duracion);
        return paqueteRepository.save(paquete);
    }

    private Tarjeta crearTarjeta(String numero) {
        Tarjeta tarjeta = new Tarjeta();
        tarjeta.setNumeroBinario(numero);
        return tarjetaRepository.save(tarjeta);
    }

    private void crearServicio(Tarjeta tarjeta, Usuario empleado, Paquete paquete, String cliente, String placas, LocalDate fecha) {
        Servicio servicio = new Servicio();
        servicio.setTarjeta(tarjeta);
        servicio.setEmpleado(empleado);
        servicio.setPaquete(paquete);
        servicio.setNombreCliente(cliente);
        servicio.setMatriculas(placas);
        servicio.setPrecio(paquete.getPrecio());
        servicio.setFecha(fecha);
        servicioRepository.save(servicio);
    }
}
