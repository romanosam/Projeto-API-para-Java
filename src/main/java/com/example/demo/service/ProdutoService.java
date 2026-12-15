package com.example.demo.service;

import com.example.demo.dto.ProdutoDTO;
import com.example.demo.entity.Produto;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.ProdutoRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProdutoService {

    private final ProdutoRepository produtoRepository;

    public ProdutoService(ProdutoRepository produtoRepository) {
        this.produtoRepository = produtoRepository;
    }

    public List<Produto> listarTodos() {
        return produtoRepository.findAll();
    }

    public Produto buscarPorId(Long id) {
        return produtoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produto não encontrado com id " + id));
    }

    public Produto criar(ProdutoDTO dto) {
        Produto produto = new Produto();
        copiarDados(dto, produto);
        return produtoRepository.save(produto);
    }

    public Produto atualizar(Long id, ProdutoDTO dto) {
        Produto existente = buscarPorId(id);
        copiarDados(dto, existente);
        return produtoRepository.save(existente);
    }

    public void deletar(Long id) {
        if (!produtoRepository.existsById(id)) {
            throw new ResourceNotFoundException("Produto não encontrado com id " + id);
        }
        produtoRepository.deleteById(id);
    }

    private void copiarDados(ProdutoDTO origem, Produto destino) {
        destino.setNome(origem.nome().trim());
        destino.setQuantidade(origem.quantidade());
        destino.setPreco(origem.preco());
    }
}
