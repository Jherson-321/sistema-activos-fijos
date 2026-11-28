package com.sistemaactivo.backend.repository;
import com.sistemaactivo.backend.entity.Auxiliar;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
public interface AuxiliarRepository extends JpaRepository<Auxiliar,Long> {
 List<Auxiliar> findByGrupo_IdOrderByCodigoAsc(Long grupoId);
 Optional<Auxiliar> findByGrupo_IdAndCodigo(Long grupoId,String codigo);
 boolean existsByGrupo_Id(Long grupoId);
}
