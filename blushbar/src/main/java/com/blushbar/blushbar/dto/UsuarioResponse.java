package com.blushbar.blushbar.dto;

public record UsuarioResponse(
        Long id,
        String nombre,
        String email,
        String rol
) {
}
