package com.example.foodstore.service;

import com.example.foodstore.dto.PedidoRequest;
import com.example.foodstore.dto.PedidoResponse;
import com.example.foodstore.entity.*;
import com.example.foodstore.exception.InsufficientStockException;
import com.example.foodstore.exception.ResourceNotFoundException;
import com.example.foodstore.repository.DetallePedidoRepository;
import com.example.foodstore.repository.PedidoRepository;
import com.example.foodstore.repository.ProductoRepository;
import com.example.foodstore.repository.UsuarioRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final UsuarioRepository usuarioRepository;
    private final ProductoRepository productoRepository;
    private final DetallePedidoRepository detallePedidoRepository;
    private final InventarioService inventarioService;
    private final ModelMapper modelMapper;

    @Transactional
    public PedidoResponse crearPedido(PedidoRequest pedidoRequest) {
        // Validar que el usuario existe
        Usuario usuario = usuarioRepository.findById(pedidoRequest.getUsuarioId())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));

        // Crear el pedido
        Pedido pedido = new Pedido();
        pedido.setUsuario(usuario);
        pedido.setFecha(LocalDateTime.now());
        pedido.setEstado("PENDIENTE");
        pedido.setNombreCliente(pedidoRequest.getNombreCliente());
        pedido.setEmailCliente(pedidoRequest.getEmailCliente());
        pedido.setDireccionEnvio(pedidoRequest.getDireccionEnvio());
        pedido.setTelefonoContacto(pedidoRequest.getTelefonoContacto());
        pedido.setMetodoPago(pedidoRequest.getMetodoPago());
        pedido.setNotas(pedidoRequest.getNotas());
        
        // Guardar el pedido para obtener el ID
        pedido = pedidoRepository.saveAndFlush(pedido);
        
        double total = 0;
        
        // Primero validar todo el stock
        for (PedidoRequest.ItemPedidoRequest itemRequest : pedidoRequest.getItems()) {
            Producto producto = productoRepository.findById(itemRequest.getProductoId())
                    .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado: " + itemRequest.getProductoId()));
            
            // Validar stock disponible
            if (producto.getStock() < itemRequest.getCantidad()) {
                throw new InsufficientStockException("Stock insuficiente para el producto: " + producto.getNombre());
            }
        }
        
        // Si llegamos aquí, hay suficiente stock para todos los productos
        try {
            // Procesar cada item del pedido
            for (PedidoRequest.ItemPedidoRequest itemRequest : pedidoRequest.getItems()) {
                // Usar findById con un nuevo EntityManager para evitar problemas de caché
                Producto producto = productoRepository.findById(itemRequest.getProductoId())
                        .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado: " + itemRequest.getProductoId()));
                
                // Calcular subtotal
                double subtotal = producto.getPrecio() * itemRequest.getCantidad();
                total += subtotal;
                
                // Crear detalle del pedido
                DetallePedido detalle = DetallePedido.builder()
                        .pedido(pedido)
                        .producto(producto)
                        .cantidad(itemRequest.getCantidad())
                        .precioUnitario(producto.getPrecio())
                        .subtotal(subtotal)
                        .build();
                
                detallePedidoRepository.saveAndFlush(detalle);
                
                // Actualizar stock usando el servicio de inventario
                inventarioService.actualizarStock(
                    producto.getId(),
                    itemRequest.getCantidad(),
                    HistorialStock.TipoMovimiento.SALIDA,
                    "Venta - Pedido #" + pedido.getId(),
                    pedido.getId()
                );
            }
            
            // Actualizar total del pedido
            pedido.setTotal(total);
            pedido = pedidoRepository.save(pedido);
            
            return mapToPedidoResponse(pedido);
            
        } catch (Exception e) {
            // En caso de error, hacer rollback de la transacción
            throw new RuntimeException("Error al procesar el pedido: " + e.getMessage(), e);
        }
    }
    
    public List<PedidoResponse> obtenerTodosLosPedidos() {
        return pedidoRepository.findAllByOrderByFechaDesc().stream()
                .map(this::mapToPedidoResponse)
                .collect(Collectors.toList());
    }
    
    public List<PedidoResponse> obtenerPedidosPorUsuario(Long usuarioId) {
        return pedidoRepository.findByUsuarioIdOrderByFechaDesc(usuarioId).stream()
                .map(this::mapToPedidoResponse)
                .collect(Collectors.toList());
    }
    
    public PedidoResponse obtenerPedidoPorId(Long pedidoId) {
        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido no encontrado"));
        return mapToPedidoResponse(pedido);
    }
    
    public PedidoResponse obtenerPedidoPorIdYUsuario(Long pedidoId, Long usuarioId) {
        Pedido pedido = pedidoRepository.findByIdAndUsuarioId(pedidoId, usuarioId);
        if (pedido == null) {
            throw new ResourceNotFoundException("Pedido no encontrado o no autorizado");
        }
        return mapToPedidoResponse(pedido);
    }
    
    @Transactional
    public void cancelarPedido(Long pedidoId, Long usuarioId) {
        Pedido pedido = pedidoRepository.findByIdAndUsuarioId(pedidoId, usuarioId);
        if (pedido == null) {
            throw new ResourceNotFoundException("Pedido no encontrado o no tienes permiso para cancelarlo");
        }
        
        // Solo se pueden cancelar pedidos en estado PENDIENTE o EN_PROCESO
        if (!pedido.getEstado().equals("PENDIENTE") && !pedido.getEstado().equals("EN_PROCESO")) {
            throw new IllegalStateException("Solo se pueden cancelar pedidos en estado PENDIENTE o EN_PROCESO");
        }
        
        // Cambiar estado a CANCELADO
        pedido.setEstado("CANCELADO");
        pedidoRepository.save(pedido);
        
        // Devolver el stock al inventario
        for (DetallePedido detalle : pedido.getDetalles()) {
            inventarioService.actualizarStock(
                detalle.getProducto().getId(),
                detalle.getCantidad(),
                HistorialStock.TipoMovimiento.ENTRADA,
                "Devolución por cancelación de pedido #" + pedido.getId(),
                pedido.getId()
            );
        }
    }
    
    @Transactional
    public void eliminarPedidoAdmin(Long pedidoId) {
        // Verificar si el pedido existe
        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido no encontrado con ID: " + pedidoId));
        
        // Verificar si el pedido ya ha sido cancelado o completado
        if (!pedido.getEstado().equals("CANCELADO") && !pedido.getEstado().equals("COMPLETADO")) {
            throw new IllegalStateException("Solo se pueden eliminar pedidos en estado CANCELADO o COMPLETADO");
        }
        
        // Eliminar los detalles del pedido primero para evitar problemas de restricción de clave foránea
        detallePedidoRepository.deleteByPedidoId(pedidoId);
        
        // Finalmente, eliminar el pedido
        pedidoRepository.delete(pedido);
    }
    
    private PedidoResponse mapToPedidoResponse(Pedido pedido) {
        PedidoResponse response = new PedidoResponse();
        
        // Mapear los campos básicos
        response.setId(pedido.getId());
        response.setEstado(pedido.getEstado());
        response.setTotal(pedido.getTotal());
        response.setFecha(pedido.getFecha());
        
        // Información del cliente - usando los getters que ahora mapean a las columnas correctas
        response.setNombreCliente(pedido.getNombreCliente());  // Mapea a columna NOMBRE
        response.setEmailCliente(pedido.getEmailCliente());    // Mapea a columna EMAIL
        response.setDireccionEnvio(pedido.getDireccionEnvio()); // Mapea a columna DIRECCION
        response.setTelefonoContacto(pedido.getTelefonoContacto()); // Mapea a columna TELEFONO
        response.setMetodoPago(pedido.getMetodoPago()); // Mapea a columna METODO_PAGO
        
        // Si el usuario existe, establecer el ID
        if (pedido.getUsuario() != null) {
            response.setUsuarioId(pedido.getUsuario().getId());
        }
        
        // Mapear los items del pedido
        List<PedidoResponse.ItemPedidoResponse> items = pedido.getDetalles().stream()
                .map(detalle -> {
                    PedidoResponse.ItemPedidoResponse itemResponse = new PedidoResponse.ItemPedidoResponse();
                    itemResponse.setProductoId(detalle.getProducto().getId());
                    itemResponse.setNombreProducto(detalle.getProducto().getNombre());
                    itemResponse.setCantidad(detalle.getCantidad());
                    itemResponse.setPrecioUnitario(detalle.getPrecioUnitario());
                    itemResponse.setSubtotal(detalle.getSubtotal());
                    return itemResponse;
                })
                .collect(Collectors.toList());
        
        response.setItems(items);
        
        // Log para depuración
        System.out.println("Mapeando pedido a respuesta: " + response);
        
        return response;
    }
}
