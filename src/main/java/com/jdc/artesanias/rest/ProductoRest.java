package com.jdc.artesanias.rest;

import com.jdc.artesanias.dto.ProductoDTO;
import com.jdc.artesanias.service.ProductoService;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/productos")
public class ProductoRest {

    private final ProductoService productoService;

    public ProductoRest(ProductoService productoService) {
        this.productoService = productoService;
    }

    @GetMapping("/listar")
    public ResponseEntity<List<ProductoDTO>> listar() {
        return ResponseEntity.ok(productoService.listar());
    }

    @GetMapping("/listarby/{id}")
    public ResponseEntity<ProductoDTO> buscarPorId(@PathVariable("id") int id) {
        return ResponseEntity.ok(productoService.buscarPorId(id));
    }

    @PostMapping("/crear")
    public ResponseEntity<ProductoDTO> crear(@RequestBody @Validated ProductoDTO dto) {
        return ResponseEntity.ok(productoService.crear(dto));
    }

    @PutMapping("/actualizar/{id}")
    public ResponseEntity<ProductoDTO> actualizar(@PathVariable("id") int id,
                                                  @RequestBody @Validated ProductoDTO dto) {
        return ResponseEntity.ok(productoService.actualizar(id, dto));
    }

    @DeleteMapping("/eliminar/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable("id") int id) {
        productoService.eliminar(id);
        return ResponseEntity.ok().build();
    }
}
