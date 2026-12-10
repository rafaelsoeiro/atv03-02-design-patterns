package br.edu.ifma.locadora.aplicacao;

import br.edu.ifma.locadora.dominio.Locacao;
import java.util.List;
import java.util.Optional;

public interface RepositorioDeLocacao {
    List<Locacao> listarLocacoes();
    Optional<Locacao> buscarLocacao(long id);
    Locacao salvarLocacao(Locacao locacao);
    Optional<Locacao> inserirItem(long locacaoId, Locacao.Item item);
}
