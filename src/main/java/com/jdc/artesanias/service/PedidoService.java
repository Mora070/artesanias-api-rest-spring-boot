package com.jdc.artesanias.service;

import com.jdc.artesanias.dto.PedidoDTO;
import com.jdc.artesanias.dto.PedidoDetalleDTO;
import com.jdc.artesanias.entity.PedidoEstado;

import java.util.List;

public interface PedidoService {

    List<PedidoDTO> listar();

    PedidoDTO buscarPorId(int idPedido);

    PedidoDTO crear(PedidoDTO dto);

    PedidoDTO actualizar(int idPedido, PedidoDTO dto);

    void eliminar(int idPedido);

    // --------- Operaciones de negocio del pedido ---------

    // Cambiar estado (PENDIENTE, PAGADO, ANULADO, ENTREGADO)
    PedidoDTO cambiarEstado(int idPedido, PedidoEstado nuevoEstado);

    // Forzar recálculo de totales a partir de sus detalles
    PedidoDTO recalcularTotales(int idPedido);

    // Manejo de detalles desde el servicio de Pedido (cómodo para el front)
    PedidoDTO agregarDetalle(int idPedido, PedidoDetalleDTO detalleDTO);

    PedidoDTO actualizarDetalle(int idPedido, int idDetalle, PedidoDetalleDTO detalleDTO);

    PedidoDTO eliminarDetalle(int idPedido, int idDetalle);
}
