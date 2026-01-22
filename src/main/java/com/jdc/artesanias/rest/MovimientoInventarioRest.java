package com.jdc.artesanias.rest;

import com.jdc.artesanias.dto.MovimientoInventarioDTO;
import com.jdc.artesanias.service.MovimientoInventarioService;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/movimientos")
public class MovimientoInventarioRest {

    private final MovimientoInventarioService movimientoService;

    public MovimientoInventarioRest(MovimientoInventarioService movimientoService) {
        this.movimientoService = movimientoService;
    }

    @GetMapping("/listar")
    public ResponseEntity<List<MovimientoInventarioDTO>> listar() {
        return ResponseEntity.ok(movimientoService.listar());
    }

    @GetMapping("/producto/{idProducto}")
    public ResponseEntity<List<MovimientoInventarioDTO>> listarPorProducto(@PathVariable int idProducto) {
        return ResponseEntity.ok(movimientoService.listarPorProducto(idProducto));
    }

    @GetMapping("/listarby/{id}")
    public ResponseEntity<MovimientoInventarioDTO> buscarPorId(@PathVariable("id") int id) {
        return ResponseEntity.ok(movimientoService.buscarPorId(id));
    }

    @PostMapping("/registrar")
    public ResponseEntity<MovimientoInventarioDTO> registrar(@RequestBody @Validated MovimientoInventarioDTO dto) {
        return ResponseEntity.ok(movimientoService.registrar(dto));
    }

    @DeleteMapping("/eliminar/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable("id") int id) {
        movimientoService.eliminar(id);
        return ResponseEntity.ok().build();
    }
}
