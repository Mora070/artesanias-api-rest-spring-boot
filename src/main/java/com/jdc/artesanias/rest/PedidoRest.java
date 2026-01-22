package com.jdc.artesanias.rest;

import com.jdc.artesanias.dto.PedidoDTO;
import com.jdc.artesanias.dto.PedidoDetalleDTO;
import com.jdc.artesanias.entity.PedidoEstado;
import com.jdc.artesanias.service.PedidoDetalleService;
import com.jdc.artesanias.service.PedidoService;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoRest {

    private final PedidoService pedidoService;
    private final PedidoDetalleService detalleService; // opcional si expones listados de detalles aquí

    public PedidoRest(PedidoService pedidoService, PedidoDetalleService detalleService) {
        this.pedidoService = pedidoService;
        this.detalleService = detalleService;
    }

    // CRUD básico de Pedido (DTO)
    @GetMapping("/listar")
    public ResponseEntity<List<PedidoDTO>> listar() {
        return ResponseEntity.ok(pedidoService.listar());
    }

    @GetMapping("/listarby/{idPedido}")
    public ResponseEntity<PedidoDTO> buscarPorId(@PathVariable int idPedido) {
        return ResponseEntity.ok(pedidoService.buscarPorId(idPedido));
    }

    @PostMapping("/crear")
    public ResponseEntity<PedidoDTO> crear(@RequestBody @Validated PedidoDTO dto) {
        return ResponseEntity.ok(pedidoService.crear(dto));
    }

    @PutMapping("/actualizar/{idPedido}")
    public ResponseEntity<PedidoDTO> actualizar(@PathVariable int idPedido,
                                                @RequestBody @Validated PedidoDTO dto) {
        return ResponseEntity.ok(pedidoService.actualizar(idPedido, dto));
    }

    @DeleteMapping("/eliminar/{idPedido}")
    public ResponseEntity<Void> eliminar(@PathVariable int idPedido) {
        pedidoService.eliminar(idPedido);
        return ResponseEntity.ok().build();
    }

    // --------- Operaciones de negocio del pedido ---------

    @PostMapping("/{idPedido}/estado/{nuevoEstado}")
    public ResponseEntity<PedidoDTO> cambiarEstado(@PathVariable int idPedido,
                                                   @PathVariable PedidoEstado nuevoEstado) {
        return ResponseEntity.ok(pedidoService.cambiarEstado(idPedido, nuevoEstado));
    }

    @PostMapping("/{idPedido}/recalcular")
    public ResponseEntity<PedidoDTO> recalcularTotales(@PathVariable int idPedido) {
        return ResponseEntity.ok(pedidoService.recalcularTotales(idPedido));
    }

    // Manejo de detalles desde Pedido
    @PostMapping("/{idPedido}/detalles/agregar")
    public ResponseEntity<PedidoDTO> agregarDetalle(@PathVariable int idPedido,
                                                    @RequestBody @Validated PedidoDetalleDTO dto) {
        return ResponseEntity.ok(pedidoService.agregarDetalle(idPedido, dto));
    }

    @PutMapping("/{idPedido}/detalles/{idDetalle}")
    public ResponseEntity<PedidoDTO> actualizarDetalle(@PathVariable int idPedido,
                                                       @PathVariable int idDetalle,
                                                       @RequestBody @Validated PedidoDetalleDTO dto) {
        return ResponseEntity.ok(pedidoService.actualizarDetalle(idPedido, idDetalle, dto));
    }

    @DeleteMapping("/{idPedido}/detalles/{idDetalle}")
    public ResponseEntity<PedidoDTO> eliminarDetalle(@PathVariable int idPedido,
                                                     @PathVariable int idDetalle) {
        return ResponseEntity.ok(pedidoService.eliminarDetalle(idPedido, idDetalle));
    }

    // (Opcional) listar detalles del pedido desde aquí
    @GetMapping("/{idPedido}/detalles")
    public ResponseEntity<List<PedidoDetalleDTO>> listarDetalles(@PathVariable int idPedido) {
        return ResponseEntity.ok(detalleService.listarPorPedido(idPedido));
    }
}
