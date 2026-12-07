package mx.edu.utez.carwash.repository.servicio;

import mx.edu.utez.carwash.model.servicio.Servicio;
import mx.edu.utez.carwash.model.tarjeta.Tarjeta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ServicioRepository extends JpaRepository<Servicio, Long> {

    @Query("select s from Servicio s join fetch s.tarjeta join fetch s.empleado join fetch s.paquete where s.tarjeta.numeroBinario = :numero order by s.id desc")
    List<Servicio> listarPorTarjeta(@Param("numero") String numero);

    Optional<Servicio> findFirstByOrderByIdDesc();

    long countByTarjeta(Tarjeta tarjeta);

    @Query("select p.nombre, count(s), coalesce(sum(s.precio), 0.0) from Paquete p left join Servicio s on s.paquete = p group by p.id, p.nombre order by count(s) desc, p.nombre asc")
    List<Object[]> resumenPorPaquete();
}
