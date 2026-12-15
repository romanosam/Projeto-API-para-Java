package com.example.demo.service;

import com.example.demo.dto.ProdutoDTO;
import com.example.demo.entity.Produto;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.ProdutoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProdutoServiceTest {

    @Mock
    private ProdutoRepository repository;

    @InjectMocks
    private ProdutoService service;

    @Test
    void criarSalvaOsDadosDoDtoSemEspacosNasPontas() {
        when(repository.save(any(Produto.class))).thenAnswer(invocacao -> invocacao.getArgument(0));

        service.criar(new ProdutoDTO("  Teclado  ", 3, new BigDecimal("120.50")));

        ArgumentCaptor<Produto> captor = ArgumentCaptor.forClass(Produto.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getNome()).isEqualTo("Teclado");
        assertThat(captor.getValue().getQuantidade()).isEqualTo(3);
        assertThat(captor.getValue().getPreco()).isEqualByComparingTo("120.50");
    }

    @Test
    void buscarPorIdLancaExcecaoQuandoNaoExiste() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.buscarPorId(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void atualizarAlteraOsCamposDoProdutoExistente() {
        Produto existente = Produto.builder()
                .id(1L).nome("Mouse").quantidade(1).preco(new BigDecimal("40.00")).build();
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(repository.save(any(Produto.class))).thenAnswer(invocacao -> invocacao.getArgument(0));

        Produto atualizado = service.atualizar(1L, new ProdutoDTO("Mouse Gamer", 5, new BigDecimal("99.90")));

        assertThat(atualizado.getId()).isEqualTo(1L);
        assertThat(atualizado.getNome()).isEqualTo("Mouse Gamer");
        assertThat(atualizado.getQuantidade()).isEqualTo(5);
        assertThat(atualizado.getPreco()).isEqualByComparingTo("99.90");
    }

    @Test
    void atualizarLancaExcecaoQuandoNaoExiste() {
        when(repository.findById(7L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.atualizar(7L, new ProdutoDTO("X", 1, BigDecimal.ONE)))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(repository, never()).save(any(Produto.class));
    }

    @Test
    void deletarRemoveQuandoExiste() {
        when(repository.existsById(2L)).thenReturn(true);

        service.deletar(2L);

        verify(repository).deleteById(2L);
    }

    @Test
    void deletarLancaExcecaoQuandoNaoExisteESemRemover() {
        when(repository.existsById(2L)).thenReturn(false);

        assertThatThrownBy(() -> service.deletar(2L))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(repository, never()).deleteById(any());
    }
}
