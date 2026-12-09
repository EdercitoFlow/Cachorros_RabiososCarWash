package mx.edu.utez.carwash.service.usuario;

import mx.edu.utez.carwash.dto.usuario.PreferenciasDTO;
import mx.edu.utez.carwash.dto.usuario.RequestLoginDTO;
import mx.edu.utez.carwash.dto.usuario.RequestRegistroDTO;
import mx.edu.utez.carwash.dto.usuario.ResponseUsuarioDTO;
import mx.edu.utez.carwash.exception.customExceptions.CustomBadRequestException;
import mx.edu.utez.carwash.exception.customExceptions.CustomNotFoundException;
import mx.edu.utez.carwash.exception.customExceptions.CustomUnauthorizedException;
import mx.edu.utez.carwash.model.usuario.Usuario;
import mx.edu.utez.carwash.repository.usuario.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public ResponseUsuarioDTO registrar(RequestRegistroDTO payload) {
        String nombre = payload.getUsuario().trim();

        if (usuarioRepository.existsByUsuario(nombre)) {
            throw new CustomBadRequestException("Ese usuario ya tiene cuenta, inicia sesion");
        }

        Usuario usuario = new Usuario();
        usuario.setUsuario(nombre);
        usuario.setPassword(passwordEncoder.encode(payload.getPassword()));

        return ResponseUsuarioDTO.from(usuarioRepository.save(usuario));
    }

    @Transactional(readOnly = true)
    public ResponseUsuarioDTO login(RequestLoginDTO payload) {
        Usuario usuario = usuarioRepository.findByUsuario(payload.getUsuario().trim())
                .orElseThrow(() -> new CustomUnauthorizedException("Usuario o contrasena incorrectos"));

        if (!passwordEncoder.matches(payload.getPassword(), usuario.getPassword())) {
            throw new CustomUnauthorizedException("Usuario o contrasena incorrectos");
        }

        if (!Boolean.TRUE.equals(usuario.getActivo())) {
            throw new CustomUnauthorizedException("Tu cuenta fue dada de baja");
        }

        return ResponseUsuarioDTO.from(usuario);
    }

    @Transactional(readOnly = true)
    public List<ResponseUsuarioDTO> listarEmpleados() {
        return usuarioRepository.findByRolOrderByUsuarioAsc("EMPLEADO").stream()
                .map(ResponseUsuarioDTO::from)
                .toList();
    }

    @Transactional
    public void darDeBaja(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new CustomNotFoundException("Usuario no encontrado"));

        if ("ADMIN".equals(usuario.getRol())) {
            throw new CustomBadRequestException("No se puede dar de baja a un administrador");
        }

        usuario.setActivo(false);
        usuarioRepository.save(usuario);
    }

    @Transactional
    public void reactivar(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new CustomNotFoundException("Usuario no encontrado"));
        usuario.setActivo(true);
        usuarioRepository.save(usuario);
    }

    @Transactional(readOnly = true)
    public PreferenciasDTO obtenerPreferencias(String nombreUsuario) {
        return usuarioRepository.findByUsuario(nombreUsuario)
                .map(u -> new PreferenciasDTO(u.getColorBotones(), u.getTamanoFuente()))
                .orElse(new PreferenciasDTO(null, null));
    }

    @Transactional
    public void guardarPreferencias(String nombreUsuario, String colorBotones, Integer tamanoFuente) {
        usuarioRepository.findByUsuario(nombreUsuario).ifPresent(u -> {
            u.setColorBotones(colorBotones);
            u.setTamanoFuente(tamanoFuente);
            usuarioRepository.save(u);
        });
    }
}
