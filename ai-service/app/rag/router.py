from typing import List

from fastapi import APIRouter
from pydantic import BaseModel

from app.rag.engine import recuperar_e_recomendar_cursos

router = APIRouter(prefix="/rag", tags=["RAG - Recomendação Institucional"])


class CursoCatalogoPayload(BaseModel):
    id: int
    titulo: str
    descricao: str | None = None
    trilha: str | None = None
    nivelRecomendado: str
    cargaHorariaHoras: int
    tags: str | None = None


class TrechoInstitucionalPayload(BaseModel):
    documentoId: int | None = None
    titulo: str
    categoria: str
    conteudo: str
    palavrasChave: str | None = None


class RagRequest(BaseModel):
    codigoAnonimizadoColaborador: str
    cargo: str
    departamento: str | None = None
    nivelAtual: str
    competenciasAtuais: str | None = None
    objetivoAprendizagem: str
    catalogoDisponivel: List[CursoCatalogoPayload]
    documentosInstitucionais: List[TrechoInstitucionalPayload]


class ItemRecomendadoResponse(BaseModel):
    cursoId: int
    titulo: str
    scoreRelevancia: float
    justificativaDocumental: str


class RagResponse(BaseModel):
    cursosRecomendados: List[ItemRecomendadoResponse]
    fontesDocumentais: List[str]
    sinteseOrientadora: str


@router.post("/recomendar", response_model=RagResponse)
def recomendar_cursos_rag(payload: RagRequest) -> RagResponse:
    cursos, fontes, sintese = recuperar_e_recomendar_cursos(
        cargo=payload.cargo,
        departamento=payload.departamento,
        nivel_atual=payload.nivelAtual,
        competencias_atuais=payload.competenciasAtuais,
        objetivo=payload.objetivoAprendizagem,
        catalogo=[c.model_dump() for c in payload.catalogoDisponivel],
        documentos=[d.model_dump() for d in payload.documentosInstitucionais],
    )
    return RagResponse(
        cursosRecomendados=[ItemRecomendadoResponse(**c) for c in cursos],
        fontesDocumentais=fontes,
        sinteseOrientadora=sintese,
    )
