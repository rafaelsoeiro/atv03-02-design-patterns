package br.edu.ifma.locadora.adaptador.persistencia;

import br.edu.ifma.locadora.aplicacao.RepositorioDeCliente;
import br.edu.ifma.locadora.aplicacao.RepositorioDeJogo;
import br.edu.ifma.locadora.aplicacao.RepositorioDeLocacao;
import br.edu.ifma.locadora.dominio.Cliente;
import br.edu.ifma.locadora.dominio.Jogo;
import br.edu.ifma.locadora.dominio.Locacao;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional(readOnly = true)
public class AdaptadorJpa implements RepositorioDeJogo, RepositorioDeCliente, RepositorioDeLocacao {
    private final EntityManager entityManager;

    public AdaptadorJpa(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public List<Jogo> listarJogos() {
        return entityManager.createQuery("from JogoEntidade j order by j.id", JogoEntidade.class)
                .getResultList().stream().map(JogoEntidade::paraDominio).toList();
    }

    @Override
    public Optional<Jogo> buscarJogo(long id) {
        return Optional.ofNullable(entityManager.find(JogoEntidade.class, id)).map(JogoEntidade::paraDominio);
    }

    @Override
    @Transactional
    public Jogo salvarJogo(Jogo jogo) {
        var plataformasPorNome = new HashMap<String, PlataformaEntidade>();
        // Mantém a mesma ordem de aquisição de bloqueios em cadastros concorrentes.
        jogo.plataformas().stream().map(oferta -> oferta.plataforma().nome())
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .forEach(nome -> plataformasPorNome.put(nome, obterPlataforma(nome)));

        var entidade = new JogoEntidade(jogo.titulo());
        jogo.plataformas().forEach(oferta -> entidade.adicionarOferta(
                plataformasPorNome.get(oferta.plataforma().nome()), oferta.precoDiaria()));
        entityManager.persist(entidade);
        return entidade.paraDominio();
    }

    private PlataformaEntidade obterPlataforma(String nome) {
        entityManager.createNativeQuery("""
                insert into plataformas (nome) values (:nome)
                on conflict (lower(nome)) do nothing
                """).setParameter("nome", nome).executeUpdate();

        return entityManager.createQuery("""
                from PlataformaEntidade p where lower(p.nome) = lower(:nome)
                """, PlataformaEntidade.class).setParameter("nome", nome).getSingleResult();
    }

    @Override
    public List<Cliente> listarClientes() {
        return entityManager.createQuery("from ClienteEntidade c order by c.id", ClienteEntidade.class)
                .getResultList().stream().map(ClienteEntidade::paraDominio).toList();
    }

    @Override
    public Optional<Cliente> buscarCliente(long id) {
        return Optional.ofNullable(entityManager.find(ClienteEntidade.class, id)).map(ClienteEntidade::paraDominio);
    }

    @Override
    @Transactional
    public Cliente salvarCliente(Cliente cliente, String senhaHash) {
        var entidade = new ClienteEntidade(cliente, senhaHash);
        entityManager.persist(entidade);
        return entidade.paraDominio();
    }

    @Override
    public List<Locacao> listarLocacoes() {
        return entityManager.createQuery("from LocacaoEntidade l order by l.id desc", LocacaoEntidade.class)
                .getResultList().stream().map(LocacaoEntidade::paraDominio).toList();
    }

    @Override
    public Optional<Locacao> buscarLocacao(long id) {
        return Optional.ofNullable(entityManager.find(LocacaoEntidade.class, id)).map(LocacaoEntidade::paraDominio);
    }

    @Override
    @Transactional
    public Locacao salvarLocacao(Locacao locacao) {
        var entidade = new LocacaoEntidade(locacao);
        entityManager.persist(entidade);
        return entidade.paraDominio();
    }

    @Override
    @Transactional
    public Optional<Locacao> inserirItem(long locacaoId, Locacao.Item item) {
        var entidade = entityManager.find(LocacaoEntidade.class, locacaoId, LockModeType.PESSIMISTIC_WRITE);
        if (entidade == null) {
            return Optional.empty();
        }
        entidade.adicionar(item);
        return Optional.of(entidade.paraDominio());
    }
}
