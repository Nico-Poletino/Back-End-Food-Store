package com.example.foodstore.dto;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class PedidoResponse {
    private Long id;
    private Long usuarioId;
    private String nombreCliente;
    private String emailCliente;
    private String estado;
    private double total;
    private LocalDateTime fecha;
    private String direccionEnvio;
    private String telefonoContacto;
    private String metodoPago;
    private List<ItemPedidoResponse> items;
    
    @Data
    public static class ItemPedidoResponse {
        private Long productoId;
        private String nombreProducto;
        private int cantidad;
        private double precioUnitario;
        private double subtotal;
    }
}
