package com.blushbar.blushbar.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(
        name = "proveedores",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_proveedores_nit",
                columnNames = "nit"
        )
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Proveedor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String nombre;

    @Column(nullable = false, length = 20)
    private String nit;

    @Column(length = 20)
    private String telefono;

    @Column(length = 254)
    private String email;

    public Proveedor(String nombre, String nit, String telefono, String email) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del proveedor es obligatorio");
        }
        if (nit == null || nit.isBlank()) {
            throw new IllegalArgumentException("El NIT del proveedor es obligatorio");
        }

        this.nombre = nombre;
        this.nit = nit;
        this.telefono = telefono;
        this.email = email;
    }
}
