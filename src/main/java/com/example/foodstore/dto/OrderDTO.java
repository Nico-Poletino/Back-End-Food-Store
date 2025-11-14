package com.example.foodstore.dto;

import java.time.LocalDate;
import java.util.List;

public class OrderDTO {
    public Long id;
    public Long clienteId;
    public String estado;
    public double total;
    public LocalDate fecha;
    public List<OrderItemDTO> items;

    public OrderDTO() {}
}
