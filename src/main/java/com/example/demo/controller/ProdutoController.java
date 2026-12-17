package com.example.demo.controller;

import com.example.demo.dto.ProdutoDTO;
import com.example.demo.dto.ProdutoResponse;
import com.example.demo.entity.Produto;
import com.example.demo.service.ProdutoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@Tag(name = "Produtos", description = "Cadastro e consulta de produtos")
@RequestMapping("/api/produtos")
public class ProdutoController {

    private final ProdutoService produtoService;

    public ProdutoController(ProdutoService produtoService) {
        this.produtoService = produtoService;
    }

    @Operation(summary = "Lista todos os produtos")
    @GetMapping
    public List<ProdutoResponse> listar() {
        return produtoService.listarTodos().stream()
                .map(ProdutoResponse::de)
                .toList();
    }

    @Operation(summary = "Busca um produto pelo id")
    @GetMapping("/{id}")
    public ProdutoResponse buscar(@PathVariable Long id) {
        return ProdutoResponse.de(produtoService.buscarPorId(id));
    }

    @Operation(summary = "Cadastra um produto")
    @PostMapping
    public ResponseEntity<ProdutoResponse> criar(@RequestBody @Valid ProdutoDTO dto) {
        Produto salvo = produtoService.criar(dto);
        URI local = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(salvo.getId())
                .toUri();
        return ResponseEntity.created(local).body(ProdutoResponse.de(salvo));
    }

    @Operation(summary = "Atualiza um produto")
    @PutMapping("/{id}")
    public ProdutoResponse atualizar(@PathVariable Long id, @RequestBody @Valid ProdutoDTO dto) {
        return ProdutoResponse.de(produtoService.atualizar(id, dto));
    }

    @Operation(summary = "Exclui um produto")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        produtoService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
