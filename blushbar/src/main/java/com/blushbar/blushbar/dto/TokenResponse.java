package com.blushbar.blushbar.dto;

public record TokenResponse(
        String accessToken,
        String tokenType,
        long expiresIn
) {
}
