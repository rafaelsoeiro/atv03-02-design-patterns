import { StrictMode, useEffect, useState } from 'react';
import { createRoot } from 'react-dom/client';
import Consoles from './Consoles.jsx';
import Relatorios from './Relatorios.jsx';
import './style.css';

const moeda = new Intl.NumberFormat('pt-BR', {
  style: 'currency',
  currency: 'BRL',
});

const paginas = {
  catalogo: 'Catálogo',
  clientes: 'Clientes',
  locacoes: 'Locações',
  consoles: 'Consoles',
  relatorios: 'Relatórios',
};

function paginaAtual() {
  const destino = window.location.hash.slice(1);
  return Object.hasOwn(paginas, destino) ? destino : 'catalogo';
}

async function api(recurso, dados) {
  const resposta = await fetch(`/api/${recurso}`, dados && {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(dados),
  });
  if (!resposta.ok) {
    const erro = await resposta.json().catch(() => null);
    throw new Error(erro?.message || erro?.mensagem || 'Não foi possível concluir a operação.');
  }
  return resposta.json();
}

function App() {
  const [pagina, setPagina] = useState(paginaAtual);
  const [jogos, setJogos] = useState([]);
  const [clientes, setClientes] = useState([]);
  const [clienteId, setClienteId] = useState('');
  const [jogoId, setJogoId] = useState('');
  const [plataforma, setPlataforma] = useState('');
  const [itens, setItens] = useState([]);
  const [erroCatalogo, setErroCatalogo] = useState('');
  const [erroClientes, setErroClientes] = useState('');
  const [carregandoJogos, setCarregandoJogos] = useState(true);
  const [carregandoClientes, setCarregandoClientes] = useState(true);
  const [cadastro, setCadastro] = useState({});
  const [locacao, setLocacao] = useState({});

  useEffect(() => {
    function navegar() {
      setPagina(paginaAtual());
    }
    window.addEventListener('hashchange', navegar);
    return () => window.removeEventListener('hashchange', navegar);
  }, []);

  useEffect(() => {
    document.title = `${paginas[pagina]} | Locadora de Jogos`;
  }, [pagina]);

  useEffect(() => {
    let ativo = true;
    api('jogos')
      .then((catalogo) => { if (ativo) setJogos(catalogo); })
      .catch(() => { if (ativo) setErroCatalogo('Não foi possível carregar o catálogo.'); })
      .finally(() => { if (ativo) setCarregandoJogos(false); });
    api('clientes')
      .then((lista) => { if (ativo) setClientes(lista); })
      .catch(() => { if (ativo) setErroClientes('Não foi possível carregar a lista de clientes.'); })
      .finally(() => { if (ativo) setCarregandoClientes(false); });
    return () => { ativo = false; };
  }, []);

  const jogo = jogos.find((opcao) => String(opcao.id) === jogoId);
  const oferta = jogo?.plataformas.find((opcao) => opcao.nome === plataforma);
  const total = itens.reduce((soma, item) => soma + item.subtotal, 0);

  async function cadastrar(evento) {
    evento.preventDefault();
    const formulario = evento.currentTarget;
    setCadastro({ pendente: true });
    try {
      const cliente = await api('clientes', Object.fromEntries(new FormData(formulario)));
      setClientes((atuais) => [...atuais, cliente]);
      setClienteId(String(cliente.id));
      formulario.reset();
      setCadastro({ mensagem: 'Cliente cadastrado.' });
    } catch (erro) {
      setCadastro({ erro: erro.message });
    }
  }

  function adicionarJogo(evento) {
    evento.preventDefault();
    if (!oferta) return;
    const dados = new FormData(evento.currentTarget);
    const dias = Number(dados.get('dias'));
    const quantidade = Number(dados.get('quantidade'));
    setItens((atuais) => [...atuais, {
      id: crypto.randomUUID(),
      titulo: jogo.titulo,
      subtotal: oferta.precoDiaria * dias * quantidade,
      dados: { jogoId: jogo.id, plataforma, dias, quantidade },
    }]);
    setLocacao({});
  }

  async function confirmarLocacao() {
    const cliente = clientes.find((opcao) => String(opcao.id) === clienteId);
    if (!cliente || !itens.length) return;
    setLocacao({ pendente: true });
    try {
      const resultado = await api('locacoes', {
        clienteId: cliente.id,
        itens: itens.map((item) => item.dados),
      });
      setItens([]);
      setLocacao({ mensagem: `Locação registrada. Total ${moeda.format(resultado.total)}.` });
    } catch (erro) {
      setLocacao({ erro: erro.message });
    }
  }

  return (
    <>
      <header className="cabecalho">
        <div className="container">
          <h1>Locadora de Jogos</h1>
          <nav className="navegacao" aria-label="Páginas da locadora">
            {Object.entries(paginas).map(([rota, titulo]) => (
              <a key={rota} href={`#${rota}`} aria-current={pagina === rota ? 'page' : undefined}>
                {titulo}
              </a>
            ))}
          </nav>
        </div>
      </header>
      <main className="container" id="conteudo">
        {(pagina === 'catalogo' || pagina === 'locacoes') && erroCatalogo && (
          <p className="erro" role="alert">{erroCatalogo}</p>
        )}
        {(pagina === 'clientes' || pagina === 'locacoes' || pagina === 'consoles') && erroClientes && (
          <p className="erro" role="alert">{erroClientes}</p>
        )}
        {pagina === 'catalogo' && (
          <section aria-labelledby="catalogo-titulo">
            <h2 id="catalogo-titulo">Catálogo</h2>
            {carregandoJogos && <p role="status">Carregando catálogo…</p>}
            {!carregandoJogos && !erroCatalogo && jogos.length === 0 && <p>Nenhum jogo no catálogo.</p>}
            {jogos.length > 0 && (
              <div className="tabela-container">
                <table className="tabela-catalogo">
                  <thead><tr><th scope="col">Jogo</th><th scope="col">Plataforma</th><th scope="col">Preço por dia</th></tr></thead>
                  <tbody>
                    {jogos.flatMap((jogo) => jogo.plataformas.map((item) => (
                      <tr key={`${jogo.id}-${item.id}`}>
                        <td>{jogo.titulo}</td><td>{item.nome}</td><td>{moeda.format(item.precoDiaria)}</td>
                      </tr>
                    )))}
                  </tbody>
                </table>
              </div>
            )}
          </section>
        )}
        {pagina === 'clientes' && (
          <section aria-labelledby="clientes-titulo">
            <h2 id="clientes-titulo">Clientes</h2>
            <div className="painel paginas-painel">
              <section className="cartao" aria-labelledby="cadastro-titulo">
                <h3 id="cadastro-titulo">Cadastrar cliente</h3>
                <form onSubmit={cadastrar}>
                  <label>Nome<input name="nome" autoComplete="name" required /></label>
                  <label>E-mail<input name="email" type="email" autoComplete="email" required /></label>
                  <label>Telefone<input name="telefone" type="tel" autoComplete="tel" required /></label>
                  <label>Senha<input name="senha" type="password" autoComplete="new-password" required /></label>
                  <button disabled={cadastro.pendente || carregandoClientes}>{cadastro.pendente ? 'Cadastrando…' : 'Cadastrar'}</button>
                </form>
                {cadastro.mensagem && (
                  <p role="status">{cadastro.mensagem} <a href="#locacoes">Abrir nova locação</a></p>
                )}
                {cadastro.erro && <p className="erro" role="alert">{cadastro.erro}</p>}
              </section>
              <section className="cartao" aria-labelledby="lista-clientes-titulo">
                <h3 id="lista-clientes-titulo">Clientes cadastrados</h3>
                {carregandoClientes && <p role="status">Carregando clientes…</p>}
                {!carregandoClientes && !erroClientes && clientes.length === 0 && <p>Nenhum cliente cadastrado.</p>}
                {clientes.length > 0 && (
                  <ul className="itens lista-clientes">
                    {clientes.map((cliente) => (
                      <li key={cliente.id}><div><strong>{cliente.nome}</strong><small>{cliente.email}</small></div></li>
                    ))}
                  </ul>
                )}
              </section>
            </div>
          </section>
        )}
        {pagina === 'locacoes' && (
          <section className="cartao pagina-locacao" aria-labelledby="locacao-titulo">
            <h2 id="locacao-titulo">Nova locação</h2>
            {(carregandoClientes || carregandoJogos) && <p role="status">Carregando clientes e jogos…</p>}
            {!carregandoClientes && !erroClientes && !clientes.length && (
              <p className="orientacao">Para começar, <a href="#clientes">cadastre um cliente</a>.</p>
            )}
            <label>Cliente
              <select value={clienteId} onChange={(evento) => setClienteId(evento.target.value)} disabled={locacao.pendente}>
                <option value="">Selecione um cliente</option>
                {clientes.map((cliente) => <option key={cliente.id} value={cliente.id}>{cliente.nome} ({cliente.email})</option>)}
              </select>
            </label>
            <form onSubmit={adicionarJogo}>
              <div className="campos">
                <label>Jogo
                  <select value={jogoId} onChange={(evento) => {
                    setJogoId(evento.target.value);
                    setPlataforma('');
                  }} required>
                    <option value="">Selecione um jogo</option>
                    {jogos.map((opcao) => <option key={opcao.id} value={opcao.id}>{opcao.titulo}</option>)}
                  </select>
                </label>
                <label>Plataforma
                  <select value={plataforma} onChange={(evento) => setPlataforma(evento.target.value)} required disabled={!jogo}>
                    <option value="">Selecione a plataforma</option>
                    {jogo?.plataformas.map((opcao) => <option key={opcao.nome}>{opcao.nome}</option>)}
                  </select>
                </label>
                <label>Dias<input name="dias" type="number" min="1" defaultValue="1" required /></label>
                <label>Quantidade<input name="quantidade" type="number" min="1" defaultValue="1" required /></label>
              </div>
              <button className="secundario" disabled={!oferta || locacao.pendente}>Adicionar jogo</button>
            </form>
            {itens.length > 0 && (
              <ul className="itens" aria-label="Itens da locação">
                {itens.map((item) => (
                  <li key={item.id}>
                    <div><strong>{item.titulo}</strong><small>{item.dados.plataforma} · {item.dados.dias} dia(s) · {item.dados.quantidade} un.</small></div>
                    <strong>{moeda.format(item.subtotal)}</strong>
                    <button className="secundario" type="button" disabled={locacao.pendente}
                      aria-label={`Remover ${item.titulo} da locação`}
                      onClick={() => setItens((atuais) => atuais.filter((opcao) => opcao.id !== item.id))}>Remover</button>
                  </li>
                ))}
              </ul>
            )}
            <div className="total" aria-live="polite"><span>Total</span><strong>{moeda.format(total)}</strong></div>
            <button type="button" onClick={confirmarLocacao} disabled={!clienteId || !itens.length || locacao.pendente}>
              {locacao.pendente ? 'Confirmando…' : 'Confirmar locação'}
            </button>
            {locacao.mensagem && (
              <p role="status">{locacao.mensagem} <a href="#relatorios">Ver relatório</a></p>
            )}
            {locacao.erro && <p className="erro" role="alert">{locacao.erro}</p>}
          </section>
        )}
        {pagina === 'consoles' && <Consoles api={api} moeda={moeda} clientes={clientes} />}
        {pagina === 'relatorios' && <Relatorios api={api} moeda={moeda} />}
      </main>
    </>
  );
}

createRoot(document.getElementById('root')).render(<StrictMode><App /></StrictMode>);
