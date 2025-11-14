package com.example.foodstore.dto;

public class UserDTO {
    public Long id;
    public String name;
    public String email;
    public String role; // 'admin' | 'cliente'

    public UserDTO() {}

    public UserDTO(Long id, String name, String email, String role) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.role = role;
    }
}
