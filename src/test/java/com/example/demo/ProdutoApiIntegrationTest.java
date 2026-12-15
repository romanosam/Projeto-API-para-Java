package com.example.demo;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Sobe a aplicação inteira com o banco H2 em memória e percorre o ciclo completo do CRUD.
 */
@SpringBootTest
@AutoConfigureMockMvc
class ProdutoApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("Fluxo completo: criar, buscar, atualizar e remover um produto")
    void cicloCompletoDoCrud() throws Exception {
        String resposta = mockMvc.perform(post("/api/produtos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome": "Monitor", "quantidade": 3, "preco": 899.00}
                                """))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        JsonNode criado = objectMapper.readTree(resposta);
        long id = criado.get("id").asLong();

        mockMvc.perform(get("/api/produtos/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Monitor"));

        mockMvc.perform(put("/api/produtos/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome": "Monitor 27\\"", "quantidade": 5, "preco": 1099.00}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantidade").value(5));

        mockMvc.perform(delete("/api/produtos/{id}", id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/produtos/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("A documentação OpenAPI fica disponível em /v3/api-docs")
    void documentacaoOpenApi() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("API de Produtos"))
                .andExpect(jsonPath("$.paths['/api/produtos']").exists());
    }
}
