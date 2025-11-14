package com.example.foodstore.repository;

import com.example.foodstore.entity.DetallePedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface DetallePedidoRepository extends JpaRepository<DetallePedido, Long> {
    
    @Modifying
    @Transactional
    @Query("DELETE FROM DetallePedido d WHERE d.pedido.id = :pedidoId")
    void deleteByPedidoId(@Param("pedidoId") Long pedidoId);
}
