from typing import List, Tuple


FERRAMENTAS_SUPORTADAS = {
    "CONSULTAR_CATALOGO_CURSOS",
    "MONTAR_PLANO_ESTUDOS",
    "AGENDAR_CHECKIN_EVOLUCAO",
    "ANALISAR_PROGRESSO_COMPETENCIA",
}


def coordenar_plano_aprendizagem(
    pseudonimo: str,
    cargo: str,
    nivel_atual: str,
    objetivo_sanitizado: str,
    disponibilidade_semanal_horas: int,
    ferramentas_permitidas: List[str],
    cursos_permitidos: List[dict],
) -> Tuple[str, List[str], List[str]]:
    """
    Coordena tarefas entre Agente Orientador e Agente de Acompanhamento respeitando
    estritamente as ferramentas autorizadas pelo Policy Enforcement Point do Core (RNF03).
    """
    escopo_valido = [f for f in ferramentas_permitidas if f in FERRAMENTAS_SUPORTADAS]
    executadas: List[str] = []
    etapas_plano: List[str] = [
        f"[{pseudonimo}] Diagnóstico para '{cargo}' (nível atual: {nivel_atual})."
    ]

    if "ANALISAR_PROGRESSO_COMPETENCIA" in escopo_valido:
        executadas.append("ANALISAR_PROGRESSO_COMPETENCIA")
        etapas_plano.append("Lacunas técnicas mapeadas frente ao objetivo informado.")

    if "CONSULTAR_CATALOGO_CURSOS" in escopo_valido and cursos_permitidos:
        executadas.append("CONSULTAR_CATALOGO_CURSOS")
        titulos = [c["titulo"] for c in cursos_permitidos[:2]]
        etapas_plano.append(f"Trilha selecionada no catálogo autorizado: {', '.join(titulos)}.")

    if "MONTAR_PLANO_ESTUDOS" in escopo_valido:
        executadas.append("MONTAR_PLANO_ESTUDOS")
        etapas_plano.append(
            f"Rotina estruturada em {disponibilidade_semanal_horas}h/semana com foco em: {objetivo_sanitizado}."
        )

    marcos: List[str] = []
    if "AGENDAR_CHECKIN_EVOLUCAO" in escopo_valido:
        executadas.append("AGENDAR_CHECKIN_EVOLUCAO")
        marcos.append("Marco 1 (15 dias): Revisão de absorção prática dos conteúdos")
        marcos.append("Marco 2 (30 dias): Reavaliação de nível de competência via ML")
    else:
        marcos.append("Revisão autônoma pelo colaborador conforme disponibilidade")

    return " ".join(etapas_plano), marcos, executadas
