package br.edu.ifma.locadora.aplicacao;

import br.edu.ifma.locadora.dominio.Cliente;
import br.edu.ifma.locadora.dominio.Jogo;
import br.edu.ifma.locadora.dominio.JogoPlataforma;
import br.edu.ifma.locadora.dominio.Locacao;
import java.math.BigDecimal;
import java.util.List;

public interface OperacoesLocadora {
    List<Jogo> listarJogos();
    Jogo cadastrarJogo(String titulo, List<JogoPlataforma> plataformas);
    List<Cliente> listarClientes();
    Cliente cadastrarCliente(String nome, String email, String telefone, String senha);
    List<Locacao> listarLocacoes();
    Locacao buscarLocacao(long id);
    BigDecimal calcularCustoTotal(long id);
    Locacao criarLocacao(Long clienteId, List<NovoItem> itens);
    Locacao adicionarItem(long locacaoId, NovoItem item);

    record NovoItem(Long jogoId, String plataforma, int dias, int quantidade) {
    }
}
