package br.edu.ifma.locadora.aplicacao;

import br.edu.ifma.locadora.dominio.Cliente;
import br.edu.ifma.locadora.dominio.Jogo;
import br.edu.ifma.locadora.dominio.JogoPlataforma;
import br.edu.ifma.locadora.dominio.Locacao;
import java.math.BigDecimal;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.HexFormat;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.util.List;

public final class ServicoLocadora implements OperacoesLocadora {
    private static final int ITERACOES = 600_000;
    private static final SecureRandom ALEATORIO = new SecureRandom();
    private final RepositorioDeJogo jogos;
    private final RepositorioDeCliente clientes;
    private final RepositorioDeLocacao locacoes;

    public ServicoLocadora(RepositorioDeJogo jogos, RepositorioDeCliente clientes, RepositorioDeLocacao locacoes) {
        this.jogos = jogos;
        this.clientes = clientes;
        this.locacoes = locacoes;
    }

    @Override
    public List<Jogo> listarJogos() {
        return jogos.listarJogos();
    }

    @Override
    public Jogo cadastrarJogo(String titulo, List<JogoPlataforma> plataformas) {
        return jogos.salvarJogo(new Jogo(null, titulo, plataformas));
    }

    @Override
    public List<Cliente> listarClientes() {
        return clientes.listarClientes();
    }

    @Override
    public Cliente cadastrarCliente(String nome, String email, String telefone, String senha) {
        var cliente = new Cliente(null, nome, email, telefone);
        if (senha == null || senha.isBlank() || senha.length() > 160) {
            throw new IllegalArgumentException("Informe uma senha com até 160 caracteres.");
        }
        return clientes.salvarCliente(cliente, calcularHash(senha));
    }

    @Override
    public List<Locacao> listarLocacoes() {
        return locacoes.listarLocacoes();
    }

    @Override
    public Locacao buscarLocacao(long id) {
        return locacoes.buscarLocacao(id).orElseThrow(ServicoLocadora::locacaoNaoEncontrada);
    }

    @Override
    public BigDecimal calcularCustoTotal(long id) {
        return buscarLocacao(id).total();
    }

    @Override
    public Locacao criarLocacao(Long clienteId, List<NovoItem> itens) {
        if (clienteId == null || clienteId < 1) {
            throw new IllegalArgumentException("Informe o cliente.");
        }
        Cliente cliente = clientes.buscarCliente(clienteId)
                .orElseThrow(() -> new RecursoNaoEncontrado("Cliente não encontrado."));
        List<Locacao.Item> itensDaLocacao = itens == null
                ? List.of() : itens.stream().map(this::montarItem).toList();
        LocalDate data = LocalDate.now(ZoneId.of("America/Fortaleza"));
        return locacoes.salvarLocacao(new Locacao(null, cliente.id(), cliente.nome(), data, itensDaLocacao));
    }

    @Override
    public Locacao adicionarItem(long locacaoId, NovoItem item) {
        return locacoes.inserirItem(locacaoId, montarItem(item))
                .orElseThrow(ServicoLocadora::locacaoNaoEncontrada);
    }

    private Locacao.Item montarItem(NovoItem item) {
        if (item == null || item.jogoId() == null || item.jogoId() < 1) {
            throw new IllegalArgumentException("Informe o jogo.");
        }
        Jogo jogo = jogos.buscarJogo(item.jogoId())
                .orElseThrow(() -> new RecursoNaoEncontrado("Jogo não encontrado."));
        JogoPlataforma oferta = jogo.plataforma(item.plataforma());
        return new Locacao.Item(jogo.id(), jogo.titulo(), oferta.plataforma().nome(), oferta.precoDiaria(),
                item.dias(), item.quantidade());
    }

    private static String calcularHash(String senha) {
        byte[] sal = new byte[16];
        ALEATORIO.nextBytes(sal);
        var especificacao = new PBEKeySpec(senha.toCharArray(), sal, ITERACOES, 256);
        try {
            byte[] hash = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(especificacao).getEncoded();
            var hex = HexFormat.of();
            return ITERACOES + ":" + hex.formatHex(sal) + ":" + hex.formatHex(hash);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Não foi possível proteger a senha.", e);
        } finally {
            especificacao.clearPassword();
        }
    }

    private static RecursoNaoEncontrado locacaoNaoEncontrada() {
        return new RecursoNaoEncontrado("Locação não encontrada.");
    }
}
