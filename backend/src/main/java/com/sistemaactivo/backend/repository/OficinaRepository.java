package com.sistemaactivo.backend.repository;
import com.sistemaactivo.backend.entity.Oficina;
import org.springframework.data.jpa.repository.JpaRepository;
public interface OficinaRepository extends JpaRepository<Oficina, Long> {
    java.util.List<Oficina> findAllByUnidad_Id(Long unidadId);
    boolean existsByUnidad_Id(Long unidadId);
    boolean existsByUnidad_IdAndCodigoIgnoreCase(Long unidadId, String codigo);
    boolean existsByUnidad_IdAndCodigoIgnoreCaseAndIdNot(Long unidadId, String codigo, Long id);
}
