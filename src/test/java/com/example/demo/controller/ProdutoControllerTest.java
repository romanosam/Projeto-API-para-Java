package com.example.demo.controller;

import com.example.demo.dto.ProdutoDTO;
import com.example.demo.entity.Produto;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.service.ProdutoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProdutoController.class)
class ProdutoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProdutoService service;

    private static Produto produto(long id, String nome, int quantidade, String preco) {
        return Produto.builder().id(id).nome(nome).quantidade(quantidade).preco(new BigDecimal(preco)).build();
    }

    @Test
    void listarDevolveOsProdutosEmJson() throws Exception {
        when(service.listarTodos()).thenReturn(List.of(
                produto(1, "Teclado", 3, "120.50"),
                produto(2, "Mouse", 10, "40.00")));

        mockMvc.perform(get("/api/produtos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].nome").value("Teclado"))
                .andExpect(jsonPath("$[1].id").value(2));
    }

    @Test
    void buscarDevolve404QuandoNaoExiste() throws Exception {
        when(service.buscarPorId(99L)).thenThrow(new ResourceNotFoundException("Produto não encontrado com id 99"));

        mockMvc.perform(get("/api/produtos/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Produto não encontrado com id 99"));
    }

    @Test
    void buscarComIdNaoNumericoDevolve400() throws Exception {
        mockMvc.perform(get("/api/produtos/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void criarDevolve201ComLocationEOProdutoCriado() throws Exception {
        when(service.criar(any(ProdutoDTO.class))).thenReturn(produto(5, "Monitor", 2, "800.00"));

        mockMvc.perform(post("/api/produtos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Monitor\",\"quantidade\":2,\"preco\":800.00}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", org.hamcrest.Matchers.endsWith("/api/produtos/5")))
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.nome").value("Monitor"));
    }

    @Test
    void criarComDadosInvalidosDevolve400ComOsErrosPorCampo() throws Exception {
        mockMvc.perform(post("/api/produtos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"  \",\"quantidade\":-1,\"preco\":-5}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.nome").value("O nome é obrigatório"))
                .andExpect(jsonPath("$.erros.quantidade").value("A quantidade não pode ser negativa"))
                .andExpect(jsonPath("$.erros.preco").value("O preço não pode ser negativo"));
    }

    @Test
    void criarComJsonMalFormadoDevolve400() throws Exception {
        mockMvc.perform(post("/api/produtos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{nome: sem aspas"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Requisição inválida"));
    }

    @Test
    void atualizarDevolveOProdutoAtualizado() throws Exception {
        when(service.atualizar(eq(1L), any(ProdutoDTO.class))).thenReturn(produto(1, "Mouse Gamer", 4, "99.90"));

        mockMvc.perform(put("/api/produtos/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Mouse Gamer\",\"quantidade\":4,\"preco\":99.90}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Mouse Gamer"))
                .andExpect(jsonPath("$.quantidade").value(4));
    }

    @Test
    void deletarDevolve204() throws Exception {
        mockMvc.perform(delete("/api/produtos/3"))
                .andExpect(status().isNoContent());

        verify(service).deletar(3L);
    }
}
