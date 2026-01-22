package com.jdc.artesanias.rest;

import com.jdc.artesanias.dto.PedidoDetalleDTO;
import com.jdc.artesanias.service.PedidoDetalleService;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pedidos/detalles")
public class PedidoDetalleRest {

    private final PedidoDetalleService detalleService;

    public PedidoDetalleRest(PedidoDetalleService detalleService) {
        this.detalleService = detalleService;
    }

    @GetMapping("/pedido/{idPedido}")
    public ResponseEntity<List<PedidoDetalleDTO>> listarPorPedido(@PathVariable int idPedido) {
        return ResponseEntity.ok(detalleService.listarPorPedido(idPedido));
    }

    @GetMapping("/listarby/{idDetalle}")
    public ResponseEntity<PedidoDetalleDTO> buscarPorId(@PathVariable int idDetalle) {
        return ResponseEntity.ok(detalleService.buscarPorId(idDetalle));
    }

    @PostMapping("/pedido/{idPedido}/crear")
    public ResponseEntity<PedidoDetalleDTO> crear(@PathVariable int idPedido,
                                                  @RequestBody @Validated PedidoDetalleDTO dto) {
        return ResponseEntity.ok(detalleService.crear(idPedido, dto));
    }

    @PutMapping("/actualizar/{idDetalle}")
    public ResponseEntity<PedidoDetalleDTO> actualizar(@PathVariable int idDetalle,
                                                       @RequestBody @Validated PedidoDetalleDTO dto) {
        return ResponseEntity.ok(detalleService.actualizar(idDetalle, dto));
    }

    @DeleteMapping("/eliminar/{idDetalle}")
    public ResponseEntity<Void> eliminar(@PathVariable int idDetalle) {
        detalleService.eliminar(idDetalle);
        return ResponseEntity.ok().build();
    }
}
