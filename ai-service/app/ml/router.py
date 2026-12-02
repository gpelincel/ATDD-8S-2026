from fastapi import APIRouter
from pydantic import BaseModel, Field

from app.ml.classifier import EntradaClassificacao, VERSAO_MODELO_ATUAL, classificador_global

router = APIRouter(prefix="/ml", tags=["Machine Learning - Competências"])


class ClassificarRequest(BaseModel):
    colaboradorId: int
    cargo: str | None = None
    notaTecnica: float = Field(..., ge=0.0, le=100.0)
    anosExperiencia: int = Field(..., ge=0)
    projetosEntregues: int = Field(..., ge=0)
    cursosConcluidos: int = Field(..., ge=0)


class ClassificarResponse(BaseModel):
    nivel: str
    confianca: float
    versaoModelo: str


@router.post("/classificar", response_model=ClassificarResponse)
def classificar_competencia(payload: ClassificarRequest) -> ClassificarResponse:
    nivel, confianca, versao = classificador_global.classificar(
        EntradaClassificacao(
            nota_tecnica=payload.notaTecnica,
            anos_experiencia=payload.anosExperiencia,
            projetos_entregues=payload.projetosEntregues,
            cursos_concluidos=payload.cursosConcluidos,
        )
    )
    return ClassificarResponse(nivel=nivel, confianca=confianca, versaoModelo=versao)


@router.get("/modelo-info")
def obter_info_modelo() -> dict:
    return {
        "versaoModelo": VERSAO_MODELO_ATUAL,
        "algoritmo": "RandomForestClassifier",
        "status": "ATIVO",
    }
