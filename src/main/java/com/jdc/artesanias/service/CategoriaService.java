package com.jdc.artesanias.service;

import com.jdc.artesanias.dto.CategoriaDTO;
import java.util.List;

public interface CategoriaService {

    List<CategoriaDTO> listar();

    CategoriaDTO buscarPorId(int idCategoria);

    CategoriaDTO crear(CategoriaDTO dto);

    CategoriaDTO actualizar(int idCategoria, CategoriaDTO dto);

    void eliminar(int idCategoria);
}
