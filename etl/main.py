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
# Campos opcionais: "classificacao" (filtros da SIDRA, ex. "2[6794]"), "periodo"
# (padrao ANO; "-1" = ultimo divulgado) e "ano" (ano gravado, se a chave da
# serie nao for o ano real dos dados).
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
    {
        "codigo": "alfabetizacao",
        "nome": "Taxa de alfabetizacao (15 anos ou mais)",
        "unidade": "%",
        "fonte": "IBGE - Censo 2022",
        "tabela": "9543",
        "variavel": "2513",
        "classificacao": "2[6794]|86[95251]|287[100362]",  # sexo, cor e idade: total
        "palavra_esperada": "alfabetiza",
    },
    {
        "codigo": "analfabetismo",
        "nome": "Taxa de analfabetismo (15 anos ou mais)",
        "unidade": "%",
        "fonte": "IBGE - PNAD Continua Educacao",
        "tabela": "7113",
        "variavel": "10267",  # 10268 e o coeficiente de variacao: nao usar
        "classificacao": "2[6794]|58[2795]",  # sexo total, 15 anos ou mais
        "periodo": "-1",  # ultimo ano divulgado
        "palavra_esperada": "analfabetismo",
    },
    {
        "codigo": "inseguranca_alimentar",
        "nome": "Domicilios com inseguranca alimentar",
        "unidade": "%",
        "fonte": "IBGE - PNAD Continua Seguranca Alimentar",
        "tabela": "9552",
        "variavel": "9784",  # distribuicao percentual dos domicilios
        "classificacao": "1[6795]|12404[109099]",  # total urbano+rural; com inseguranca
        "periodo": "-1",
        "palavra_esperada": "domic",
    },
    {
        "codigo": "inseguranca_grave",
        "nome": "Domicilios com inseguranca alimentar grave (fome)",
        "unidade": "%",
        "fonte": "IBGE - PNAD Continua Seguranca Alimentar",
        "tabela": "9552",
        "variavel": "9784",
        "classificacao": "1[6795]|12404[109102]",  # inseguranca grave
        "periodo": "-1",
        "palavra_esperada": "domic",
    },
    {
        "codigo": "mortalidade_infantil",
        "nome": "Taxa de mortalidade infantil",
        "unidade": "‰",
        "fonte": "IBGE - Projecao da Populacao (2018)",
        "tabela": "7362",
        "variavel": "1940",
        "classificacao": "2[6794]|1933[49041]",  # sexo total; ano da projecao = 2025
        "periodo": "-1",
        "ano": 2025,  # a API devolve a serie sob a chave 2018 (edicao da projecao)
        "palavra_esperada": "mortalidade",
    },
    {
        "codigo": "expectativa_vida",
        "nome": "Esperanca de vida ao nascer",
        "unidade": "anos",
        "fonte": "IBGE - Projecao da Populacao (2018)",
        "tabela": "7362",
        "variavel": "2503",
        "classificacao": "2[6794]|1933[49041]",
        "periodo": "-1",
        "ano": 2025,
        "palavra_esperada": "esperan",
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
        f"{IBGE}/v3/agregados/{ind['tabela']}/periodos/{ind.get('periodo', ANO)}"
        f"/variaveis/{ind['variavel']}?localidades=N3[all]"
    )
    if ind.get("classificacao"):
        url += f"&classificacao={ind['classificacao']}"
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
    ano = None
    for serie in dados[0]["resultados"][0]["series"]:
        valores = serie["serie"]
        chave = ind.get("periodo", ANO)
        if chave == "-1":  # ultimo periodo: a API devolve uma unica chave
            chave = max(valores) if valores else None
        bruto = valores.get(chave) if chave else None
        if bruto in (None, "-", "...", "X", ""):
            continue
        ano = ind.get("ano") or int(chave)
        linhas.append((int(serie["localidade"]["id"]), float(bruto)))
    return ano, linhas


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
        for ind, ano, linhas in por_indicador:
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
                [(loc, id_indicador, ano, v) for loc, v in linhas],
            )
            cur.execute(
                "INSERT INTO carga_etl (id_indicador, linhas, status) VALUES (%s, %s, 'ok')",
                (id_indicador, len(linhas)),
            )
            print(f"{ind['codigo']}: {len(linhas)} linhas gravadas ({ano})")


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--dry-run", action="store_true", help="nao grava no banco")
    args = parser.parse_args()

    estados = transformar_estados(extrair_estados())
    print(f"{len(estados)} estados extraidos")

    por_indicador = []
    for ind in INDICADORES:
        ano, linhas = transformar_valores(extrair_valores(ind), ind)
        if not linhas:
            sys.exit(f"{ind['codigo']}: a API nao devolveu valores para o periodo pedido.")
        print(f"{ind['codigo']}: {len(linhas)} valores validos ({ano})")
        por_indicador.append((ind, ano, linhas))

    if args.dry_run:
        for ind, ano, linhas in por_indicador:
            print(ind["codigo"], ano, "exemplo:", linhas[:3])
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