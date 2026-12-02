from fastapi import FastAPI

from app.agents.router import router as agents_router
from app.ml.router import router as ml_router
from app.rag.router import router as rag_router

app = FastAPI(
    title="AI & ML Service - Educação Corporativa",
    description="Serviço especializado em Python para Machine Learning (RF02), RAG (RF03) e Agentes de IA (RF04).",
    version="1.2.0",
)

app.include_router(ml_router)
app.include_router(rag_router)
app.include_router(agents_router)


@app.get("/health", tags=["Observabilidade"])
def healthcheck() -> dict:
    return {"status": "UP", "servico": "ai-service", "modulos": ["ml", "rag", "agents"]}
