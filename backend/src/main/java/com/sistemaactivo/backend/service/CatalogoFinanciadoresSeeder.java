package com.sistemaactivo.backend.service;

import com.sistemaactivo.backend.entity.OrganismoFinanciador;
import com.sistemaactivo.backend.repository.OrganismoFinanciadorRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Seeds the base official MEFP financing sources required by the VSIAF asset form. */
@Component
public class CatalogoFinanciadoresSeeder implements ApplicationRunner {
    private record Fuente(String codigo, String nombre) {}
    private static final List<Fuente> FUENTES = List.of(
            new Fuente("111", "TESORO GENERAL DE LA NACION"),
            new Fuente("112", "TESORO GENERAL DE LA NACION - PAPELES"),
            new Fuente("113", "TESORO GENERAL DE LA NACION - COPARTICIPACION TRIBUTARIA"),
            new Fuente("114", "RECURSOS DE CONTRAVALOR"),
            new Fuente("116", "TESORO GENERAL DE LA NACION - FONDO DE COMPENSACION DEPARTAMENTAL"),
            new Fuente("117", "TESORO GENERAL DE LA NACION - IEHD"),
            new Fuente("119", "TESORO GENERAL DE LA NACION - IDH"),
            new Fuente("121", "TESORO GENERAL DE LA NACION - PATENTES PETROLERAS"),
            new Fuente("129", "OTROS ORGANISMOS FINANCIADORES DEL GOBIERNO"),
            new Fuente("210", "RECURSOS ESPECIFICOS DE LAS MUNICIPALIDADES E INDIGENA ORIGINARIO CAMPESINO"),
            new Fuente("220", "REGALIAS"),
            new Fuente("230", "OTROS RECURSOS ESPECIFICOS")
    );

    private final OrganismoFinanciadorRepository repository;
    public CatalogoFinanciadoresSeeder(OrganismoFinanciadorRepository repository) { this.repository = repository; }

    @Override @Transactional
    public void run(ApplicationArguments args) {
        for (Fuente fuente : FUENTES) {
            OrganismoFinanciador organismo = repository.findByCodigoIgnoreCase(fuente.codigo()).orElseGet(OrganismoFinanciador::new);
            organismo.setCodigo(fuente.codigo());
            organismo.setNombre(fuente.nombre());
            if (organismo.getActivo() == null) organismo.setActivo(true);
            repository.save(organismo);
        }
    }
}
