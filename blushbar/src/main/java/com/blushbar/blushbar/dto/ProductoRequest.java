package com.blushbar.blushbar.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record ProductoRequest(

        @NotBlank
        @Size(max = 100)
        String nombre,

        @NotBlank
        @Size(max = 100)
        String marca,

        @NotNull
        @DecimalMin("0.01")
        @Digits(integer = 17, fraction = 2)
        BigDecimal precio,

        @NotNull
        @PositiveOrZero
        Integer stock,

        @NotNull
        @Positive
        Long categoriaId


) {
}
