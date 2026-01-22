package com.jdc.artesanias.service;

import com.jdc.artesanias.dto.ProductoDTO;
import java.util.List;

public interface ProductoService {

    List<ProductoDTO> listar();

    ProductoDTO buscarPorId(int idProducto);

    ProductoDTO crear(ProductoDTO dto);

    ProductoDTO actualizar(int idProducto, ProductoDTO dto);

    void eliminar(int idProducto);

    // Opcionales útiles
    List<ProductoDTO> listarActivos();

    List<ProductoDTO> listarPorCategoria(int idCategoria);
}
