package com.gabrielpelincel.attd_project.modules.recomendacoes.port;

import com.gabrielpelincel.attd_project.modules.cursos.port.CursoCatalogoPort;
import com.gabrielpelincel.attd_project.shared.domain.NivelCompetencia;

import java.util.List;

/**
 * Porta Anti-Corrupção (ACL) para o motor de Retrieval-Augmented Generation (RAG) em Python (RF03 / RNF04).
 * Aplica Privacy by Design (RNF03): transmite apenas perfil funcional anonimizado (sem nome/e-mail).
 */
public interface MotorRagPort {

    record TrechoInstitucional(
            Long documentoId,
            String titulo,
            String categoria,
            String conteudo,
            String palavrasChave
    ) {}

    record ContextoRecomendacaoRag(
            String codigoAnonimizadoColaborador,
            String cargo,
            String departamento,
            NivelCompetencia nivelAtual,
            String competenciasAtuais,
            String objetivoAprendizagem,
            List<CursoCatalogoPort.CursoCatalogoItem> catalogoDisponivel,
            List<TrechoInstitucional> documentosInstitucionais
    ) {}

    record ItemCursoRecomendado(
            Long cursoId,
            String titulo,
            double scoreRelevancia,
            String justificativaDocumental
    ) {}

    record ResultadoRag(
            List<ItemCursoRecomendado> cursosRecomendados,
            List<String> fontesDocumentais,
            String sinteseOrientadora,
            String origem
    ) {}

    ResultadoRag recomendarCursosComRag(ContextoRecomendacaoRag contexto);
}
