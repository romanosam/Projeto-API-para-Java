package com.example.demo.controller;

import com.example.demo.entity.Produto;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.service.ProdutoService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Testa a camada web isoladamente: o serviço é simulado com Mockito.
 */
@WebMvcTest(ProdutoController.class)
class ProdutoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProdutoService service;

    private static final String JSON_VALIDO = """
            {"nome": "Teclado", "quantidade": 10, "preco": 249.90}
            """;

    private Produto teclado(Long id) {
        return Produto.builder().id(id).nome("Teclado").quantidade(10).preco(new BigDecimal("249.90")).build();
    }

    @Test
    @DisplayName("GET /api/produtos devolve a lista de produtos")
    void listar() throws Exception {
        when(service.listarTodos()).thenReturn(List.of(teclado(1L), teclado(2L)));

        mockMvc.perform(get("/api/produtos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].nome").value("Teclado"));
    }

    @Test
    @DisplayName("GET /api/produtos/{id} devolve o produto")
    void buscar() throws Exception {
        when(service.buscarPorId(1L)).thenReturn(teclado(1L));

        mockMvc.perform(get("/api/produtos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.preco").value(249.90));
    }

    @Test
    @DisplayName("GET /api/produtos/{id} devolve 404 com corpo de erro padronizado")
    void buscarInexistente() throws Exception {
        when(service.buscarPorId(99L)).thenThrow(new ResourceNotFoundException("Produto não encontrado com id 99"));

        mockMvc.perform(get("/api/produtos/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.mensagem").value("Produto não encontrado com id 99"))
                .andExpect(jsonPath("$.caminho").value("/api/produtos/99"));
    }

    @Test
    @DisplayName("GET /api/produtos/{id} com id não numérico devolve 400")
    void buscarIdInvalido() throws Exception {
        mockMvc.perform(get("/api/produtos/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Valor inválido para o parâmetro 'id': abc"));
    }

    @Test
    @DisplayName("POST /api/produtos cria o produto e devolve 201 com Location")
    void criar() throws Exception {
        when(service.salvar(any(Produto.class))).thenReturn(teclado(1L));

        mockMvc.perform(post("/api/produtos").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/produtos/1")))
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    @DisplayName("POST /api/produtos com dados inválidos devolve 400 e os erros por campo")
    void criarInvalido() throws Exception {
        String json = """
                {"nome": "", "quantidade": -1}
                """;

        mockMvc.perform(post("/api/produtos").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Dados inválidos"))
                .andExpect(jsonPath("$.campos.nome").exists())
                .andExpect(jsonPath("$.campos.quantidade").value("A quantidade não pode ser negativa"))
                .andExpect(jsonPath("$.campos.preco").value("O preço é obrigatório"));

        verify(service, never()).salvar(any());
    }

    @Test
    @DisplayName("POST /api/produtos com JSON malformado devolve 400")
    void criarJsonMalformado() throws Exception {
        mockMvc.perform(post("/api/produtos").contentType(MediaType.APPLICATION_JSON).content("{nome:"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Corpo da requisição ausente ou com JSON inválido"));
    }

    @Test
    @DisplayName("PUT /api/produtos/{id} atualiza o produto")
    void atualizar() throws Exception {
        when(service.atualizar(eq(1L), any(Produto.class))).thenReturn(teclado(1L));

        mockMvc.perform(put("/api/produtos/1").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Teclado"));
    }

    @Test
    @DisplayName("PUT /api/produtos/{id} para id inexistente devolve 404")
    void atualizarInexistente() throws Exception {
        when(service.atualizar(eq(99L), any(Produto.class)))
                .thenThrow(new ResourceNotFoundException("Produto não encontrado com id 99"));

        mockMvc.perform(put("/api/produtos/99").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("DELETE /api/produtos/{id} devolve 204")
    void deletar() throws Exception {
        mockMvc.perform(delete("/api/produtos/1"))
                .andExpect(status().isNoContent());

        verify(service).deletar(1L);
    }

    @Test
    @DisplayName("DELETE /api/produtos/{id} para id inexistente devolve 404")
    void deletarInexistente() throws Exception {
        doThrow(new ResourceNotFoundException("Produto não encontrado com id 99")).when(service).deletar(99L);

        mockMvc.perform(delete("/api/produtos/99"))
                .andExpect(status().isNotFound());
    }
}
