from dataclasses import dataclass
from typing import Tuple

import numpy as np
from sklearn.ensemble import RandomForestClassifier


NIVEIS = ["INICIANTE", "INTERMEDIARIO", "AVANCADO", "ESPECIALISTA"]
VERSAO_MODELO_ATUAL = "rf-competencias-v1.0.0"


@dataclass(frozen=True)
class EntradaClassificacao:
    nota_tecnica: float
    anos_experiencia: int
    projetos_entregues: int
    cursos_concluidos: int


class ModeloCompetenciaML:
    """
    Classificador de competências baseado em RandomForest pré-aquecido em memória no startup.
    Mantém o modelo residente em RAM para inferência sub-milissegundo (RNF01: p95 <= 2s com 300 usuários).
    """

    def __init__(self) -> None:
        self._modelo = RandomForestClassifier(n_estimators=40, max_depth=6, random_state=42)
        self._treinar_base_inicial()

    def _treinar_base_inicial(self) -> None:
        rng = np.random.default_rng(42)
        amostras = 400
        notas = rng.uniform(10.0, 100.0, size=amostras)
        experiencia = rng.integers(0, 15, size=amostras)
        projetos = rng.integers(0, 20, size=amostras)
        cursos = rng.integers(0, 25, size=amostras)

        x_train = np.column_stack([notas, experiencia, projetos, cursos])
        scores = (
            notas * 0.50
            + np.minimum(experiencia, 10) * 2.5
            + np.minimum(projetos, 10) * 1.5
            + np.minimum(cursos, 10) * 1.0
        )

        y_train = np.digitize(scores, bins=[40.0, 62.0, 82.0])
        self._modelo.fit(x_train, y_train)

    def classificar(self, entrada: EntradaClassificacao) -> Tuple[str, float, str]:
        vetor = np.array(
            [[
                entrada.nota_tecnica,
                entrada.anos_experiencia,
                entrada.projetos_entregues,
                entrada.cursos_concluidos,
            ]],
            dtype=float,
        )
        indice_classe = int(self._modelo.predict(vetor)[0])
        probabilidades = self._modelo.predict_proba(vetor)[0]
        confianca = round(float(np.max(probabilidades)), 4)
        return NIVEIS[indice_classe], confianca, VERSAO_MODELO_ATUAL


classificador_global = ModeloCompetenciaML()
