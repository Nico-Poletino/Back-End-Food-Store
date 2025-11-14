package com.example.foodstore.controller;

import com.example.foodstore.dto.PedidoRequest;
import com.example.foodstore.dto.PedidoResponse;
import com.example.foodstore.service.PedidoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/pedidos")
@RequiredArgsConstructor
public class PedidoController {

    private final PedidoService pedidoService;

    @PostMapping
    public ResponseEntity<PedidoResponse> crearPedido(
            @Valid @RequestBody PedidoRequest pedidoRequest) {
        PedidoResponse pedidoCreado = pedidoService.crearPedido(pedidoRequest);
        
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(pedidoCreado.getId())
                .toUri();
                
        return ResponseEntity.created(location).body(pedidoCreado);
    }

    @GetMapping
    public ResponseEntity<List<PedidoResponse>> obtenerTodosLosPedidos() {
        List<PedidoResponse> pedidos = pedidoService.obtenerTodosLosPedidos();
        return ResponseEntity.ok(pedidos);
    }
    
    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<List<PedidoResponse>> obtenerPedidosPorUsuario(
            @PathVariable Long usuarioId) {
        List<PedidoResponse> pedidos = pedidoService.obtenerPedidosPorUsuario(usuarioId);
        return ResponseEntity.ok(pedidos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PedidoResponse> obtenerPedido(
            @PathVariable Long id,
            @RequestParam(required = false) Long usuarioId) {
        
        PedidoResponse pedido;
        if (usuarioId != null) {
            // Solo permite ver el pedido si pertenece al usuario
            pedido = pedidoService.obtenerPedidoPorIdYUsuario(id, usuarioId);
        } else {
            // Si no se proporciona usuarioId, asumimos que es un admin
            pedido = pedidoService.obtenerPedidoPorId(id);
        }
        
        return ResponseEntity.ok(pedido);
    }
    
    @DeleteMapping("/{id}/cancelar")
    public ResponseEntity<Void> cancelarPedido(
            @PathVariable Long id,
            @RequestParam Long usuarioId) {
        
        pedidoService.cancelarPedido(id, usuarioId);
        return ResponseEntity.noContent().build();
    }
    
    @DeleteMapping("/admin/{id}")
    public ResponseEntity<Void> eliminarPedidoAdmin(@PathVariable Long id) {
        pedidoService.eliminarPedidoAdmin(id);
        return ResponseEntity.noContent().build();
    }
}
