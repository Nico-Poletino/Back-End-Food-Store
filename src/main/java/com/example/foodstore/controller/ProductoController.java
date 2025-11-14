package com.example.foodstore.controller;

import com.example.foodstore.dto.ProductDTO;
import com.example.foodstore.dto.StockHistoryDTO;
import com.example.foodstore.entity.Categoria;
import com.example.foodstore.entity.Producto;
import com.example.foodstore.mapper.MapperUtil;
import com.example.foodstore.repository.CategoriaRepository;
import com.example.foodstore.repository.ProductoRepository;
import com.example.foodstore.service.InventarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping({"/api/productos", "/api/products"})
@RequiredArgsConstructor
public class ProductoController {
    
    private final ProductoRepository repo;
    private final CategoriaRepository categoriaRepo;
    private final InventarioService inventarioService;

    @GetMapping
    public List<ProductDTO> list(@RequestParam(required = false) Long categoriaId,
                                 @RequestParam(required = false) String search,
                                 @RequestParam(required = false) Double minPrice,
                                 @RequestParam(required = false) Double maxPrice,
                                 @RequestParam(required = false) Boolean activo) {
        return repo.findAll().stream()
                .filter(p -> categoriaId == null || (p.getCategoria()!=null && categoriaId.equals(p.getCategoria().getId())))
                .filter(p -> search == null || p.getNombre().toLowerCase().contains(search.toLowerCase()))
                .filter(p -> minPrice == null || p.getPrecio() >= minPrice)
                .filter(p -> maxPrice == null || p.getPrecio() <= maxPrice)
                .map(MapperUtil::toProductDTO)
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductDTO> get(@PathVariable Long id) {
        return repo.findById(id).map(p -> ResponseEntity.ok(MapperUtil.toProductDTO(p)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<ProductDTO> create(@RequestBody ProductDTO dto) {
        Categoria categoria = null;
        if (dto.categoriaId != null) {
            categoria = categoriaRepo.findById(dto.categoriaId).orElse(null);
        }
        
        // Validar que el stock no sea negativo
        if (dto.stock < 0) {
            throw new IllegalArgumentException("El stock no puede ser negativo");
        }
        
        Producto toSave = Producto.builder()
                .nombre(dto.nombre)
                .precio(dto.precio)
                .descripcion(dto.descripcion)
                .imagen(dto.imagen)
                .activo(dto.activo)
                .stock(dto.stock)
                .categoria(categoria)
                .build();
                
        Producto saved = repo.save(toSave);
        
        // Registrar entrada inicial de inventario si el stock es mayor a 0
        if (saved.getStock() > 0) {
            inventarioService.actualizarStock(
                saved.getId(),
                saved.getStock(),
                com.example.foodstore.entity.HistorialStock.TipoMovimiento.ENTRADA,
                "Stock inicial",
                null
            );
        }
        
        return ResponseEntity.status(201).body(MapperUtil.toProductDTO(saved));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductDTO> update(@PathVariable Long id, @RequestBody ProductDTO dto) {
        return repo.findById(id).map(db -> {
            int stockAnterior = db.getStock();
            
            // Validar que el stock no sea negativo
            if (dto.stock < 0) {
                throw new IllegalArgumentException("El stock no puede ser negativo");
            }
            
            // Actualizar datos básicos
            db.setNombre(dto.nombre);
            db.setPrecio(dto.precio);
            db.setDescripcion(dto.descripcion);
            db.setImagen(dto.imagen);
            db.setActivo(dto.activo);
            
            // Manejar categoría
            if (dto.categoriaId != null) {
                Categoria c = categoriaRepo.findById(dto.categoriaId).orElse(null);
                db.setCategoria(c);
            } else {
                db.setCategoria(null);
            }
            
            // Guardar cambios
            Producto saved = repo.save(db);
            
            // Si el stock cambió, registrar el movimiento
            if (stockAnterior != dto.stock) {
                int diferencia = dto.stock - stockAnterior;
                inventarioService.actualizarStock(
                    saved.getId(),
                    Math.abs(diferencia),
                    diferencia > 0 ? 
                        com.example.foodstore.entity.HistorialStock.TipoMovimiento.ENTRADA : 
                        com.example.foodstore.entity.HistorialStock.TipoMovimiento.SALIDA,
                    "Ajuste manual de inventario",
                    null
                );
            }
            
            return ResponseEntity.ok(MapperUtil.toProductDTO(saved));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        return repo.findById(id).map(producto -> {
            // Verificar si hay stock antes de eliminar
            if (producto.getStock() > 0) {
                throw new IllegalStateException("No se puede eliminar un producto con stock disponible");
            }
            
            repo.delete(producto);
            return ResponseEntity.noContent().<Void>build();
        }).orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/{id}/historial")
    public ResponseEntity<List<StockHistoryDTO>> obtenerHistorialProducto(@PathVariable Long id) {
        if (!repo.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(inventarioService.obtenerHistorialPorProducto(id));
    }
    
    @PostMapping("/{id}/ajustar-stock")
    public ResponseEntity<Void> ajustarStock(
            @PathVariable Long id,
            @RequestParam int cantidad,
            @RequestParam(required = false) String motivo) {
        
        if (!repo.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        
        inventarioService.actualizarStock(
            id,
            cantidad,
            cantidad > 0 ? 
                com.example.foodstore.entity.HistorialStock.TipoMovimiento.ENTRADA : 
                com.example.foodstore.entity.HistorialStock.TipoMovimiento.SALIDA,
            motivo != null ? motivo : "Ajuste manual de inventario",
            null
        );
        
        return ResponseEntity.ok().build();
    }
}

