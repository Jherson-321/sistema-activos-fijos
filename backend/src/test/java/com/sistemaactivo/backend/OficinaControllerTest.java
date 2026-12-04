package com.sistemaactivo.backend;

import com.sistemaactivo.backend.controller.OficinaController;
import com.sistemaactivo.backend.dto.OficinaRequest;
import com.sistemaactivo.backend.entity.Oficina;
import com.sistemaactivo.backend.entity.Unidad;
import com.sistemaactivo.backend.repository.ActivoFijoRepository;
import com.sistemaactivo.backend.repository.OficinaRepository;
import com.sistemaactivo.backend.repository.UnidadRepository;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class OficinaControllerTest {
    @Test
    void createAssignsAutomaticDbfCodeAndReturnsDbfFieldNames() {
        OficinaRepository offices = mock(OficinaRepository.class);
        UnidadRepository units = mock(UnidadRepository.class);
        ActivoFijoRepository assets = mock(ActivoFijoRepository.class);
        Unidad unit = new Unidad(); unit.setId(7L); unit.setCodigo("SIS"); unit.setDescripcion("Ingeniería de Sistemas");
        when(units.findAll()).thenReturn(List.of(unit));
        Oficina previous = new Oficina(); previous.setCodigo("4");
        when(offices.findAllByUnidad_Id(7L)).thenReturn(List.of(previous));
        when(offices.save(any(Oficina.class))).thenAnswer(call -> { Oficina saved = call.getArgument(0); saved.setId(8L); return saved; });

        var response = new OficinaController(offices, units, assets)
                .crear(new OficinaRequest("143", "SIS", "CARRERA DE SISTEMAS", "OBSERVACIÓN"));

        assertEquals(5, response.CODOFIC());
        assertEquals("143", response.ENTIDAD());
        assertEquals("SIS", response.UNIDAD());
        assertEquals("CARRERA DE SISTEMAS", response.NOMOFIC());
        assertEquals("OBSERVACIÓN", response.OBSERV());
        assertNotNull(response.FEULT());
        assertEquals("admin", response.USUAR());
        assertEquals(3, response.API_ESTADO());
    }

    @Test
    void createRejectsDuplicateOfficeNameIgnoringCaseAndWhitespace() {
        OficinaRepository offices = mock(OficinaRepository.class);
        UnidadRepository units = mock(UnidadRepository.class);
        ActivoFijoRepository assets = mock(ActivoFijoRepository.class);
        Unidad unit = new Unidad(); unit.setId(7L); unit.setCodigo("SIS");
        when(units.findAll()).thenReturn(List.of(unit));
        Oficina existing = new Oficina(); existing.setId(3L); existing.setNombre("Carrera de Sistemas");
        when(offices.findAllByUnidad_Id(7L)).thenReturn(List.of(existing));

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> new OficinaController(offices, units, assets).crear(
                        new OficinaRequest("143", "SIS", "  CARRERA DE SISTEMAS ", "otra observación")));

        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
        assertEquals("El nombre de la oficina ya fue registrado.", error.getReason());
        verify(offices, never()).save(any());
    }

    @Test
    void cannotDeactivateOfficeWithAssignedAssets() {
        OficinaRepository offices = mock(OficinaRepository.class);
        UnidadRepository units = mock(UnidadRepository.class);
        ActivoFijoRepository assets = mock(ActivoFijoRepository.class);
        Oficina office = new Oficina(); office.setId(8L);
        when(offices.findById(8L)).thenReturn(Optional.of(office));
        when(assets.existsByOficina_Id(8L)).thenReturn(true);

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> new OficinaController(offices, units, assets).inactivar(8L));

        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
        verify(offices, never()).save(any());
    }
}
