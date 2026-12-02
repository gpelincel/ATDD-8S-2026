package com.gabrielpelincel.attd_project.shared.exception;

/**
 * Exceção lançada quando uma ação de Agente de IA viola políticas de consentimento do usuário
 * ou controle de acesso a informações e ferramentas (RF04 / RNF03).
 */
public class AcessoAgenteNegadoException extends RuntimeException {

    public AcessoAgenteNegadoException(String mensagem) {
        super(mensagem);
    }
}
