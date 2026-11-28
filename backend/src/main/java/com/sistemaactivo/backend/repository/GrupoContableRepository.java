package com.sistemaactivo.backend.repository;
import com.sistemaactivo.backend.entity.GrupoContable;
import org.springframework.data.jpa.repository.JpaRepository;
public interface GrupoContableRepository extends JpaRepository<GrupoContable, Long> {
 boolean existsByNombreIgnoreCase(String nombre);
 boolean existsByNombreIgnoreCaseAndIdNot(String nombre, Long id);
}