package com.example.foodstore.dto;

public class ProductDTO {
    public Long id;
    public String nombre;
    public String descripcion;
    public double precio;
    public String imagen;
    public boolean activo;
    public int stock;
    public Long categoriaId;
    public CategoryDTO categoria;

    public ProductDTO() {}
}
