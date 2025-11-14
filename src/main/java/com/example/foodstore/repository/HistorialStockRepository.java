package com.example.foodstore.repository;

import com.example.foodstore.entity.HistorialStock;
import com.example.foodstore.entity.Producto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HistorialStockRepository extends JpaRepository<HistorialStock, Long> {
    List<HistorialStock> findByProductoIdOrderByFechaMovimientoDesc(Long productoId);
    List<HistorialStock> findByPedidoId(Long pedidoId);
}
