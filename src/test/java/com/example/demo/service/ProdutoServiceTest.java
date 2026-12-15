package com.example.demo.service;

import com.example.demo.entity.Produto;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.ProdutoRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProdutoServiceTest {

    @Mock
    private ProdutoRepository repository;

    @InjectMocks
    private ProdutoService service;

    private Produto produto(Long id, String nome) {
        return Produto.builder().id(id).nome(nome).quantidade(5).preco(new BigDecimal("10.00")).build();
    }

    @Test
    @DisplayName("listarTodos devolve os produtos do repositório")
    void listarTodos() {
        when(repository.findAll()).thenReturn(List.of(produto(1L, "Caneta"), produto(2L, "Lápis")));

        assertThat(service.listarTodos()).extracting(Produto::getNome).containsExactly("Caneta", "Lápis");
    }

    @Test
    @DisplayName("buscarPorId devolve o produto quando ele existe")
    void buscarPorIdExistente() {
        when(repository.findById(1L)).thenReturn(Optional.of(produto(1L, "Caneta")));

        assertThat(service.buscarPorId(1L).getNome()).isEqualTo("Caneta");
    }

    @Test
    @DisplayName("buscarPorId lança ResourceNotFoundException quando o produto não existe")
    void buscarPorIdInexistente() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.buscarPorId(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    @DisplayName("buscarPorId rejeita id nulo")
    void buscarPorIdNulo() {
        assertThatThrownBy(() -> service.buscarPorId(null)).isInstanceOf(IllegalArgumentException.class);
        verifyNoInteractions(repository);
    }

    @Test
    @DisplayName("salvar persiste o produto")
    void salvar() {
        Produto novo = produto(null, "Caderno");
        when(repository.save(novo)).thenReturn(produto(3L, "Caderno"));

        assertThat(service.salvar(novo).getId()).isEqualTo(3L);
    }

    @Test
    @DisplayName("atualizar copia os novos dados para o produto existente")
    void atualizar() {
        Produto existente = produto(1L, "Caneta");
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(repository.save(any(Produto.class))).thenAnswer(inv -> inv.getArgument(0));

        Produto dados = Produto.builder().nome("Caneta azul").quantidade(8).preco(new BigDecimal("3.50")).build();
        Produto atualizado = service.atualizar(1L, dados);

        assertThat(atualizado.getId()).isEqualTo(1L);
        assertThat(atualizado.getNome()).isEqualTo("Caneta azul");
        assertThat(atualizado.getQuantidade()).isEqualTo(8);
        assertThat(atualizado.getPreco()).isEqualByComparingTo("3.50");
    }

    @Test
    @DisplayName("atualizar lança ResourceNotFoundException para id inexistente")
    void atualizarInexistente() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.atualizar(99L, produto(null, "X")))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("deletar remove o produto existente")
    void deletar() {
        Produto existente = produto(1L, "Caneta");
        when(repository.findById(1L)).thenReturn(Optional.of(existente));

        service.deletar(1L);

        verify(repository).delete(existente);
    }

    @Test
    @DisplayName("deletar lança ResourceNotFoundException para id inexistente")
    void deletarInexistente() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.deletar(99L)).isInstanceOf(ResourceNotFoundException.class);
        verify(repository, never()).delete(any());
    }
}
