package br.edu.ifma.locadora.aplicacao;

import br.edu.ifma.locadora.aplicacao.OperacoesLocadora.NovoItem;
import br.edu.ifma.locadora.dominio.Cliente;
import br.edu.ifma.locadora.dominio.Jogo;
import br.edu.ifma.locadora.dominio.JogoPlataforma;
import br.edu.ifma.locadora.dominio.Locacao;
import br.edu.ifma.locadora.dominio.Plataforma;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class ServicoLocadoraTest {
    private final RepositorioDeJogo jogos = mock(RepositorioDeJogo.class);
    private final RepositorioDeCliente clientes = mock(RepositorioDeCliente.class);
    private final RepositorioDeLocacao locacoes = mock(RepositorioDeLocacao.class);
    private final ServicoLocadora servico = new ServicoLocadora(jogos, clientes, locacoes);

    @Test
    void usaPrecosDeCadaJogoParaMesmaPlataforma() {
        var pc = new Plataforma(1L, "PC");
        when(jogos.buscarJogo(10L)).thenReturn(Optional.of(new Jogo(10L, "Hades",
                List.of(new JogoPlataforma(pc, new BigDecimal("6.50"))))));
        when(jogos.buscarJogo(11L)).thenReturn(Optional.of(new Jogo(11L, "Stardew Valley",
                List.of(new JogoPlataforma(pc, new BigDecimal("4.00"))))));
        when(clientes.buscarCliente(5L)).thenReturn(Optional.of(new Cliente(5L, "Ana", "ana@example.com", "98912345678")));
        when(locacoes.salvarLocacao(any(Locacao.class))).thenAnswer(chamada -> chamada.getArgument(0));

        Locacao locacao = servico.criarLocacao(5L, List.of(
                new NovoItem(10L, " pc ", 2, 1),
                new NovoItem(11L, "PC", 3, 2)));

        assertThat(locacao.itens()).extracting(Locacao.Item::plataforma).containsExactly("PC", "PC");
        assertThat(locacao.itens()).extracting(Locacao.Item::precoDiaria)
                .containsExactly(new BigDecimal("6.50"), new BigDecimal("4.00"));
        assertThat(locacao.total()).isEqualByComparingTo("37.00");
    }

    @Test
    void rejeitaPlataformasDuplicadasAntesDePersistirOJogo() {
        var pc = new JogoPlataforma(new Plataforma(null, "PC"), new BigDecimal("6.50"));
        var pcDuplicado = new JogoPlataforma(new Plataforma(null, " pc "), new BigDecimal("4.00"));

        assertThatThrownBy(() -> servico.cadastrarJogo("Hades", List.of(pc, pcDuplicado)))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("sem duplicatas");
        verifyNoInteractions(jogos);
    }
}
