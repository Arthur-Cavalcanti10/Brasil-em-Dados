-- Brasil em Dados - esquema do banco (PostgreSQL)
-- Rodar uma vez: psql "$DATABASE_URL" -f db/schema.sql

-- 1. LOCALIDADE: estados e municipios
CREATE TABLE IF NOT EXISTS localidade (
  id_ibge   INTEGER      PRIMARY KEY,   -- codigo do IBGE (UF: 2 digitos, municipio: 7)
  nome      VARCHAR(120) NOT NULL,
  tipo      VARCHAR(10)  NOT NULL CHECK (tipo IN ('UF', 'MUNICIPIO')),
  uf_sigla  CHAR(2)      NOT NULL,
  id_uf     INTEGER      NOT NULL REFERENCES localidade(id_ibge),  -- de uma UF, aponta para ela mesma
  regiao    VARCHAR(12)  NOT NULL
);

-- 2. INDICADOR: catalogo do que existe (populacao, area, densidade...)
CREATE TABLE IF NOT EXISTS indicador (
  id              SERIAL       PRIMARY KEY,
  codigo          VARCHAR(40)  NOT NULL UNIQUE,   -- 'populacao'
  nome            VARCHAR(120) NOT NULL,
  unidade         VARCHAR(20)  NOT NULL,
  fonte           VARCHAR(60)  NOT NULL,
  tabela_origem   VARCHAR(20),
  variavel_origem VARCHAR(20)
);

-- 3. VALOR: uma linha por localidade + indicador + ano
CREATE TABLE IF NOT EXISTS valor (
  id_localidade INTEGER       NOT NULL REFERENCES localidade(id_ibge),
  id_indicador  INTEGER       NOT NULL REFERENCES indicador(id),
  ano           SMALLINT      NOT NULL,
  valor         NUMERIC(18,4) NOT NULL,
  PRIMARY KEY (id_localidade, id_indicador, ano)
);
CREATE INDEX IF NOT EXISTS idx_valor_ranking ON valor (id_indicador, ano, valor DESC);

-- 4. CARGA_ETL: log das execucoes (alimenta "Ultima carga" no painel)
CREATE TABLE IF NOT EXISTS carga_etl (
  id           SERIAL      PRIMARY KEY,
  id_indicador INTEGER     REFERENCES indicador(id),
  iniciada_em  TIMESTAMPTZ NOT NULL DEFAULT now(),
  linhas       INTEGER,
  status       VARCHAR(10) NOT NULL
);
