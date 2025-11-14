package com.example.foodstore.dto;

public class CategoryDTO {
    public Long id;
    public String nombre;
    public String descripcion;
    public boolean activa;

    public CategoryDTO() {}
    public CategoryDTO(Long id, String nombre, String descripcion, boolean activa) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.activa = activa;
    }
}
