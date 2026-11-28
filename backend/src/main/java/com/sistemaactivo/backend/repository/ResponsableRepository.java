package com.sistemaactivo.backend.repository;
import com.sistemaactivo.backend.entity.Responsable;
import org.springframework.data.jpa.repository.JpaRepository;
public interface ResponsableRepository extends JpaRepository<Responsable, Long> {
    boolean existsByCiIgnoreCase(String ci);
    boolean existsByCiIgnoreCaseAndIdNot(String ci, Long id);
}
