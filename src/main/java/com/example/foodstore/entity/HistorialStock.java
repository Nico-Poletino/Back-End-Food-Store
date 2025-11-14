package com.example.foodstore.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "historial_stock")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HistorialStock {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "producto_id", nullable = false)
    private Producto producto;
    
    @Column(name = "cantidad_anterior", nullable = false)
    private int cantidadAnterior;
    
    @Column(name = "cantidad_nueva", nullable = false)
    private int cantidadNueva;
    
    @Column(nullable = false)
    private int diferencia;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_movimiento", nullable = false)
    private TipoMovimiento tipoMovimiento;
    
    @Column(length = 500)
    private String motivo;
    
    @Column(name = "fecha_movimiento", nullable = false)
    private LocalDateTime fechaMovimiento;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pedido_id")
    private Pedido pedido;
    
    public enum TipoMovimiento {
        ENTRADA,
        SALIDA,
        AJUSTE
    }
}
