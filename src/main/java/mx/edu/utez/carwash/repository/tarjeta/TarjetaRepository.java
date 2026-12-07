package mx.edu.utez.carwash.repository.tarjeta;

import mx.edu.utez.carwash.model.tarjeta.Tarjeta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TarjetaRepository extends JpaRepository<Tarjeta, Long> {

    Optional<Tarjeta> findByNumeroBinario(String numeroBinario);

    boolean existsByNumeroBinario(String numeroBinario);

    List<Tarjeta> findAllByOrderByNumeroBinarioAsc();
}
