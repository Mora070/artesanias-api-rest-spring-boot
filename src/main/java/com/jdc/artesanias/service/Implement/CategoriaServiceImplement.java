package com.jdc.artesanias.service.Implement;

import com.jdc.artesanias.dto.CategoriaDTO;
import com.jdc.artesanias.entity.CategoriaEntity;
import com.jdc.artesanias.repository.CategoriaRepository;
import com.jdc.artesanias.service.CategoriaService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class CategoriaServiceImplement implements CategoriaService {

    private final CategoriaRepository repository;

    public CategoriaServiceImplement(CategoriaRepository repository) {
        this.repository = repository;
    }

    /* ====== Mapeos DTO <-> Entity ====== */

    private CategoriaDTO toDTO(CategoriaEntity e) {
        CategoriaDTO dto = new CategoriaDTO();
        dto.setIdCategoria(e.getIdCategoria());
        dto.setNombre(e.getNombre());
        dto.setDescripcion(e.getDescripcion());
        return dto;
    }

    private CategoriaEntity toEntity(CategoriaDTO dto) {
        CategoriaEntity e = new CategoriaEntity();
        e.setIdCategoria(dto.getIdCategoria());
        e.setNombre(dto.getNombre());
        e.setDescripcion(dto.getDescripcion());
        return e;
    }

    /* ============ CRUD ============ */

    @Override
    public List<CategoriaDTO> listar() {
        return repository.findAll()
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public CategoriaDTO buscarPorId(int idCategoria) {
        CategoriaEntity e = repository.findById(idCategoria)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "Categoría no encontrada"));
        return toDTO(e);
    }

    @Override
    public CategoriaDTO crear(CategoriaDTO dto) {
        CategoriaEntity e = toEntity(dto);
        e.setIdCategoria(null); // autoincrement
        return toDTO(repository.save(e));
    }

    @Override
    public CategoriaDTO actualizar(int idCategoria, CategoriaDTO dto) {
        CategoriaEntity db = repository.findById(idCategoria)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "Categoría no encontrada"));

        db.setNombre(dto.getNombre());
        db.setDescripcion(dto.getDescripcion());

        return toDTO(repository.save(db));
    }

    @Override
    public void eliminar(int idCategoria) {
        if (!repository.existsById(idCategoria)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Categoría no encontrada");
        }
        repository.deleteById(idCategoria);
    }
}
