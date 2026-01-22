package com.jdc.artesanias.service;

import com.jdc.artesanias.dto.PedidoDetalleDTO;
import java.util.List;

public interface PedidoDetalleService {

    List<PedidoDetalleDTO> listarPorPedido(int idPedido);

    PedidoDetalleDTO buscarPorId(int idDetalle);

    PedidoDetalleDTO crear(int idPedido, PedidoDetalleDTO dto);

    PedidoDetalleDTO actualizar(int idDetalle, PedidoDetalleDTO dto);

    void eliminar(int idDetalle);
}
