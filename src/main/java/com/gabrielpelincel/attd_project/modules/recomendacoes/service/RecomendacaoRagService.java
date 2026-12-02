package com.gabrielpelincel.attd_project.modules.recomendacoes.service;

import com.gabrielpelincel.attd_project.modules.colaboradores.port.ColaboradorPort;
import com.gabrielpelincel.attd_project.modules.cursos.port.CursoCatalogoPort;
import com.gabrielpelincel.attd_project.modules.recomendacoes.domain.DocumentoInstitucional;
import com.gabrielpelincel.attd_project.modules.recomendacoes.domain.RecomendacaoGerada;
import com.gabrielpelincel.attd_project.modules.recomendacoes.dto.DocumentoInstitucionalRequestDTO;
import com.gabrielpelincel.attd_project.modules.recomendacoes.dto.DocumentoInstitucionalResponseDTO;
import com.gabrielpelincel.attd_project.modules.recomendacoes.dto.RecomendacaoResponseDTO;
import com.gabrielpelincel.attd_project.modules.recomendacoes.dto.SolicitarRecomendacaoRequestDTO;
import com.gabrielpelincel.attd_project.modules.recomendacoes.port.MotorRagPort;
import com.gabrielpelincel.attd_project.modules.recomendacoes.repository.DocumentoInstitucionalRepository;
import com.gabrielpelincel.attd_project.modules.recomendacoes.repository.RecomendacaoGeradaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RecomendacaoRagService {

    private final DocumentoInstitucionalRepository documentoRepository;
    private final RecomendacaoGeradaRepository recomendacaoRepository;
    private final ColaboradorPort colaboradorPort;
    private final CursoCatalogoPort cursoCatalogoPort;
    private final MotorRagPort motorRagPort;

    public RecomendacaoRagService(DocumentoInstitucionalRepository documentoRepository,
                                  RecomendacaoGeradaRepository recomendacaoRepository,
                                  ColaboradorPort colaboradorPort,
                                  CursoCatalogoPort cursoCatalogoPort,
                                  MotorRagPort motorRagPort) {
        this.documentoRepository = documentoRepository;
        this.recomendacaoRepository = recomendacaoRepository;
        this.colaboradorPort = colaboradorPort;
        this.cursoCatalogoPort = cursoCatalogoPort;
        this.motorRagPort = motorRagPort;
    }

    @Transactional
    public DocumentoInstitucionalResponseDTO cadastrarDocumento(DocumentoInstitucionalRequestDTO request) {
        if (request == null || request.getTitulo() == null || request.getTitulo().isBlank()) {
            throw new IllegalArgumentException("O título do documento institucional é obrigatório.");
        }
        if (request.getCategoria() == null || request.getCategoria().isBlank()) {
            throw new IllegalArgumentException("A categoria do documento institucional é obrigatória.");
        }
        if (request.getConteudo() == null || request.getConteudo().isBlank()) {
            throw new IllegalArgumentException("O conteúdo do documento institucional é obrigatório.");
        }

        DocumentoInstitucional doc = new DocumentoInstitucional(
                request.getTitulo().trim(),
                request.getCategoria().trim(),
                request.getConteudo().trim(),
                request.getPalavrasChave()
        );
        return new DocumentoInstitucionalResponseDTO(documentoRepository.save(doc));
    }

    @Transactional(readOnly = true)
    public List<DocumentoInstitucionalResponseDTO> listarDocumentosAtivos() {
        return documentoRepository.findByAtivoTrue().stream()
                .map(DocumentoInstitucionalResponseDTO::new)
                .toList();
    }

    @Transactional
    public RecomendacaoResponseDTO gerarRecomendacaoParaColaborador(
            Long colaboradorId,
            SolicitarRecomendacaoRequestDTO request) {

        ColaboradorPort.ColaboradorResumo colaborador = colaboradorPort.buscarResumoPorId(colaboradorId);
        List<CursoCatalogoPort.CursoCatalogoItem> catalogo = cursoCatalogoPort.listarCursosAtivos();
        List<DocumentoInstitucional> documentos = obterDocumentosOuBasePadrao();

        List<MotorRagPort.TrechoInstitucional> trechos = documentos.stream()
                .map(d -> new MotorRagPort.TrechoInstitucional(
                        d.getId(), d.getTitulo(), d.getCategoria(), d.getConteudo(), d.getPalavrasChave()))
                .toList();

        String objetivo = (request != null && request.getObjetivoAprendizagem() != null)
                ? mascararDadosSensiveis(request.getObjetivoAprendizagem())
                : "Evolução técnica alinhada à matriz corporativa";

        // RNF03: Nenhum dado pessoal identificável (nome/e-mail) é enviado ao motor RAG externo
        MotorRagPort.ContextoRecomendacaoRag contexto = new MotorRagPort.ContextoRecomendacaoRag(
                "COLAB#" + colaborador.id(),
                colaborador.cargo(),
                colaborador.departamento(),
                colaborador.nivelCompetencia(),
                colaborador.competenciasDeclaradas(),
                objetivo,
                catalogo,
                trechos
        );

        MotorRagPort.ResultadoRag resultado = motorRagPort.recomendarCursosComRag(contexto);

        String resumoCursos = resultado.cursosRecomendados().stream()
                .map(c -> c.titulo() + " (" + c.scoreRelevancia() + ")")
                .collect(Collectors.joining("; "));
        String resumoFontes = String.join("; ", resultado.fontesDocumentais());

        RecomendacaoGerada entidade = new RecomendacaoGerada(
                colaborador.id(),
                objetivo,
                resumoCursos,
                resumoFontes,
                resultado.sinteseOrientadora(),
                resultado.origem()
        );
        RecomendacaoGerada salva = recomendacaoRepository.save(entidade);

        return new RecomendacaoResponseDTO(salva, resultado.cursosRecomendados(), resultado.fontesDocumentais());
    }

    @Transactional(readOnly = true)
    public List<RecomendacaoResponseDTO> listarHistoricoRecomendacoes(Long colaboradorId) {
        colaboradorPort.buscarResumoPorId(colaboradorId);

        return recomendacaoRepository.findByColaboradorIdOrderByGeradoEmDescIdDesc(colaboradorId)
                .stream()
                .map(rec -> {
                    List<String> fontes = (rec.getFontesInstitucionaisCitadas() == null || rec.getFontesInstitucionaisCitadas().isBlank())
                            ? List.of()
                            : Arrays.stream(rec.getFontesInstitucionaisCitadas().split(";\\s*")).toList();
                    return new RecomendacaoResponseDTO(rec, List.of(), fontes);
                })
                .toList();
    }

    private List<DocumentoInstitucional> obterDocumentosOuBasePadrao() {
        List<DocumentoInstitucional> existentes = documentoRepository.findByAtivoTrue();
        if (!existentes.isEmpty()) {
            return existentes;
        }
        return List.of(
                new DocumentoInstitucional(
                        "Matriz Corporativa de Engenharia de Software e Arquitetura",
                        "Carreira Técnica",
                        "Profissionais de tecnologia devem dominar arquitetura modular, Spring Boot, testes automatizados, observabilidade e padrões de integração resilientes.",
                        "java,spring,arquitetura,testes,resiliencia"
                ),
                new DocumentoInstitucional(
                        "Diretriz Institucional de Dados, Machine Learning e IA Responsável",
                        "Dados & IA",
                        "Colaboradores atuantes em dados e IA devem evoluir em Python, MLOps, RAG sobre bases corporativas, governança LGPD e agentes supervisionados.",
                        "python,ml,mlops,rag,ia,lgpd,dados"
                )
        );
    }

    private String mascararDadosSensiveis(String texto) {
        return texto
                .replaceAll("[\\w._%+-]+@[\\w.-]+\\.[a-zA-Z]{2,}", "[EMAIL_PROTEGIDO]")
                .replaceAll("\\b\\d{3}\\.?\\d{3}\\.?\\d{3}-?\\d{2}\\b", "[CPF_PROTEGIDO]");
    }
}
