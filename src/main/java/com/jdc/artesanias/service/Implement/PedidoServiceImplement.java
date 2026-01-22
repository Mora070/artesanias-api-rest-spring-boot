package com.jdc.artesanias.service.Implement;

import com.jdc.artesanias.dto.PedidoDTO;
import com.jdc.artesanias.dto.PedidoDetalleDTO;
import com.jdc.artesanias.entity.ClienteEntity;
import com.jdc.artesanias.entity.PedidoDetalleEntity;
import com.jdc.artesanias.entity.PedidoEntity;
import com.jdc.artesanias.entity.PedidoEstado;
import com.jdc.artesanias.entity.ProductoEntity;
import com.jdc.artesanias.repository.ClienteRepository;
import com.jdc.artesanias.repository.PedidoDetalleRepository;
import com.jdc.artesanias.repository.PedidoRepository;
import com.jdc.artesanias.repository.ProductoRepository;
import com.jdc.artesanias.service.PedidoService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Service
@Transactional
public class PedidoServiceImplement implements PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ClienteRepository clienteRepository;
    private final PedidoDetalleRepository detalleRepository;
    private final ProductoRepository productoRepository;

    private static final DateTimeFormatter ISO_FMT = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    public PedidoServiceImplement(PedidoRepository pedidoRepository,
                                  ClienteRepository clienteRepository,
                                  PedidoDetalleRepository detalleRepository,
                                  ProductoRepository productoRepository) {
        this.pedidoRepository = pedidoRepository;
        this.clienteRepository = clienteRepository;
        this.detalleRepository = detalleRepository;
        this.productoRepository = productoRepository;
    }

    /* =========================
       Mapeos DTO <-> Entity
       ========================= */
    private PedidoDTO toDTO(PedidoEntity e) {
        PedidoDTO dto = new PedidoDTO();
        dto.setIdPedido(e.getIdPedido());
        dto.setIdCliente(e.getCliente() != null ? e.getCliente().getIdCliente() : null);
        dto.setFechaPedido(e.getFechaPedido() != null ? e.getFechaPedido().format(ISO_FMT) : null);
        dto.setEstado(e.getEstado() != null ? e.getEstado().name() : null);
        dto.setObservaciones(e.getObservaciones());
        dto.setTotalBruto(e.getTotalBruto());
        dto.setDescuentoTotal(e.getDescuentoTotal());
        dto.setTotalNeto(e.getTotalNeto());
        return dto;
    }

    private PedidoDetalleDTO toDTO(PedidoDetalleEntity d) {
        PedidoDetalleDTO dto = new PedidoDetalleDTO();
        dto.setIdDetalle(d.getIdDetalle());
        dto.setIdPedido(d.getPedido() != null ? d.getPedido().getIdPedido() : null);
        dto.setIdProducto(d.getProducto() != null ? d.getProducto().getIdProducto() : null);
        dto.setCantidad(d.getCantidad());
        dto.setPrecioUnitario(d.getPrecioUnitario());
        dto.setSubtotalBruto(d.getSubtotalBruto());
        dto.setDescuentoLinea(d.getDescuentoLinea());
        dto.setSubtotalNeto(d.getSubtotalNeto());
        return dto;
    }

    private PedidoEstado parseEstado(String estado) {
        if (estado == null || estado.isBlank()) return PedidoEstado.PENDIENTE;
        try {
            return PedidoEstado.valueOf(estado.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Estado inválido. Valores permitidos: PENDIENTE, PAGADO, ANULADO, ENTREGADO");
        }
    }

    private PedidoEntity getPedidoOr404(int idPedido) {
        return pedidoRepository.findById(idPedido)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedido no encontrado"));
    }

    /* =========================
       CRUD Pedido (DTO)
       ========================= */
    @Override
    public List<PedidoDTO> listar() {
        return pedidoRepository.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    public PedidoDTO buscarPorId(int idPedido) {
        return toDTO(getPedidoOr404(idPedido));
    }

    @Override
    public PedidoDTO crear(PedidoDTO dto) {
        if (dto.getIdCliente() == null)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "idCliente es requerido");

        ClienteEntity cli = clienteRepository.findById(dto.getIdCliente())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente no encontrado"));

        PedidoEntity e = new PedidoEntity();
        e.setCliente(cli);
        e.setEstado(parseEstado(dto.getEstado()));
        e.setObservaciones(dto.getObservaciones());
        // Los totales inician en 0.0 por diseño de la BD/Entity

        PedidoEntity saved = pedidoRepository.save(e);
        return toDTO(saved);
    }

    @Override
    public PedidoDTO actualizar(int idPedido, PedidoDTO dto) {
        PedidoEntity db = getPedidoOr404(idPedido);

        if (dto.getIdCliente() != null) {
            ClienteEntity cli = clienteRepository.findById(dto.getIdCliente())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente no encontrado"));
            db.setCliente(cli);
        }
        if (dto.getEstado() != null) db.setEstado(parseEstado(dto.getEstado()));
        if (dto.getObservaciones() != null) db.setObservaciones(dto.getObservaciones());
        if (dto.getTotalBruto() != null) db.setTotalBruto(dto.getTotalBruto());
        if (dto.getDescuentoTotal() != null) db.setDescuentoTotal(dto.getDescuentoTotal());
        if (dto.getTotalNeto() != null) db.setTotalNeto(dto.getTotalNeto());

        return toDTO(pedidoRepository.save(db));
    }

    @Override
    public void eliminar(int idPedido) {
        if (!pedidoRepository.existsById(idPedido))
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedido no encontrado");
        pedidoRepository.deleteById(idPedido);
    }

    /* =========================
       Operaciones de negocio
       ========================= */
    @Override
    public PedidoDTO cambiarEstado(int idPedido, PedidoEstado nuevoEstado) {
        PedidoEntity db = getPedidoOr404(idPedido);
        db.setEstado(nuevoEstado);
        return toDTO(pedidoRepository.save(db));
    }

    @Override
    public PedidoDTO recalcularTotales(int idPedido) {
        PedidoEntity pedido = getPedidoOr404(idPedido);
        List<PedidoDetalleEntity> detalles = detalleRepository.findByPedido_IdPedido(idPedido);

        double totalBruto = 0.0;
        double totalDesc = 0.0;
        for (PedidoDetalleEntity d : detalles) {
            // asegurar consistencia de cada línea
            double sb = d.getCantidad() * d.getPrecioUnitario();
            d.setSubtotalBruto(sb);
            if (d.getDescuentoLinea() == null) d.setDescuentoLinea(0.0);
            d.setSubtotalNeto(sb - d.getDescuentoLinea());

            totalBruto += d.getSubtotalBruto();
            totalDesc  += d.getDescuentoLinea();
        }
        // guardar las líneas si hubo cambios de cálculo
        detalleRepository.saveAll(detalles);

        pedido.setTotalBruto(totalBruto);
        pedido.setDescuentoTotal(totalDesc);
        pedido.setTotalNeto(totalBruto - totalDesc);

        return toDTO(pedidoRepository.save(pedido));
    }

    @Override
    public PedidoDTO agregarDetalle(int idPedido, PedidoDetalleDTO detalleDTO) {
        PedidoEntity pedido = getPedidoOr404(idPedido);

        if (detalleDTO.getIdProducto() == null)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "idProducto es requerido");
        if (detalleDTO.getCantidad() == null || detalleDTO.getCantidad() <= 0)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "cantidad debe ser > 0");

        ProductoEntity producto = productoRepository.findById(detalleDTO.getIdProducto())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado"));

        Double precio = detalleDTO.getPrecioUnitario();
        if (precio == null) precio = producto.getPrecioUnitario();

        PedidoDetalleEntity d = new PedidoDetalleEntity();
        d.setPedido(pedido);
        d.setProducto(producto);
        d.setCantidad(detalleDTO.getCantidad());
        d.setPrecioUnitario(precio);
        d.setDescuentoLinea(detalleDTO.getDescuentoLinea() != null ? detalleDTO.getDescuentoLinea() : 0.0);

        // calcular totales de la línea
        double sb = d.getCantidad() * d.getPrecioUnitario();
        d.setSubtotalBruto(sb);
        d.setSubtotalNeto(sb - d.getDescuentoLinea());

        detalleRepository.save(d);

        // recalcular totales del pedido
        return recalcularTotales(idPedido);
    }

    @Override
    public PedidoDTO actualizarDetalle(int idPedido, int idDetalle, PedidoDetalleDTO detalleDTO) {
        PedidoEntity pedido = getPedidoOr404(idPedido);

        PedidoDetalleEntity d = detalleRepository.findById(idDetalle)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Detalle no encontrado"));

        if (!d.getPedido().getIdPedido().equals(pedido.getIdPedido()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El detalle no pertenece al pedido");

        if (detalleDTO.getIdProducto() != null) {
            ProductoEntity prod = productoRepository.findById(detalleDTO.getIdProducto())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado"));
            d.setProducto(prod);
        }
        if (detalleDTO.getCantidad() != null) d.setCantidad(detalleDTO.getCantidad());
        if (detalleDTO.getPrecioUnitario() != null) d.setPrecioUnitario(detalleDTO.getPrecioUnitario());
        if (detalleDTO.getDescuentoLinea() != null) d.setDescuentoLinea(detalleDTO.getDescuentoLinea());

        // recalcular línea
        double sb = d.getCantidad() * d.getPrecioUnitario();
        d.setSubtotalBruto(sb);
        d.setSubtotalNeto(sb - (d.getDescuentoLinea() != null ? d.getDescuentoLinea() : 0.0));

        detalleRepository.save(d);

        return recalcularTotales(idPedido);
    }

    @Override
    public PedidoDTO eliminarDetalle(int idPedido, int idDetalle) {
        PedidoEntity pedido = getPedidoOr404(idPedido);

        PedidoDetalleEntity d = detalleRepository.findById(idDetalle)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Detalle no encontrado"));

        if (!d.getPedido().getIdPedido().equals(pedido.getIdPedido()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El detalle no pertenece al pedido");

        detalleRepository.deleteById(idDetalle);
        return recalcularTotales(idPedido);
    }
}
