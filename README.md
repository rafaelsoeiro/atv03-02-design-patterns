# Locadora de jogos — Atividade 03, parte 02

Protótipo de locações com backend Java/Spring Boot, banco PostgreSQL e interface React. O núcleo contém as entidades e regras; portas conectam os casos de uso aos adaptadores HTTP e JPA.

## Executar com Docker Compose

Com o Docker aberto, entre na pasta do projeto e crie o arquivo de configuração:

```sh
cp .env.example .env
```

O `.env` é opcional. Sem ele, o Compose usa estes valores:

| Variável | Finalidade | Padrão local |
| --- | --- | --- |
| `POSTGRES_DB` | Nome do banco de dados | `locadora` |
| `POSTGRES_USER` | Usuário do PostgreSQL | `locadora` |
| `POSTGRES_PASSWORD` | Senha do usuário do PostgreSQL | `locadora` |

O Compose lê o `.env` automaticamente e passa os valores para o banco e o backend. Os valores do exemplo são para desenvolvimento local. O `.env` está no `.gitignore`; não publique suas senhas. Variáveis definidas no terminal têm prioridade sobre o arquivo.

Inicie os serviços:

```sh
docker compose up --build -d
```

Acesse [http://localhost:8080](http://localhost:8080). O endereço do frontend está fixado na porta 8080 da máquina local; o PostgreSQL e a API se comunicam pela rede interna do Compose e não expõem portas ao computador. O backend aguarda o PostgreSQL ficar pronto. Na primeira execução há dez jogos de exemplo em quatro plataformas.

Para verificar o estado e acompanhar os logs:

```sh
docker compose ps
docker compose logs -f
```

Para parar os serviços, execute `docker compose down`. Os dados permanecem no volume `postgres-data`. O PostgreSQL usa as variáveis de inicialização apenas quando o volume está vazio. Se mudar os dados do `.env` depois de criar o banco, a conexão pode falhar. Para começar de novo **apagando os dados locais**, execute `docker compose down -v` e inicie os serviços novamente.

Em alguns Macs, o Docker Compose pode recusar a construção quando a pasta do projeto está em um caminho com acentos. Nesse caso, a partir da pasta do projeto:

```sh
mkdir -p /tmp/locadora-compose-build
rsync -a --exclude=.git ./ /tmp/locadora-compose-build/
(cd /tmp/locadora-compose-build && docker compose -p atv03-02-design-patterns build)
docker compose up --no-build -d
```

O Compose monta as variáveis `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME` e `SPRING_DATASOURCE_PASSWORD` do backend usando os dados acima. Fora do Compose, o backend usa os padrões de `application.properties` para conectar a um PostgreSQL local.

## Organização

- `backend/src/main/java/br/edu/ifma/locadora/dominio`: entidades e regras.
- `backend/src/main/java/br/edu/ifma/locadora/aplicacao`: casos de uso e portas.
- `backend/src/main/java/br/edu/ifma/locadora/adaptador`: API HTTP e persistência JPA.
- `frontend`: interface React servida pelo Nginx.
- `compose.yaml`: serviços, rede e volume de dados.

Também é possível cadastrar consoles com acessórios e registrar o uso por cliente, com cobrança por hora ou fração. O sistema é um protótipo local, sem autenticação ou pagamentos; as funcionalidades opcionais da etapa 2 não foram implementadas.

Para executar os testes do backend, use `mvn test` na pasta `backend`.
