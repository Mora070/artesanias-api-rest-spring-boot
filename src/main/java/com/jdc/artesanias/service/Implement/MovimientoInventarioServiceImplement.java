package com.jdc.artesanias.service.Implement;

import com.jdc.artesanias.dto.MovimientoInventarioDTO;
import com.jdc.artesanias.entity.MovimientoInventarioEntity;
import com.jdc.artesanias.entity.MovimientoInventarioEntity.TipoMovimiento;
import com.jdc.artesanias.entity.ProductoEntity;
import com.jdc.artesanias.repository.MovimientoInventarioRepository;
import com.jdc.artesanias.repository.ProductoRepository;
import com.jdc.artesanias.service.MovimientoInventarioService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class MovimientoInventarioServiceImplement implements MovimientoInventarioService {

    private final MovimientoInventarioRepository movimientoRepository;
    private final ProductoRepository productoRepository;

    public MovimientoInventarioServiceImplement(MovimientoInventarioRepository movimientoRepository,
                                                ProductoRepository productoRepository) {
        this.movimientoRepository = movimientoRepository;
        this.productoRepository = productoRepository;
    }

    // ---- Mappers ----
    private MovimientoInventarioDTO toDTO(MovimientoInventarioEntity e) {
        MovimientoInventarioDTO dto = new MovimientoInventarioDTO();
        dto.setIdMovimiento(e.getIdMovimiento());
        dto.setIdProducto(e.getProducto() != null ? e.getProducto().getIdProducto() : null);
        dto.setTipo(e.getTipo() != null ? e.getTipo().name() : null);
        dto.setCantidad(e.getCantidad());
        dto.setReferencia(e.getReferencia());
        dto.setDetalle(e.getDetalle());
        dto.setCreadoEn(e.getCreadoEn() != null ? e.getCreadoEn().toString() : null);
        return dto;
    }

    private MovimientoInventarioEntity toEntity(MovimientoInventarioDTO dto) {
        MovimientoInventarioEntity e = new MovimientoInventarioEntity();

        // Producto requerido
        if (dto.getIdProducto() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "idProducto es obligatorio");
        }
        ProductoEntity prod = productoRepository.findById(dto.getIdProducto())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado"));
        e.setProducto(prod);

        // Tipo requerido
        try {
            e.setTipo(TipoMovimiento.valueOf(dto.getTipo().toUpperCase()));
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "tipo inválido (use ENTRADA o SALIDA)");
        }

        e.setCantidad(dto.getCantidad());
        e.setReferencia(dto.getReferencia());
        e.setDetalle(dto.getDetalle());
        e.setCreadoEn(LocalDateTime.now());
        return e;
    }

    // ---- Service methods ----
    @Override
    public List<MovimientoInventarioDTO> listar() {
        return movimientoRepository.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    public List<MovimientoInventarioDTO> listarPorProducto(int idProducto) {
        return movimientoRepository.findByProducto_IdProducto(idProducto)
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    public MovimientoInventarioDTO buscarPorId(int idMovimiento) {
        MovimientoInventarioEntity e = movimientoRepository.findById(idMovimiento)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Movimiento no encontrado"));
        return toDTO(e);
    }

    @Override
    public MovimientoInventarioDTO registrar(MovimientoInventarioDTO dto) {
        MovimientoInventarioEntity e = toEntity(dto);
        MovimientoInventarioEntity saved = movimientoRepository.save(e);
        return toDTO(saved);
    }

    @Override
    public void eliminar(int idMovimiento) {
        if (!movimientoRepository.existsById(idMovimiento)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Movimiento no encontrado");
        }
        movimientoRepository.deleteById(idMovimiento);
    }
}
