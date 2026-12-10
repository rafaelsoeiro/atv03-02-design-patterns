package br.edu.ifma.locadora.adaptador.web;

import br.edu.ifma.locadora.aplicacao.OperacoesLocadora;
import br.edu.ifma.locadora.aplicacao.OperacoesLocadora.NovoItem;
import br.edu.ifma.locadora.dominio.Cliente;
import br.edu.ifma.locadora.dominio.Jogo;
import br.edu.ifma.locadora.dominio.JogoPlataforma;
import br.edu.ifma.locadora.dominio.Locacao;
import br.edu.ifma.locadora.dominio.Plataforma;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@CrossOrigin(originPatterns = {"http://localhost:[*]", "http://127.0.0.1:[*]"})
public class LocadoraController {
    private final OperacoesLocadora locadora;

    public LocadoraController(OperacoesLocadora locadora) {
        this.locadora = locadora;
    }

    @GetMapping("/jogos")
    public List<RespostaJogo> listarJogos() {
        return locadora.listarJogos().stream().map(RespostaJogo::de).toList();
    }

    @PostMapping("/jogos")
    @ResponseStatus(HttpStatus.CREATED)
    public RespostaJogo cadastrarJogo(@RequestBody CadastroJogo cadastro) {
        List<JogoPlataforma> plataformas = cadastro.plataformas() == null ? null
                : cadastro.plataformas().stream()
                        .map(oferta -> oferta == null ? null : new JogoPlataforma(
                                new Plataforma(null, oferta.nome()), oferta.precoDiaria()))
                        .toList();
        return RespostaJogo.de(locadora.cadastrarJogo(cadastro.titulo(), plataformas));
    }

    @GetMapping("/clientes")
    public List<Cliente> listarClientes() {
        return locadora.listarClientes();
    }

    @PostMapping("/clientes")
    @ResponseStatus(HttpStatus.CREATED)
    public Cliente cadastrarCliente(@RequestBody CadastroCliente cadastro) {
        return locadora.cadastrarCliente(cadastro.nome(), cadastro.email(), cadastro.telefone(), cadastro.senha());
    }

    @GetMapping("/locacoes")
    public List<RespostaLocacao> listarLocacoes() {
        return locadora.listarLocacoes().stream().map(RespostaLocacao::de).toList();
    }

    @GetMapping("/locacoes/{id}")
    public RespostaLocacao buscarLocacao(@PathVariable long id) {
        return RespostaLocacao.de(locadora.buscarLocacao(id));
    }

    @GetMapping("/locacoes/{id}/total")
    public RespostaTotal calcularCustoTotal(@PathVariable long id) {
        return new RespostaTotal(locadora.calcularCustoTotal(id));
    }

    @PostMapping("/locacoes")
    @ResponseStatus(HttpStatus.CREATED)
    public RespostaLocacao criarLocacao(@RequestBody CadastroLocacao cadastro) {
        return RespostaLocacao.de(locadora.criarLocacao(cadastro.clienteId(), cadastro.itens()));
    }

    @PostMapping("/locacoes/{id}/itens")
    @ResponseStatus(HttpStatus.CREATED)
    public RespostaLocacao adicionarItem(@PathVariable long id, @RequestBody NovoItem item) {
        return RespostaLocacao.de(locadora.adicionarItem(id, item));
    }

    public record CadastroJogo(String titulo, List<CadastroPlataforma> plataformas) {
    }

    public record CadastroPlataforma(String nome, BigDecimal precoDiaria) {
    }

    public record RespostaJogo(Long id, String titulo, List<RespostaPlataforma> plataformas) {
        static RespostaJogo de(Jogo jogo) {
            return new RespostaJogo(jogo.id(), jogo.titulo(), jogo.plataformas().stream()
                    .map(oferta -> new RespostaPlataforma(oferta.plataforma().id(), oferta.plataforma().nome(),
                            oferta.precoDiaria()))
                    .toList());
        }
    }

    public record RespostaPlataforma(Long id, String nome, BigDecimal precoDiaria) {
    }

    public record CadastroCliente(String nome, String email, String telefone, String senha) {
    }

    public record CadastroLocacao(Long clienteId, List<NovoItem> itens) {
    }

    public record RespostaLocacao(Long id, Long clienteId, String clienteNome, LocalDate data,
                                  List<RespostaItem> itens, BigDecimal total) {
        static RespostaLocacao de(Locacao locacao) {
            return new RespostaLocacao(locacao.id(), locacao.clienteId(), locacao.clienteNome(), locacao.data(),
                    locacao.itens().stream().map(RespostaItem::de).toList(), locacao.total());
        }
    }

    public record RespostaTotal(BigDecimal total) {
    }

    public record RespostaItem(Long jogoId, String jogoTitulo, String plataforma, BigDecimal precoDiaria,
                               int dias, int quantidade, BigDecimal subtotal) {
        static RespostaItem de(Locacao.Item item) {
            return new RespostaItem(item.jogoId(), item.jogoTitulo(), item.plataforma(), item.precoDiaria(),
                    item.dias(), item.quantidade(), item.subtotal());
        }
    }
}
