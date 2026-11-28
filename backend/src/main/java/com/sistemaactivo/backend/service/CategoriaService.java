package com.sistemaactivo.backend.service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.sistemaactivo.backend.entity.Categoria;
import com.sistemaactivo.backend.repository.CategoriaRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    public CategoriaService(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    public List<Categoria> listarTodas() {
        return categoriaRepository.findAll();
    }

    public Categoria buscarPorId(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se encontró la categoría con ID: " + id
                ));
    }

    public Categoria crear(Categoria categoria) {
        if (categoriaRepository.existsByCodigo(categoria.getCodigo())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe una categoría con el código: " + categoria.getCodigo()
            );
        }

        return categoriaRepository.save(categoria);
    }
    public Categoria actualizar(Long id, Categoria datos) {
        Categoria existente = buscarPorId(id);

        if (categoriaRepository.existsByCodigoAndIdNot(datos.getCodigo(), id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe otra categoría con el código: " + datos.getCodigo()
            );
        }

        existente.setCodigo(datos.getCodigo());
        existente.setNombre(datos.getNombre());
        existente.setDescripcion(datos.getDescripcion());
        existente.setEstado(datos.getEstado());

        return categoriaRepository.save(existente);
    }

    public Categoria desactivar(Long id) {
        Categoria existente = buscarPorId(id);
        existente.setEstado(false);
        return categoriaRepository.save(existente);
    }
}
