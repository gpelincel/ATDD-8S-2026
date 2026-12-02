from typing import List

from fastapi import APIRouter
from pydantic import BaseModel

from app.agents.coordinator import coordenar_plano_aprendizagem

router = APIRouter(prefix="/agentes", tags=["Agentes de IA - Orientação e Acompanhamento"])


class CursoPermitidoPayload(BaseModel):
    id: int
    titulo: str
    descricao: str | None = None
    trilha: str | None = None
    nivelRecomendado: str
    cargaHorariaHoras: int
    tags: str | None = None


class CoordenarAgenteRequest(BaseModel):
    pseudonimoColaborador: str
    cargo: str
    nivelAtual: str
    objetivoSanitizado: str
    disponibilidadeSemanalHoras: int
    ferramentasPermitidas: List[str]
    cursosPermitidosParaConsulta: List[CursoPermitidoPayload] = []


class CoordenarAgenteResponse(BaseModel):
    planoOrientacao: str
    marcosAcompanhamento: List[str]
    ferramentasExecutadas: List[str]


@router.post("/coordenar", response_model=CoordenarAgenteResponse)
def coordenar_orientacao(payload: CoordenarAgenteRequest) -> CoordenarAgenteResponse:
    plano, marcos, executadas = coordenar_plano_aprendizagem(
        pseudonimo=payload.pseudonimoColaborador,
        cargo=payload.cargo,
        nivel_atual=payload.nivelAtual,
        objetivo_sanitizado=payload.objetivoSanitizado,
        disponibilidade_semanal_horas=payload.disponibilidadeSemanalHoras,
        ferramentas_permitidas=payload.ferramentasPermitidas,
        cursos_permitidos=[c.model_dump() for c in payload.cursosPermitidosParaConsulta],
    )
    return CoordenarAgenteResponse(
        planoOrientacao=plano,
        marcosAcompanhamento=marcos,
        ferramentasExecutadas=executadas,
    )
