# Locadora de jogos — Atividade 03, parte 02

Protótipo de locações com backend Java/Spring Boot, banco PostgreSQL e interface React. O núcleo contém as entidades e regras; portas conectam os casos de uso aos adaptadores HTTP e JPA.

## Executar com Docker Compose

Instale e inicie o Docker Desktop (ou outro mecanismo Docker). Na pasta do projeto, execute:

```sh
docker compose up --build -d
```

Em alguns Macs, o Docker Compose pode recusar a construção quando a pasta do projeto está em um caminho com acentos. Se isso acontecer, a partir da pasta do projeto construa as mesmas imagens em uma cópia temporária e inicie os serviços no projeto original:

```sh
mkdir -p /tmp/locadora-compose-build
rsync -a --exclude=.git ./ /tmp/locadora-compose-build/
(cd /tmp/locadora-compose-build && docker compose -p atv03-02-design-patterns build)
docker compose up --no-build -d
```

Acesse [http://localhost:8080](http://localhost:8080). O Compose inicia PostgreSQL, backend e frontend; o backend aguarda o banco ficar pronto. O frontend encaminha chamadas à API internamente. Na primeira execução há dez jogos de exemplo em quatro plataformas: cadastre um cliente e registre uma locação com plataforma, quantidade e dias. O total definitivo é calculado no servidor.

Para ver os logs, use `docker compose logs -f`. Para parar os serviços, use `docker compose down`. Os dados permanecem no volume Docker `postgres-data` após a parada. Para remover também os dados, use `docker compose down -v` (isso apaga o banco).

As credenciais padrão são apenas para desenvolvimento local. É possível definir `POSTGRES_DB`, `POSTGRES_USER` e `POSTGRES_PASSWORD` em um arquivo `.env` antes da primeira inicialização. Alterar essas variáveis depois que o volume já foi criado não altera o usuário ou a senha existentes no banco; para começar novamente, é necessário remover o volume e seus dados.

## Organização

- `backend/src/main/java/br/edu/ifma/locadora/dominio`: entidades e regras.
- `backend/src/main/java/br/edu/ifma/locadora/aplicacao`: casos de uso e portas.
- `backend/src/main/java/br/edu/ifma/locadora/adaptador`: API HTTP e persistência JPA.
- `frontend`: interface React servida pelo Nginx.
- `compose.yaml`: serviços, rede e volume de dados.

Também é possível cadastrar consoles com acessórios e registrar o uso por cliente, com cobrança por hora ou fração. O sistema é um protótipo local, sem autenticação ou pagamentos; as funcionalidades opcionais da etapa 2 não foram implementadas.

Para executar os testes do backend, use `mvn test` na pasta `backend`.
