package com.example.foodstore.mapper;

import com.example.foodstore.dto.*;
import com.example.foodstore.entity.*;

import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class MapperUtil {
    public static UserDTO toUserDTO(Usuario u) {
        if (u == null) return null;
        String role = (u.getRol() == Rol.ADMIN) ? "admin" : "cliente";
        String name = (u.getNombre() != null ? u.getNombre() : "").trim();
        if (u.getApellido() != null && !u.getApellido().isBlank()) {
            name = (name + " " + u.getApellido()).trim();
        }
        return new UserDTO(u.getId(), name, u.getMail(), role);
    }

    public static CategoryDTO toCategoryDTO(Categoria c) {
        if (c == null) return null;
        return new CategoryDTO(c.getId(), c.getNombre(), c.getDescripcion(), c.isActiva());
    }

    public static ProductDTO toProductDTO(Producto p) {
        if (p == null) return null;
        ProductDTO dto = new ProductDTO();
        dto.id = p.getId();
        dto.nombre = p.getNombre();
        dto.precio = p.getPrecio();
        dto.descripcion = p.getDescripcion();
        dto.imagen = p.getImagen();
        dto.activo = p.isActivo();
        dto.stock = p.getStock();
        if (p.getCategoria() != null) {
            dto.categoriaId = p.getCategoria().getId();
            dto.categoria = toCategoryDTO(p.getCategoria());
        }
        return dto;
    }

    public static String estadoToString(Estado e) {
        if (e == null) return "pendiente";
        return e.name().toLowerCase(Locale.ROOT);
    }

    public static Estado stringToEstado(String s) {
        if (s == null) return Estado.PENDIENTE;
        return switch (s.toLowerCase(Locale.ROOT)) {
            case "confirmado" -> Estado.CONFIRMADO;
            case "preparando" -> Estado.PREPARANDO;
            case "enviado" -> Estado.ENVIADO;
            case "entregado" -> Estado.ENTREGADO;
            case "cancelado" -> Estado.CANCELADO;
            case "terminado" -> Estado.TERMINADO;
            default -> Estado.PENDIENTE;
        };
    }

    public static OrderDTO toOrderDTO(Pedido p) {
        if (p == null) return null;
        OrderDTO dto = new OrderDTO();
        dto.id = p.getId();
        dto.fecha = p.getFecha();
        dto.estado = estadoToString(p.getEstado());
        dto.total = p.getTotal();
        if (p.getUsuario() != null) dto.clienteId = p.getUsuario().getId();
        if (p.getDetalles() != null) {
            dto.items = p.getDetalles().stream().map(d -> {
                OrderItemDTO i = new OrderItemDTO();
                if (d.getProducto() != null) {
                    i.productId = d.getProducto().getId();
                    i.nombre = d.getProducto().getNombre();
                    i.precio = d.getProducto().getPrecio();
                }
                i.cantidad = d.getCantidad();
                i.subtotal = d.getSubtotal();
                return i;
            }).collect(Collectors.toList());
        }
        return dto;
    }

    public static double calcularTotal(List<OrderItemDTO> items) {
        if (items == null) return 0.0;
        return items.stream().mapToDouble(i -> i.subtotal).sum();
    }
}
