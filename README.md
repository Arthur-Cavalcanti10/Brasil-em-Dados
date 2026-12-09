# Brasil-em-Dados
Painel que cruza indicadores públicos do IBGE por estado e município, com mapa interativo, rankings e comparador de cidades.

Os dados são extraídos da API aberta do IBGE por um pipeline ETL em Python, guardados em um banco PostgreSQL próprio e servidos por uma API REST para um front-end em React.

**Demonstração:** [LINK DO PAINEL NO AR]
**Documentação da API (Swagger):** [LINK DO SWAGGER]

> A API roda em um plano gratuito que "dorme" por inatividade. O primeiro acesso pode levar alguns segundos.

![Captura de tela do painel](docs/painel.png)
<!-- [ADICIONAR PRINT OU GIF DO PAINEL] -->

---

## O que o painel faz

- **Mapa do Brasil** colorido por indicador, com tooltip, clique no estado e zoom até os municípios.
- **Rankings** dos 10 maiores e 10 menores valores, com filtro por região.
- **Perfil da localidade**: todos os indicadores de uma cidade ou estado, com evolução no tempo.
- **Comparador** de 2 a 4 cidades ou estados.
- **Sobre os dados**: fonte, ano e data da última atualização de cada indicador.

### Indicadores disponíveis

| Indicador | Unidade | Fonte |
|---|---|---|
| População residente | hab. | IBGE, Censo 2022 (tabela 4714) |
| Área territorial | km² | IBGE, Censo 2022 (tabela 4714) |
| Densidade demográfica | hab./km² | IBGE, Censo 2022 (tabela 4714) |

Novos indicadores entram apenas inserindo linhas no banco, sem mudar o esquema. Próximas etapas previstas: educação (INEP) e saúde (DATASUS).

---

## Arquitetura

```
IBGE API  -->  ETL (Python, agendado)  -->  PostgreSQL  -->  API REST  -->  React + Chart.js + Leaflet
```

O front-end nunca chama o IBGE diretamente. Ele lê apenas da nossa API, que lê do nosso banco. Assim o painel carrega rápido e não depende da disponibilidade da API externa.

| Camada | Tecnologia | Hospedagem |
|---|---|---|
| ETL | Python (requests, pandas, psycopg2) | GitHub Actions (cron mensal) |
| Banco | PostgreSQL | [Neon ou Supabase] |
| API | Spring Boot (Java 21, JPA) | [Render ou Railway] |
| Front-end | React, Chart.js, Leaflet | [Vercel ou Netlify] |

---

## Estrutura do repositório

```
brasil-em-dados/
├── etl/          # extração, transformação e carga dos dados (Python)
├── api/          # API REST
├── web/          # front-end React
├── db/           # schema.sql e dados de exemplo (seed.sql)
├── docs/         # imagens e documentação extra
├── .github/workflows/etl.yml   # execução agendada do ETL
└── README.md
```

---

## Modelo de dados

Três tabelas principais:

| Tabela | Descrição | Colunas principais |
|---|---|---|
| `localidade` | Estados e municípios | `id_ibge` (PK), `nome`, `tipo`, `uf_sigla`, `id_uf`, `regiao` |
| `indicador` | Catálogo de indicadores | `id` (PK), `codigo`, `nome`, `unidade`, `fonte`, `tabela_origem`, `variavel_origem` |
| `valor` | Valor de cada indicador por localidade e ano | `id_localidade`, `id_indicador`, `ano` (PK composta), `valor` |

O esquema completo está em [`db/schema.sql`](db/schema.sql).

---

## Endpoints da API

| Método | Rota | Função |
|---|---|---|
| GET | `/indicadores` | Lista os indicadores disponíveis |
| GET | `/indicadores/{id}/ranking?ano=2022&nivel=uf&regiao=Nordeste&limite=10` | Ranking (maiores e menores); `ano` e `regiao` sao opcionais |
| GET | `/localidades?nivel=uf&regiao=Sul` | Lista estados (ou municípios) |
| GET | `/localidades/{id}/perfil` | Todos os indicadores de uma cidade ou estado |
| GET | `/comparar?ids=26,35&indicador=1` | Comparação de 2 a 4 localidades |
| GET | `/mapa/{indicador}?ano=2022&nivel=uf` | Valores por localidade, prontos para colorir o mapa |

---

## Como rodar localmente

### Pré-requisitos

- Python 3.12 ou superior
- Node.js [VERSÃO]
- Um banco PostgreSQL (local ou em Neon/Supabase)

### 1. Variáveis de ambiente

Crie um arquivo `.env` na raiz (ele está no `.gitignore`; nunca o envie ao GitHub):

```
DATABASE_URL=postgresql://usuario:senha@host:5432/nome_do_banco
```

### 2. Banco de dados

```bash
psql "$DATABASE_URL" -f db/schema.sql
```

### 3. ETL

```bash
cd etl
pip install -r requirements.txt
python main.py
```

O ETL pode ser executado quantas vezes for preciso: ele atualiza os valores existentes em vez de duplicá-los.

### 4. API

```bash
cd api
# Windows (PowerShell):  .\mvnw.cmd spring-boot:run
# Linux/macOS:           ./mvnw spring-boot:run   (requer JDK 21)
# A API le DB_URL, DB_USER e DB_PASSWORD do .env da raiz do projeto.
# Documentacao interativa: http://localhost:8080/swagger-ui.html
```

### 5. Front-end

```bash
cd web
npm install
npm run dev
```

---

## Atualização dos dados

O workflow [`.github/workflows/etl.yml`](.github/workflows/etl.yml) executa o ETL automaticamente uma vez por mês e também pode ser disparado manualmente na aba **Actions** do GitHub. A senha do banco fica em **Settings → Secrets** como `DATABASE_URL`.

---

## Fontes dos dados

- IBGE, Censo Demográfico 2022, tabela 4714, via API de Dados Agregados (SIDRA).
- IBGE, API de Localidades e API de Malhas Geográficas.
- Documentação: https://servicodados.ibge.gov.br/api/docs

Os dados exibidos no painel mantêm a fonte e o ano em cada gráfico.

---

## Como contribuir (regras do grupo)

- Uma branch por funcionalidade.
- Pull Request obrigatório, revisado por outro integrante.
- Reunião curta semanal para ver o que foi feito e o que travou.

---

## Equipe

| Integrante | Responsabilidade |
|---|---|
| [NOME] | Dados: ETL, modelagem e banco |
| [NOME] | Back-end: API REST, cache, testes e Swagger |
| [NOME] | Front-end: mapa, gráficos, telas e deploy |

---

## Licença

[ESCOLHER LICENÇA, por exemplo MIT]. Os dados pertencem ao IBGE e seguem os termos de uso da instituição.
