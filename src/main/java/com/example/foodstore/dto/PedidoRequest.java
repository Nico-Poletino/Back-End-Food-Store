package com.example.foodstore.dto;

import lombok.Data;
import java.util.List;

@Data
public class PedidoRequest {
    private Long usuarioId;
    private String nombreCliente;
    private String emailCliente;
    private List<ItemPedidoRequest> items;
    private String direccionEnvio;
    private String telefonoContacto;
    private String notas;
    private String metodoPago;
    
    @Data
    public static class ItemPedidoRequest {
        private Long productoId;
        private int cantidad;
    }
}
