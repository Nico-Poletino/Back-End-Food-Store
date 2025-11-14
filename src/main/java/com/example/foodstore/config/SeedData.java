package com.example.foodstore.config;

import com.example.foodstore.entity.*;
import com.example.foodstore.repository.*;
import com.example.foodstore.service.Sha256Util;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Configuration
public class SeedData {
    @Bean
    CommandLineRunner loadData(UsuarioRepository usuarioRepo,
                               CategoriaRepository categoriaRepo,
                               ProductoRepository productoRepo,
                               PedidoRepository pedidoRepo) {
        return args -> {
            // Asegurar categorías base
            if (categoriaRepo.count() == 0) {
                categoriaRepo.save(Categoria.builder().nombre("Pizzas").build());
                categoriaRepo.save(Categoria.builder().nombre("Hamburguesas").build());
                categoriaRepo.save(Categoria.builder().nombre("Bebidas").build());
            }

            // Sembrar productos si no hay
            if (productoRepo.count() == 0) {
                List<Categoria> cats = categoriaRepo.findAll();
                // En caso de que falten, crear hasta 3
                while (cats.size() < 3) {
                    categoriaRepo.save(Categoria.builder().nombre("Categoria " + (cats.size()+1)).build());
                    cats = categoriaRepo.findAll();
                }
                Categoria c1 = cats.get(0);
                Categoria c2 = cats.get(1);
                Categoria c3 = cats.get(2);

                productoRepo.save(Producto.builder().nombre("Pizza Muzarella").precio(10.0).categoria(c1).build());
                productoRepo.save(Producto.builder().nombre("Pizza Napolitana").precio(12.5).categoria(c1).build());
                productoRepo.save(Producto.builder().nombre("Pizza Fugazzeta").precio(13.0).categoria(c1).build());
                productoRepo.save(Producto.builder().nombre("Hamburguesa Clásica").precio(8.0).categoria(c2).build());
                productoRepo.save(Producto.builder().nombre("Hamburguesa Doble").precio(11.0).categoria(c2).build());
                productoRepo.save(Producto.builder().nombre("Hamburguesa Veggie").precio(9.5).categoria(c2).build());
                productoRepo.save(Producto.builder().nombre("Gaseosa 500ml").precio(2.5).categoria(c3).build());
                productoRepo.save(Producto.builder().nombre("Agua Mineral 500ml").precio(2.0).categoria(c3).build());
            }

            if (usuarioRepo.count() == 0) {
                Usuario admin = Usuario.builder()
                        .nombre("Admin")
                        .mail("admin@foodstore.com")
                        .contrasena(Sha256Util.hash("admin123"))
                        .rol(Rol.ADMIN)
                        .build();
                Usuario juan = Usuario.builder()
                        .nombre("Juan Perez")
                        .mail("juan@example.com")
                        .contrasena(Sha256Util.hash("cliente123"))
                        .rol(Rol.USUARIO)
                        .build();
                usuarioRepo.save(admin);
                usuarioRepo.save(juan);
            }

            if (pedidoRepo.count() == 0 && productoRepo.count() > 0) {
                Usuario cliente = usuarioRepo.findByMail("juan@example.com").orElse(null);
                if (cliente != null) {
                    List<Producto> productos = productoRepo.findAll();
                    Producto p1 = productos.get(0);
                    Producto p2 = productos.get(Math.min(1, productos.size()-1));

                    Pedido pedido = new Pedido();
                    pedido.setUsuario(cliente);
                    pedido.setFecha(LocalDate.now());
                    pedido.setEstado(Estado.CONFIRMADO);

                    List<DetallePedido> detalles = new ArrayList<>();

                    DetallePedido d1 = new DetallePedido();
                    d1.setPedido(pedido);
                    d1.setProducto(p1);
                    d1.setCantidad(2);
                    d1.setSubtotal(p1.getPrecio() * 2);
                    detalles.add(d1);

                    DetallePedido d2 = new DetallePedido();
                    d2.setPedido(pedido);
                    d2.setProducto(p2);
                    d2.setCantidad(1);
                    d2.setSubtotal(p2.getPrecio());
                    detalles.add(d2);

                    pedido.setDetalles(detalles);
                    double total = detalles.stream().mapToDouble(DetallePedido::getSubtotal).sum();
                    pedido.setTotal(total);

                    pedidoRepo.save(pedido);
                }
            }
        };
    }
}
