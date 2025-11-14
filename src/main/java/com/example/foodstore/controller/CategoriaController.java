package com.example.foodstore.controller;

import com.example.foodstore.entity.Categoria;
import com.example.foodstore.repository.CategoriaRepository;
import com.example.foodstore.dto.CategoryDTO;
import com.example.foodstore.mapper.MapperUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping({"/api/categorias","/api/categories"})
public class CategoriaController {
    private final CategoriaRepository repo;

    public CategoriaController(CategoriaRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public List<CategoryDTO> list() {
        return repo.findAll().stream().map(MapperUtil::toCategoryDTO).collect(Collectors.toList());
    }

    @PostMapping
    public ResponseEntity<CategoryDTO> create(@RequestBody CategoryDTO dto) {
        Categoria toSave = Categoria.builder()
                .nombre(dto.nombre)
                .descripcion(dto.descripcion)
                .activa(dto.activa)
                .build();
        Categoria saved = repo.save(toSave);
        return ResponseEntity.status(201).body(MapperUtil.toCategoryDTO(saved));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoryDTO> get(@PathVariable Long id) {
        return repo.findById(id)
                .map(cat -> ResponseEntity.ok(MapperUtil.toCategoryDTO(cat)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<CategoryDTO> update(@PathVariable Long id, @RequestBody CategoryDTO dto) {
        return repo.findById(id).map(db -> {
            db.setNombre(dto.nombre);
            db.setDescripcion(dto.descripcion);
            db.setActiva(dto.activa);
            Categoria saved = repo.save(db);
            return ResponseEntity.ok(MapperUtil.toCategoryDTO(saved));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!repo.existsById(id)) return ResponseEntity.notFound().build();
        repo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}

