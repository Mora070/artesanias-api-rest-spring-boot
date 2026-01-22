package com.jdc.artesanias.repository;

import com.jdc.artesanias.entity.PedidoDetalleEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PedidoDetalleRepository extends JpaRepository<PedidoDetalleEntity, Integer> {
    List<PedidoDetalleEntity> findByPedido_IdPedido(Integer idPedido);
}
