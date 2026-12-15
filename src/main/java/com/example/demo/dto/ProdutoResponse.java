package com.example.demo.dto;

import com.example.demo.entity.Produto;

import java.math.BigDecimal;

/**
 * Representação de um produto devolvida pela API.
 * Mantém a entidade JPA fora do contrato público: o formato do JSON
 * não muda se o modelo de dados mudar.
 */
public record ProdutoResponse(Long id, String nome, Integer quantidade, BigDecimal preco) {

    public static ProdutoResponse de(Produto produto) {
        return new ProdutoResponse(
                produto.getId(),
                produto.getNome(),
                produto.getQuantidade(),
                produto.getPreco());
    }
}
