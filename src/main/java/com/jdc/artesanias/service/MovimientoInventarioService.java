package com.jdc.artesanias.service;

import com.jdc.artesanias.dto.MovimientoInventarioDTO;
import java.util.List;

public interface MovimientoInventarioService {

    List<MovimientoInventarioDTO> listar();

    List<MovimientoInventarioDTO> listarPorProducto(int idProducto);

    MovimientoInventarioDTO buscarPorId(int idMovimiento);

    MovimientoInventarioDTO registrar(MovimientoInventarioDTO dto);

    void eliminar(int idMovimiento);
}
