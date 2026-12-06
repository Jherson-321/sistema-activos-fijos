package com.sistemaactivo.backend.repository;
import com.sistemaactivo.backend.entity.GrupoContable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface GrupoContableRepository extends JpaRepository<GrupoContable, Long> {
 Optional<GrupoContable> findByNombreIgnoreCase(String nombre);
 boolean existsByNombreIgnoreCase(String nombre);
 boolean existsByNombreIgnoreCaseAndIdNot(String nombre, Long id);
}
