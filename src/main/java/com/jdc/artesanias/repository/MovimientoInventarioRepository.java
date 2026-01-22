package com.jdc.artesanias.repository;

import com.jdc.artesanias.entity.MovimientoInventarioEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MovimientoInventarioRepository extends JpaRepository<MovimientoInventarioEntity, Integer> {
    List<MovimientoInventarioEntity> findByProducto_IdProducto(Integer idProducto);
}
