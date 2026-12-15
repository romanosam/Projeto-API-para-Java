package com.example.demo.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.Map;

@Schema(description = "Formato padrão das respostas de erro da API")
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record ErroResponse(
        @Schema(example = "2026-12-15T10:30:00") LocalDateTime timestamp,
        @Schema(example = "404") int status,
        @Schema(example = "Not Found") String erro,
        @Schema(example = "Produto não encontrado com id 99") String mensagem,
        @Schema(example = "/api/produtos/99") String caminho,
        @Schema(description = "Erros de validação por campo") Map<String, String> campos
) {
}
