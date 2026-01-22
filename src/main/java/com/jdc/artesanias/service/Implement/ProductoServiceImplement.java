package com.jdc.artesanias.service.Implement;

import com.jdc.artesanias.dto.ProductoDTO;
import com.jdc.artesanias.entity.CategoriaEntity;
import com.jdc.artesanias.entity.ProductoEntity;
import com.jdc.artesanias.repository.CategoriaRepository;
import com.jdc.artesanias.repository.ProductoRepository;
import com.jdc.artesanias.service.ProductoService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class ProductoServiceImplement implements ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;

    private static final DateTimeFormatter ISO_FMT = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    public ProductoServiceImplement(ProductoRepository productoRepository,
                                    CategoriaRepository categoriaRepository) {
        this.productoRepository = productoRepository;
        this.categoriaRepository = categoriaRepository;
    }

    /* =========================
       Mapeos DTO <-> Entity
       ========================= */

    private ProductoDTO toDTO(ProductoEntity e) {
        ProductoDTO dto = new ProductoDTO();
        dto.setIdProducto(e.getIdProducto());
        dto.setIdCategoria(
                e.getCategoria() != null ? e.getCategoria().getIdCategoria() : null
        );
        dto.setNombre(e.getNombre());
        dto.setDescripcion(e.getDescripcion());
        dto.setPrecioUnitario(e.getPrecioUnitario());
        dto.setStockActual(e.getStockActual());
        dto.setActivo(e.getActivo());
        dto.setCreadoEn(
                e.getCreadoEn() != null ? e.getCreadoEn().format(ISO_FMT) : null
        );
        return dto;
    }

    /* =========================
       CRUD con DTO
       ========================= */

    @Override
    public List<ProductoDTO> listar() {
        return productoRepository.findAll()
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public ProductoDTO buscarPorId(int idProducto) {
        ProductoEntity e = productoRepository.findById(idProducto)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado"));
        return toDTO(e);
    }

    @Override
    public ProductoDTO crear(ProductoDTO dto) {
        ProductoEntity entity = new ProductoEntity();
        entity.setNombre(dto.getNombre());
        entity.setDescripcion(dto.getDescripcion());
        entity.setPrecioUnitario(dto.getPrecioUnitario());
        entity.setStockActual(dto.getStockActual() != null ? dto.getStockActual() : 0);
        entity.setActivo(dto.getActivo() != null ? dto.getActivo() : Boolean.TRUE);

        // categoría (opcional)
        if (dto.getIdCategoria() != null) {
            CategoriaEntity cat = categoriaRepository.findById(dto.getIdCategoria())
                    .orElseThrow(() ->
                            new ResponseStatusException(HttpStatus.NOT_FOUND, "Categoría no encontrada"));
            entity.setCategoria(cat);
        } else {
            entity.setCategoria(null);
        }

        ProductoEntity saved = productoRepository.save(entity);
        return toDTO(saved);
    }

    @Override
    public ProductoDTO actualizar(int idProducto, ProductoDTO dto) {
        ProductoEntity db = productoRepository.findById(idProducto)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado"));

        if (dto.getNombre() != null) db.setNombre(dto.getNombre());
        if (dto.getDescripcion() != null) db.setDescripcion(dto.getDescripcion());
        if (dto.getPrecioUnitario() != null) db.setPrecioUnitario(dto.getPrecioUnitario());
        if (dto.getStockActual() != null) db.setStockActual(dto.getStockActual());
        if (dto.getActivo() != null) db.setActivo(dto.getActivo());

        // cambiar categoría si viene idCategoria
        if (dto.getIdCategoria() != null) {
            CategoriaEntity cat = categoriaRepository.findById(dto.getIdCategoria())
                    .orElseThrow(() ->
                            new ResponseStatusException(HttpStatus.NOT_FOUND, "Categoría no encontrada"));
            db.setCategoria(cat);
        }

        ProductoEntity updated = productoRepository.save(db);
        return toDTO(updated);
    }

    @Override
    public void eliminar(int idProducto) {
        if (!productoRepository.existsById(idProducto)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado");
        }
        productoRepository.deleteById(idProducto);
    }

    /* =========================
       Métodos extra
       ========================= */

    @Override
    public List<ProductoDTO> listarActivos() {
        return productoRepository.findAll()
                .stream()
                .filter(p -> Boolean.TRUE.equals(p.getActivo()))
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<ProductoDTO> listarPorCategoria(int idCategoria) {
        return productoRepository.findAll()
                .stream()
                .filter(p -> p.getCategoria() != null
                        && p.getCategoria().getIdCategoria() == idCategoria)
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
}
