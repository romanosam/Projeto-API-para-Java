package com.example.demo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record ProdutoDTO(
        @NotBlank String nome,
        @NotNull Integer quantidade,
        @NotNull BigDecimal preco
) {
}