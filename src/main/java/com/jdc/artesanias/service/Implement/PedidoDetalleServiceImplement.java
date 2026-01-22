package com.jdc.artesanias.service.Implement;

import com.jdc.artesanias.dto.PedidoDetalleDTO;
import com.jdc.artesanias.entity.PedidoDetalleEntity;
import com.jdc.artesanias.entity.PedidoEntity;
import com.jdc.artesanias.entity.ProductoEntity;
import com.jdc.artesanias.repository.PedidoDetalleRepository;
import com.jdc.artesanias.repository.PedidoRepository;
import com.jdc.artesanias.repository.ProductoRepository;
import com.jdc.artesanias.service.PedidoDetalleService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class PedidoDetalleServiceImplement implements PedidoDetalleService {

    private final PedidoDetalleRepository detalleRepository;
    private final PedidoRepository pedidoRepository;
    private final ProductoRepository productoRepository;

    public PedidoDetalleServiceImplement(PedidoDetalleRepository detalleRepository,
                                         PedidoRepository pedidoRepository,
                                         ProductoRepository productoRepository) {
        this.detalleRepository = detalleRepository;
        this.pedidoRepository = pedidoRepository;
        this.productoRepository = productoRepository;
    }

    // ======================
    // Helpers de conversión
    // ======================

    private PedidoDetalleDTO toDTO(PedidoDetalleEntity e) {
        PedidoDetalleDTO dto = new PedidoDetalleDTO();
        dto.setIdDetalle(e.getIdDetalle());
        dto.setIdPedido(e.getPedido() != null ? e.getPedido().getIdPedido() : null);
        dto.setIdProducto(e.getProducto() != null ? e.getProducto().getIdProducto() : null);
        dto.setCantidad(e.getCantidad());
        dto.setPrecioUnitario(e.getPrecioUnitario());
        dto.setSubtotalBruto(e.getSubtotalBruto());
        dto.setDescuentoLinea(e.getDescuentoLinea());
        dto.setSubtotalNeto(e.getSubtotalNeto());
        return dto;
    }

    private void calcularTotales(PedidoDetalleEntity e) {
        // Si no viene precioUnitario, se protege fuera de aquí (al crear/actualizar)
        double precio = e.getPrecioUnitario() != null ? e.getPrecioUnitario() : 0.0;
        int cant = e.getCantidad() != null ? e.getCantidad() : 0;
        double bruto = precio * cant;
        e.setSubtotalBruto(e.getSubtotalBruto() != null ? e.getSubtotalBruto() : bruto);
        e.setDescuentoLinea(e.getDescuentoLinea() != null ? e.getDescuentoLinea() : 0.0);
        e.setSubtotalNeto(e.getSubtotalBruto() - e.getDescuentoLinea());
    }

    // ======================
    // Implementación Service
    // ======================

    @Override
    public List<PedidoDetalleDTO> listarPorPedido(int idPedido) {
        // Verificamos que exista el pedido (opcional pero recomendado)
        if (!pedidoRepository.existsById(idPedido)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedido no encontrado");
        }
        return detalleRepository.findByPedido_IdPedido(idPedido)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public PedidoDetalleDTO buscarPorId(int idDetalle) {
        PedidoDetalleEntity e = detalleRepository.findById(idDetalle)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Detalle no encontrado"));
        return toDTO(e);
    }

    @Override
    public PedidoDetalleDTO crear(int idPedido, PedidoDetalleDTO dto) {
        // Validar pedido
        PedidoEntity pedido = pedidoRepository.findById(idPedido)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedido no encontrado"));

        // Validar producto
        if (dto.getIdProducto() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "idProducto es requerido");
        }
        ProductoEntity producto = productoRepository.findById(dto.getIdProducto())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado"));

        // Armar entidad
        PedidoDetalleEntity e = new PedidoDetalleEntity();
        e.setIdDetalle(null);
        e.setPedido(pedido);
        e.setProducto(producto);

        // Si el precioUnitario no viene en DTO, usamos el precio del producto
        Double precio = dto.getPrecioUnitario() != null ? dto.getPrecioUnitario() : producto.getPrecioUnitario();
        if (precio == null) precio = 0.0;

        e.setPrecioUnitario(precio);
        e.setCantidad(dto.getCantidad() != null ? dto.getCantidad() : 0);
        e.setSubtotalBruto(dto.getSubtotalBruto());   // si no viene, se recalcula abajo
        e.setDescuentoLinea(dto.getDescuentoLinea()); // si no viene, se pone 0 abajo
        e.setSubtotalNeto(dto.getSubtotalNeto());     // si no viene, se recalcula abajo

        // Cálculo seguro de totales
        calcularTotales(e);

        PedidoDetalleEntity saved = detalleRepository.save(e);
        return toDTO(saved);
    }

    @Override
    public PedidoDetalleDTO actualizar(int idDetalle, PedidoDetalleDTO dto) {
        PedidoDetalleEntity db = detalleRepository.findById(idDetalle)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Detalle no encontrado"));

        // Cambiar producto si viene
        if (dto.getIdProducto() != null) {
            ProductoEntity prod = productoRepository.findById(dto.getIdProducto())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado"));
            db.setProducto(prod);
        }

        // Actualizar campos numéricos (si vienen)
        if (dto.getCantidad() != null) db.setCantidad(dto.getCantidad());

        if (dto.getPrecioUnitario() != null) {
            db.setPrecioUnitario(dto.getPrecioUnitario());
        } else if (db.getPrecioUnitario() == null && db.getProducto() != null) {
            // Si no tenía precio, usa el del producto
            db.setPrecioUnitario(db.getProducto().getPrecioUnitario());
        }

        // Si el front envía totales explícitos, los respetamos; si no, recalculamos
        if (dto.getSubtotalBruto() != null) db.setSubtotalBruto(dto.getSubtotalBruto());
        if (dto.getDescuentoLinea() != null) db.setDescuentoLinea(dto.getDescuentoLinea());
        if (dto.getSubtotalNeto() != null) db.setSubtotalNeto(dto.getSubtotalNeto());

        calcularTotales(db);

        PedidoDetalleEntity updated = detalleRepository.save(db);
        return toDTO(updated);
    }

    @Override
    public void eliminar(int idDetalle) {
        if (!detalleRepository.existsById(idDetalle)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Detalle no encontrado");
        }
        detalleRepository.deleteById(idDetalle);
    }
}
