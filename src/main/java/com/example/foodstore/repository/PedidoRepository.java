package com.example.foodstore.repository;

import com.example.foodstore.entity.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    List<Pedido> findByUsuarioIdOrderByFechaDesc(Long usuarioId);
    
    // Método para buscar un pedido por ID y usuario
    // (útil para asegurar que un usuario solo vea sus propios pedidos)
    Pedido findByIdAndUsuarioId(Long id, Long usuarioId);
    
    // Método para obtener todos los pedidos ordenados por fecha descendente
    List<Pedido> findAllByOrderByFechaDesc();
}
