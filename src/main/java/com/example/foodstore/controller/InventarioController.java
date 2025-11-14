package com.example.foodstore.controller;

import com.example.foodstore.dto.StockHistoryDTO;
import com.example.foodstore.service.InventarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventario")
@RequiredArgsConstructor
public class InventarioController {

    private final InventarioService inventarioService;

    @GetMapping("/historial/producto/{productoId}")
    public ResponseEntity<List<StockHistoryDTO>> obtenerHistorialPorProducto(@PathVariable Long productoId) {
        return ResponseEntity.ok(inventarioService.obtenerHistorialPorProducto(productoId));
    }

    @GetMapping("/historial/pedido/{pedidoId}")
    public ResponseEntity<List<StockHistoryDTO>> obtenerHistorialPorPedido(@PathVariable Long pedidoId) {
        return ResponseEntity.ok(inventarioService.obtenerHistorialPorPedido(pedidoId));
    }

    @PostMapping("/ajustar")
    public ResponseEntity<Void> ajustarStock(
            @RequestParam Long productoId,
            @RequestParam int cantidad,
            @RequestParam(required = false) String motivo) {
        
        inventarioService.actualizarStock(
            productoId,
            cantidad,
            cantidad > 0 ? 
                com.example.foodstore.entity.HistorialStock.TipoMovimiento.ENTRADA : 
                com.example.foodstore.entity.HistorialStock.TipoMovimiento.SALIDA,
            motivo != null ? motivo : "Ajuste manual de inventario",
            null
        );
        
        return ResponseEntity.ok().build();
    }
}
