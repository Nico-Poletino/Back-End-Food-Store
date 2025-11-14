package com.example.foodstore.repository;

import com.example.foodstore.entity.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface ProductoRepository extends JpaRepository<Producto, Long> {
    
    @Modifying
    @Transactional
    @Query("UPDATE Producto p SET p.stock = :nuevoStock WHERE p.id = :productoId")
    int actualizarStock(@Param("productoId") Long productoId, @Param("nuevoStock") int nuevoStock);
    
    @Modifying
    @Transactional
    @Query("UPDATE Producto p SET p.stock = p.stock + :cantidad WHERE p.id = :productoId")
    int ajustarStock(@Param("productoId") Long productoId, @Param("cantidad") int cantidad);
}
