from typing import List, Tuple

import numpy as np
from sklearn.feature_extraction.text import TfidfVectorizer
from sklearn.metrics.pairwise import cosine_similarity


def recuperar_e_recomendar_cursos(
    cargo: str,
    departamento: str | None,
    nivel_atual: str,
    competencias_atuais: str | None,
    objetivo: str,
    catalogo: List[dict],
    documentos: List[dict],
) -> Tuple[List[dict], List[str], str]:
    """
    Pipeline RAG:
    1) Recupera os documentos institucionais mais relevantes via similaridade vetorial TF-IDF.
    2) Usa o contexto institucional recuperado para ranquear os cursos do catálogo corporativo.
    3) Gera síntese orientadora fundamentada nas fontes recuperadas.
    """
    consulta_perfil = " ".join(
        filter(None, [cargo, departamento, nivel_atual, competencias_atuais, objetivo])
    )

    fontes_citadas: List[str] = []
    contexto_recuperado = consulta_perfil

    if documentos:
        textos_docs = [
            f"{d.get('titulo', '')} {d.get('categoria', '')} {d.get('conteudo', '')} {d.get('palavrasChave', '')}"
            for d in documentos
        ]
        vetorizador_docs = TfidfVectorizer()
        matriz_docs = vetorizador_docs.fit_transform([consulta_perfil] + textos_docs)
        similaridades = cosine_similarity(matriz_docs[0:1], matriz_docs[1:]).flatten()
        indices_top = np.argsort(similaridades)[::-1][:2]

        trechos_selecionados = [documentos[int(idx)] for idx in indices_top]
        fontes_citadas = [d.get("titulo", "Documento Institucional") for d in trechos_selecionados]
        contexto_recuperado += " " + " ".join(
            f"{d.get('conteudo', '')} {d.get('palavrasChave', '')}" for d in trechos_selecionados
        )

    if not catalogo:
        sintese_vazia = (
            f"Documentos institucionais consultados: {fontes_citadas}. "
            "Nenhum curso ativo disponível no catálogo no momento."
        )
        return [], fontes_citadas, sintese_vazia

    textos_cursos = [
        f"{c.get('titulo', '')} {c.get('descricao', '')} {c.get('trilha', '')} {c.get('tags', '')}"
        for c in catalogo
    ]
    vetorizador_cursos = TfidfVectorizer()
    matriz_cursos = vetorizador_cursos.fit_transform([contexto_recuperado] + textos_cursos)
    sim_cursos = cosine_similarity(matriz_cursos[0:1], matriz_cursos[1:]).flatten()

    fonte_principal = fontes_citadas[0] if fontes_citadas else "Matriz Corporativa"
    recomendacoes = []
    for idx, curso in enumerate(catalogo):
        score = round(min(0.99, float(sim_cursos[idx]) + 0.25), 2)
        recomendacoes.append(
            {
                "cursoId": curso["id"],
                "titulo": curso["titulo"],
                "scoreRelevancia": score,
                "justificativaDocumental": (
                    f"Recomendado com base na diretriz '{fonte_principal}' "
                    f"para o cargo '{cargo}' ({objetivo})."
                ),
            }
        )

    recomendacoes.sort(key=lambda item: item["scoreRelevancia"], reverse=True)
    top_cursos = recomendacoes[:3]

    sintese = (
        f"Análise RAG concluída sobre {len(fontes_citadas)} documento(s) institucional(is) "
        f"({', '.join(fontes_citadas)}), priorizando {len(top_cursos)} curso(s) aderentes ao perfil."
    )
    return top_cursos, fontes_citadas, sintese
