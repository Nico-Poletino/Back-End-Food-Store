package com.example.foodstore.controller;

import com.example.foodstore.entity.Rol;
import com.example.foodstore.entity.Usuario;
import com.example.foodstore.repository.UsuarioRepository;
import com.example.foodstore.entity.Categoria;
import com.example.foodstore.entity.Producto;
import com.example.foodstore.repository.CategoriaRepository;
import com.example.foodstore.repository.ProductoRepository;
import com.example.foodstore.repository.PedidoRepository;
import com.example.foodstore.repository.DetallePedidoRepository;
import com.example.foodstore.entity.Pedido;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;
import java.util.List;
import java.util.Arrays;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final UsuarioRepository usuarioRepository;
    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;
    private final PedidoRepository pedidoRepository;
    private final DetallePedidoRepository detallePedidoRepository;

    public AdminController(UsuarioRepository usuarioRepository, CategoriaRepository categoriaRepository, ProductoRepository productoRepository, PedidoRepository pedidoRepository, DetallePedidoRepository detallePedidoRepository) {
        this.usuarioRepository = usuarioRepository;
        this.categoriaRepository = categoriaRepository;
        this.productoRepository = productoRepository;
        this.pedidoRepository = pedidoRepository;
        this.detallePedidoRepository = detallePedidoRepository;
    }

    @PostMapping("/promote")
    public ResponseEntity<?> promote(@RequestParam String email) {
        Optional<Usuario> opt = usuarioRepository.findByMail(email);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        Usuario u = opt.get();
        u.setRol(Rol.ADMIN);
        usuarioRepository.save(u);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/seed")
    public ResponseEntity<?> seed() {
        if (categoriaRepository.count() == 0) {
            categoriaRepository.save(Categoria.builder().nombre("Pizzas").descripcion("Variedad de pizzas artesanales").activa(true).build());
            categoriaRepository.save(Categoria.builder().nombre("Hamburguesas").descripcion("Hamburguesas caseras").activa(true).build());
            categoriaRepository.save(Categoria.builder().nombre("Bebidas").descripcion("Bebidas frías y calientes").activa(true).build());
        }
        if (productoRepository.count() == 0) {
            List<Categoria> cats = categoriaRepository.findAll();
            if (cats.size() >= 3) {
                Categoria c1 = cats.get(0);
                Categoria c2 = cats.get(1);
                Categoria c3 = cats.get(2);
                productoRepository.save(Producto.builder().nombre("Pizza Muzarella").descripcion("Clásica con queso muzarella").imagen("https://picsum.photos/seed/muzarella/600/400").precio(10.0).stock(20).activo(true).categoria(c1).build());
                productoRepository.save(Producto.builder().nombre("Pizza Napolitana").descripcion("Tomate y ajo con muzarella").imagen("https://picsum.photos/seed/napolitana/600/400").precio(12.5).stock(18).activo(true).categoria(c1).build());
                productoRepository.save(Producto.builder().nombre("Pizza Fugazzeta").descripcion("Cebolla y queso").imagen("https://picsum.photos/seed/fugazzeta/600/400").precio(13.0).stock(15).activo(true).categoria(c1).build());
                productoRepository.save(Producto.builder().nombre("Hamburguesa Clásica").descripcion("Simple con lechuga y tomate").imagen("https://picsum.photos/seed/burger1/600/400").precio(8.0).stock(25).activo(true).categoria(c2).build());
                productoRepository.save(Producto.builder().nombre("Hamburguesa Doble").descripcion("Doble carne y queso").imagen("https://picsum.photos/seed/burger2/600/400").precio(11.0).stock(20).activo(true).categoria(c2).build());
                productoRepository.save(Producto.builder().nombre("Hamburguesa Veggie").descripcion("Vegetales grillados y queso").imagen("https://picsum.photos/seed/burger3/600/400").precio(9.5).stock(22).activo(true).categoria(c2).build());
                productoRepository.save(Producto.builder().nombre("Gaseosa 500ml").descripcion("Bebida cola 500ml").imagen("https://picsum.photos/seed/drink1/600/400").precio(2.5).stock(50).activo(true).categoria(c3).build());
                productoRepository.save(Producto.builder().nombre("Agua Mineral 500ml").descripcion("Agua sin gas 500ml").imagen("https://picsum.photos/seed/water1/600/400").precio(2.0).stock(60).activo(true).categoria(c3).build());
            }
        }
        return ResponseEntity.ok().build();
    }

    @PostMapping("/delete-users")
    public ResponseEntity<?> deleteUsers(@RequestParam("names") String namesCsv) {
        List<String> names = Arrays.stream(namesCsv.split(","))
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .toList();
        if (names.isEmpty()) return ResponseEntity.badRequest().build();

        var users = usuarioRepository.findByNombreIn(names);
        for (Usuario u : users) {
            List<Pedido> pedidos = pedidoRepository.findByUsuario_Id(u.getId());
            for (Pedido p : pedidos) {
                if (p.getDetalles() != null && !p.getDetalles().isEmpty()) {
                    detallePedidoRepository.deleteAll(p.getDetalles());
                }
            }
            pedidoRepository.deleteAll(pedidos);
        }
        usuarioRepository.deleteAll(users);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/delete-all-products")
    public ResponseEntity<?> deleteAllProducts() {
        // Primero eliminar detalles de pedidos para evitar restricciones FK
        detallePedidoRepository.deleteAll();
        // Luego eliminar productos
        productoRepository.deleteAll();
        return ResponseEntity.ok().build();
    }

    @PostMapping("/delete-all-categories")
    public ResponseEntity<?> deleteAllCategories() {
        // Para eliminar categorías, primero eliminar productos que las referencian
        productoRepository.deleteAll();
        categoriaRepository.deleteAll();
        return ResponseEntity.ok().build();
    }

    @PostMapping("/delete-all-orders")
    public ResponseEntity<?> deleteAllOrders() {
        // Eliminar detalles y pedidos
        detallePedidoRepository.deleteAll();
        pedidoRepository.deleteAll();
        return ResponseEntity.ok().build();
    }
}
