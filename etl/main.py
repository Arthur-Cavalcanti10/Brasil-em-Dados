"""ETL do Brasil em Dados: IBGE -> PostgreSQL.

Carrega os 27 estados (tabela localidade) e a populacao residente por UF
(tabela valor). Pode rodar quantas vezes quiser: atualiza em vez de duplicar.

Uso:
    python main.py --dry-run   # so busca e transforma, imprime, nao grava
    python main.py             # grava no banco (precisa de DATABASE_URL)
"""
import argparse
import os
import sys

import requests

IBGE = "https://servicodados.ibge.gov.br/api"
ANO = "2022"

# Cada indicador: onde buscar na API do IBGE e como cadastrar no banco.
# Para adicionar um indicador novo, inclua um item aqui (confira o codigo da
# variavel em /agregados/{tabela}/metadados).
INDICADORES = [
    {
        "codigo": "populacao",
        "nome": "Populacao residente",
        "unidade": "hab.",
        "fonte": "IBGE - Censo 2022",
        "tabela": "4714",
        "variavel": "93",
        "palavra_esperada": "popula",  # trava de seguranca: nome da variavel
    },
    {
        "codigo": "area",
        "nome": "Area territorial",
        "unidade": "km²",
        "fonte": "IBGE - Censo 2022",
        "tabela": "4714",
        "variavel": "6318",  # "Area da unidade territorial"
        "palavra_esperada": "territorial",
    },
    {
        "codigo": "densidade",
        "nome": "Densidade demografica",
        "unidade": "hab./km²",
        "fonte": "IBGE - Censo 2022",
        "tabela": "4714",
        "variavel": "614",  # "Densidade demografica"
        "palavra_esperada": "densidade",
    },
]


def get_json(url):
    resp = requests.get(url, timeout=30)
    resp.raise_for_status()
    return resp.json()


# ---------------------------------------------------------------- EXTRACT
def extrair_estados():
    return get_json(f"{IBGE}/v1/localidades/estados")


def extrair_valores(ind):
    url = (
        f"{IBGE}/v3/agregados/{ind['tabela']}/periodos/{ANO}"
        f"/variaveis/{ind['variavel']}?localidades=N3[all]"
    )
    return get_json(url)


# -------------------------------------------------------------- TRANSFORM
def transformar_estados(estados):
    linhas = []
    for e in estados:
        linhas.append(
            (int(e["id"]), e["nome"], "UF", e["sigla"], int(e["id"]), e["regiao"]["nome"])
        )
    return linhas


def transformar_valores(dados, ind):
    nome_variavel = dados[0]["variavel"].lower()
    if ind["palavra_esperada"] not in nome_variavel:
        sys.exit(
            f"Variavel {ind['variavel']} se chama '{dados[0]['variavel']}', "
            f"nao bate com '{ind['codigo']}'. Confira /agregados/{ind['tabela']}/metadados."
        )
    linhas = []
    for serie in dados[0]["resultados"][0]["series"]:
        bruto = serie["serie"].get(ANO)
        if bruto in (None, "-", "...", "X", ""):
            continue
        linhas.append((int(serie["localidade"]["id"]), float(bruto)))
    return linhas


# ------------------------------------------------------------------- LOAD
def carregar(conn, estados, por_indicador):
    from psycopg2.extras import execute_values

    with conn, conn.cursor() as cur:
        execute_values(
            cur,
            """INSERT INTO localidade (id_ibge, nome, tipo, uf_sigla, id_uf, regiao)
               VALUES %s
               ON CONFLICT (id_ibge) DO UPDATE SET
                 nome = EXCLUDED.nome, uf_sigla = EXCLUDED.uf_sigla,
                 id_uf = EXCLUDED.id_uf, regiao = EXCLUDED.regiao""",
            estados,
        )
        for ind, linhas in por_indicador:
            cur.execute(
                """INSERT INTO indicador
                     (codigo, nome, unidade, fonte, tabela_origem, variavel_origem)
                   VALUES (%s, %s, %s, %s, %s, %s)
                   ON CONFLICT (codigo) DO UPDATE SET
                     nome = EXCLUDED.nome, unidade = EXCLUDED.unidade,
                     fonte = EXCLUDED.fonte, tabela_origem = EXCLUDED.tabela_origem,
                     variavel_origem = EXCLUDED.variavel_origem
                   RETURNING id""",
                (ind["codigo"], ind["nome"], ind["unidade"], ind["fonte"],
                 ind["tabela"], ind["variavel"]),
            )
            id_indicador = cur.fetchone()[0]
            execute_values(
                cur,
                """INSERT INTO valor (id_localidade, id_indicador, ano, valor)
                   VALUES %s
                   ON CONFLICT (id_localidade, id_indicador, ano)
                   DO UPDATE SET valor = EXCLUDED.valor""",
                [(loc, id_indicador, int(ANO), v) for loc, v in linhas],
            )
            cur.execute(
                "INSERT INTO carga_etl (id_indicador, linhas, status) VALUES (%s, %s, 'ok')",
                (id_indicador, len(linhas)),
            )
            print(f"{ind['codigo']}: {len(linhas)} linhas gravadas")


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--dry-run", action="store_true", help="nao grava no banco")
    args = parser.parse_args()

    estados = transformar_estados(extrair_estados())
    print(f"{len(estados)} estados extraidos")

    por_indicador = []
    for ind in INDICADORES:
        linhas = transformar_valores(extrair_valores(ind), ind)
        print(f"{ind['codigo']}: {len(linhas)} valores validos")
        por_indicador.append((ind, linhas))

    if args.dry_run:
        for ind, linhas in por_indicador:
            print(ind["codigo"], "exemplo:", linhas[:3])
        return

    from dotenv import load_dotenv
    import psycopg2

    load_dotenv(override=True)
    url = os.environ.get("DATABASE_URL")
    if not url:
        sys.exit("Defina DATABASE_URL no arquivo .env")
    conn = psycopg2.connect(url)
    try:
        carregar(conn, estados, por_indicador)
    finally:
        conn.close()


if __name__ == "__main__":
    main()