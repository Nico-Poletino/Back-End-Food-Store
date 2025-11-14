package com.example.foodstore.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StockHistoryDTO {
    private Long id;
    private Long productoId;
    private String nombreProducto;
    private int cantidadAnterior;
    private int cantidadNueva;
    private int diferencia;
    private String tipoMovimiento; // ENTRADA, SALIDA, AJUSTE
    private String motivo;
    private LocalDateTime fechaMovimiento;
    private Long pedidoId; // Opcional, para rastrear pedidos
}
