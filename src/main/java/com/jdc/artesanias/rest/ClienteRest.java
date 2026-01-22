package com.jdc.artesanias.rest;

import com.jdc.artesanias.dto.ClienteDTO;
import com.jdc.artesanias.service.ClienteService;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/clientes")
public class ClienteRest {

    private final ClienteService clienteService;

    public ClienteRest(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @GetMapping("/listar")
    public ResponseEntity<List<ClienteDTO>> listar() {
        return ResponseEntity.ok(clienteService.listar());
    }

    @GetMapping("/listarby/{id}")
    public ResponseEntity<ClienteDTO> buscarPorId(@PathVariable("id") int id) {
        return ResponseEntity.ok(clienteService.buscarPorId(id));
    }

    @PostMapping("/crear")
    public ResponseEntity<ClienteDTO> crear(@RequestBody @Validated ClienteDTO dto) {
        return ResponseEntity.ok(clienteService.crear(dto));
    }

    @PutMapping("/actualizar/{id}")
    public ResponseEntity<ClienteDTO> actualizar(@PathVariable("id") int id,
                                                 @RequestBody @Validated ClienteDTO dto) {
        return ResponseEntity.ok(clienteService.actualizar(id, dto));
    }

    @DeleteMapping("/eliminar/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable("id") int id) {
        clienteService.eliminar(id);
        return ResponseEntity.ok().build();
    }
}
