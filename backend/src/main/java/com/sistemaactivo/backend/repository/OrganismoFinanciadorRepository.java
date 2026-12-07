package com.sistemaactivo.backend.repository;
import com.sistemaactivo.backend.entity.OrganismoFinanciador;
import org.springframework.data.jpa.repository.JpaRepository;
public interface OrganismoFinanciadorRepository extends JpaRepository<OrganismoFinanciador, Long> {
 java.util.Optional<OrganismoFinanciador> findByCodigoIgnoreCase(String codigo);
}
