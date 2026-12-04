package com.sistemaactivo.backend;

import com.sistemaactivo.backend.controller.ResponsableController;
import com.sistemaactivo.backend.entity.Oficina;
import com.sistemaactivo.backend.entity.Responsable;
import com.sistemaactivo.backend.repository.ActivoFijoRepository;
import com.sistemaactivo.backend.repository.OficinaRepository;
import com.sistemaactivo.backend.repository.ResponsableRepository;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ResponsableControllerTest {
    @Test
    void cannotDeactivateResponsibleWithAssignedAssets() {
        ResponsableRepository responsables = mock(ResponsableRepository.class);
        OficinaRepository oficinas = mock(OficinaRepository.class);
        ActivoFijoRepository activos = mock(ActivoFijoRepository.class);
        Responsable responsable = new Responsable(); responsable.setId(4L);
        when(responsables.findById(4L)).thenReturn(Optional.of(responsable));
        when(activos.existsByResponsable_Id(4L)).thenReturn(true);

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> new ResponsableController(responsables, oficinas, activos).inactivar(4L));

        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
        verify(responsables, never()).save(any());
    }

    @Test
    void rejectsCiShorterThanSixCharacters() {
        ResponsableRepository responsables = mock(ResponsableRepository.class);
        OficinaRepository oficinas = mock(OficinaRepository.class);
        ActivoFijoRepository activos = mock(ActivoFijoRepository.class);
        Oficina oficina = new Oficina(); oficina.setId(2L);
        when(oficinas.findById(2L)).thenReturn(Optional.of(oficina));
        Responsable input = new Responsable();
        input.setNombre("Nombre Apellido"); input.setCargo("Cargo"); input.setCi("12345"); input.setExpedido("PTS");
        input.setOficina(oficina);

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> new ResponsableController(responsables, oficinas, activos).crear(input));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
        assertEquals("La cedula debe al menos tener 6 digitos.", error.getReason());
        verify(responsables, never()).save(any());
    }

    @Test
    void rejectsResponsibleWithEmptyExpedition() {
        ResponsableRepository responsables = mock(ResponsableRepository.class);
        OficinaRepository oficinas = mock(OficinaRepository.class);
        ActivoFijoRepository activos = mock(ActivoFijoRepository.class);
        Oficina oficina = new Oficina(); oficina.setId(2L);
        when(oficinas.findById(2L)).thenReturn(Optional.of(oficina));
        Responsable input = new Responsable();
        input.setNombre("Nombre Apellido"); input.setCargo("Cargo"); input.setCi("123456"); input.setExpedido(" ");
        input.setOficina(oficina);

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> new ResponsableController(responsables, oficinas, activos).crear(input));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
        assertEquals("Se debe seleccionar un lugar de expedición.", error.getReason());
        verify(responsables, never()).save(any());
    }

    @Test
    void rejectsDuplicateResponsibleCiWithExpectedMessage() {
        ResponsableRepository responsables = mock(ResponsableRepository.class);
        OficinaRepository oficinas = mock(OficinaRepository.class);
        ActivoFijoRepository activos = mock(ActivoFijoRepository.class);
        Oficina oficina = new Oficina(); oficina.setId(2L);
        when(oficinas.findById(2L)).thenReturn(Optional.of(oficina));
        when(responsables.existsByCiIgnoreCase("123456")).thenReturn(true);
        Responsable input = new Responsable();
        input.setNombre("Nombre Apellido"); input.setCargo("Cargo"); input.setCi("123456"); input.setExpedido("PTS");
        input.setOficina(oficina);

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> new ResponsableController(responsables, oficinas, activos).crear(input));

        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
        assertEquals("El responsable ya fue registrado.", error.getReason());
        verify(responsables, never()).save(any());
    }

    @Test
    void rejectsExpeditionValuesOutsideBolivianDepartmentCatalog() {
        ResponsableRepository responsables = mock(ResponsableRepository.class);
        OficinaRepository oficinas = mock(OficinaRepository.class);
        ActivoFijoRepository activos = mock(ActivoFijoRepository.class);
        Oficina oficina = new Oficina(); oficina.setId(2L);
        when(oficinas.findById(2L)).thenReturn(Optional.of(oficina));
        Responsable input = new Responsable();
        input.setNombre("Nombre Apellido"); input.setCargo("Cargo"); input.setCi("1234567"); input.setExpedido("XX");
        input.setOficina(oficina);

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> new ResponsableController(responsables, oficinas, activos).crear(input));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
    }
}
