package com.blushbar.blushbar.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;


@Entity
@Table(name = "detalle_pedido")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DetallePedido {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "pedido_id")
    private Pedido pedido;

    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "producto_id")
    private Producto producto;

    @Column(nullable = false)
    private Integer cantidad;

    @Column(nullable = false,precision = 19,scale=2)
    private BigDecimal precioUnitario;

    public DetallePedido(Pedido pedido, Producto producto, Integer cantidad) {
        if (pedido == null || producto == null) {
            throw new IllegalArgumentException("El pedido y producto son obligatorios");
        }
        if (cantidad == null || cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a cero");
        }

        this.precioUnitario = producto.getPrecio();

        if (precioUnitario == null || precioUnitario.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El precio unitario no puede ser negativo");
        }

        this.pedido = pedido;
        this.producto = producto;
        this.cantidad = cantidad;
    }

    public BigDecimal calcularImporte(){
        return precioUnitario.multiply(BigDecimal.valueOf(cantidad));
    }
}

