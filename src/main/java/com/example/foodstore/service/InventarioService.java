package com.example.foodstore.service;

import com.example.foodstore.dto.StockHistoryDTO;
import com.example.foodstore.entity.*;
import com.example.foodstore.exception.InsufficientStockException;
import com.example.foodstore.exception.ResourceNotFoundException;
import com.example.foodstore.repository.HistorialStockRepository;
import com.example.foodstore.repository.ProductoRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InventarioService {

    private final ProductoRepository productoRepository;
    private final HistorialStockRepository historialStockRepository;
    private final ModelMapper modelMapper;

    @Transactional
    public void actualizarStock(Long productoId, int cantidad, 
                              HistorialStock.TipoMovimiento tipoMovimiento, 
                              String motivo, Long pedidoId) {
        
        System.out.println("=== ACTUALIZANDO STOCK ===");
        System.out.println("Producto ID: " + productoId);
        System.out.println("Cantidad: " + cantidad);
        System.out.println("Tipo de movimiento: " + tipoMovimiento);
        
        Producto producto = productoRepository.findById(productoId)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado"));
        
        int stockAnterior = producto.getStock();
        int nuevoStock = stockAnterior + (tipoMovimiento == HistorialStock.TipoMovimiento.SALIDA ? -cantidad : cantidad);
        
        System.out.println("Stock anterior: " + stockAnterior);
        System.out.println("Nuevo stock calculado: " + nuevoStock);
        
        if (nuevoStock < 0) {
            throw new InsufficientStockException("No hay suficiente stock disponible");
        }
        
        // Usar el método ajustarStock para actualizar el stock de manera atómica
        int cantidadAjuste = nuevoStock - stockAnterior;
        int updated = (cantidadAjuste == 0) ? 1 : 
                     (cantidadAjuste > 0) ? 
                         productoRepository.ajustarStock(productoId, cantidadAjuste) :
                         productoRepository.ajustarStock(productoId, cantidadAjuste);
        
        System.out.println("Filas actualizadas: " + updated);
        
        // Obtener el producto actualizado para verificar
        Producto productoActualizado = productoRepository.findById(productoId)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado después de actualizar"));
        System.out.println("Stock después de actualizar: " + productoActualizado.getStock());
        
        // Actualizar la referencia del producto
        producto = productoActualizado;
        
        // Registrar en el historial
        HistorialStock historial = HistorialStock.builder()
                .producto(producto)
                .cantidadAnterior(stockAnterior)
                .cantidadNueva(nuevoStock)
                .diferencia(Math.abs(cantidad))
                .tipoMovimiento(tipoMovimiento)
                .motivo(motivo)
                .fechaMovimiento(LocalDateTime.now())
                .pedido(pedidoId != null ? Pedido.builder().id(pedidoId).build() : null)
                .build();
                
        historial = historialStockRepository.save(historial);
        System.out.println("Historial guardado con ID: " + historial.getId());
        
        // Verificar el stock después de guardar
        Producto productoVerificado = productoRepository.findById(productoId).orElse(null);
        System.out.println("Stock verificado después de guardar: " + 
                         (productoVerificado != null ? productoVerificado.getStock() : "Producto no encontrado"));
        
        // Notificar si el stock está bajo (menos de 5 unidades)
        if (nuevoStock < 5) {
            notificarStockBajo(producto, nuevoStock);
        }
        
        System.out.println("=== FIN ACTUALIZACIÓN STOCK ===");
    }
    
    public List<StockHistoryDTO> obtenerHistorialPorProducto(Long productoId) {
        return historialStockRepository.findByProductoIdOrderByFechaMovimientoDesc(productoId).stream()
                .map(this::mapToStockHistoryDTO)
                .collect(Collectors.toList());
    }
    
    public List<StockHistoryDTO> obtenerHistorialPorPedido(Long pedidoId) {
        return historialStockRepository.findByPedidoId(pedidoId).stream()
                .map(this::mapToStockHistoryDTO)
                .collect(Collectors.toList());
    }
    
    private StockHistoryDTO mapToStockHistoryDTO(HistorialStock historial) {
        StockHistoryDTO dto = modelMapper.map(historial, StockHistoryDTO.class);
        dto.setProductoId(historial.getProducto().getId());
        dto.setNombreProducto(historial.getProducto().getNombre());
        dto.setTipoMovimiento(historial.getTipoMovimiento().name());
        if (historial.getPedido() != null) {
            dto.setPedidoId(historial.getPedido().getId());
        }
        return dto;
    }
    
    private void notificarStockBajo(Producto producto, int stockActual) {
        // Aquí podrías implementar notificaciones por correo, websocket, etc.
        System.out.println("¡ALERTA! Stock bajo para el producto: " + producto.getNombre() + 
                          ". Stock actual: " + stockActual);
    }
}
