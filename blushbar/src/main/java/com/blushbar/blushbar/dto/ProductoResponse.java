package com.blushbar.blushbar.dto;

import java.math.BigDecimal;

public record ProductoResponse (
        Long id,
        String nombre,
        String marca,
        BigDecimal precio,
        int stock,
        Long idCategoria,
        String nombreCategoria
){
}
