package com.gabrielpelincel.attd_project.shared.exception;

/**
 * Exceção de domínio lançada quando uma entidade ou recurso solicitado não existe.
 */
public class RecursoNaoEncontradoException extends RuntimeException {

    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
