package com.example.demo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Teste de ponta a ponta: sobe a aplicação inteira com o H2 em memória
 * e percorre o ciclo completo de um produto (criar, ler, atualizar, listar e excluir).
 */
@SpringBootTest
@AutoConfigureMockMvc
class ProdutoApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void cicloCompletoDeUmProduto() throws Exception {
        MvcResult criado = mockMvc.perform(post("/api/produtos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Webcam\",\"quantidade\":7,\"preco\":150.00}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nome").value("Webcam"))
                .andReturn();

        Matcher encontrado = Pattern.compile("\"id\":(\\d+)").matcher(criado.getResponse().getContentAsString());
        assertThat(encontrado.find()).isTrue();
        String id = encontrado.group(1);

        mockMvc.perform(get("/api/produtos/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantidade").value(7));

        mockMvc.perform(put("/api/produtos/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Webcam Full HD\",\"quantidade\":9,\"preco\":199.90}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Webcam Full HD"))
                .andExpect(jsonPath("$.preco").value(199.90));

        mockMvc.perform(get("/api/produtos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == " + id + ")].nome").value("Webcam Full HD"));

        mockMvc.perform(delete("/api/produtos/" + id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/produtos/" + id))
                .andExpect(status().isNotFound());
    }

    @Test
    void atualizarProdutoInexistenteDevolve404() throws Exception {
        mockMvc.perform(put("/api/produtos/999999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"X\",\"quantidade\":1,\"preco\":1.00}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void corsPermiteAOrigemConfigurada() throws Exception {
        mockMvc.perform(options("/api/produtos")
                        .header("Origin", "http://localhost:5500")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5500"));
    }

    @Test
    void corsNaoLiberaOrigemDesconhecida() throws Exception {
        mockMvc.perform(options("/api/produtos")
                        .header("Origin", "https://site-desconhecido.example")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isForbidden());
    }

    @Test
    void healthCheckEstaNoAr() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void documentacaoOpenApiEstaPublicada() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("API de Produtos"))
                .andExpect(jsonPath("$.paths['/api/produtos']").exists())
                .andExpect(jsonPath("$.paths['/api/produtos/{id}']").exists());

        mockMvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk());
    }
}
