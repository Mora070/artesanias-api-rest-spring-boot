package com.jdc.artesanias.rest;

import com.jdc.artesanias.dto.CategoriaDTO;
import com.jdc.artesanias.service.CategoriaService;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categorias")
public class CategoriaRest {

    private final CategoriaService categoriaService;

    public CategoriaRest(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    @GetMapping("/listar")
    public ResponseEntity<List<CategoriaDTO>> listar() {
        return ResponseEntity.ok(categoriaService.listar());
    }

    @GetMapping("/listarby/{id}")
    public ResponseEntity<CategoriaDTO> buscarPorId(@PathVariable("id") int id) {
        return ResponseEntity.ok(categoriaService.buscarPorId(id));
    }

    @PostMapping("/crear")
    public ResponseEntity<CategoriaDTO> crear(@RequestBody @Validated CategoriaDTO dto) {
        return ResponseEntity.ok(categoriaService.crear(dto));
    }

    @PutMapping("/actualizar/{id}")
    public ResponseEntity<CategoriaDTO> actualizar(@PathVariable("id") int id,
                                                   @RequestBody @Validated CategoriaDTO dto) {
        return ResponseEntity.ok(categoriaService.actualizar(id, dto));
    }

    @DeleteMapping("/eliminar/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable("id") int id) {
        categoriaService.eliminar(id);
        return ResponseEntity.ok().build();
    }
}
