package com.example.foodstore.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "pedidos")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class Pedido {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "fecha")
    private LocalDateTime fecha;

    @Column(name = "estado")
    private String estado;

    @Column(name = "total")
    private double total;

    @Column(name = "DIRECCION")
    private String direccionEnvio;

    @Column(name = "TELEFONO")
    private String telefonoContacto;

    @Column(name = "NOTAS", columnDefinition = "TEXT")
    private String notas;

    @Column(name = "NOMBRE")
    private String nombreCliente;

    @Column(name = "EMAIL")
    private String emailCliente;

    @Column(name = "METODO_PAGO")
    private String metodoPago;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<DetallePedido> detalles = new ArrayList<>();
    
    public enum Estado {
        PENDIENTE,
        EN_PROCESO,
        EN_CAMINO,
        ENTREGADO,
        CANCELADO
    }
}
