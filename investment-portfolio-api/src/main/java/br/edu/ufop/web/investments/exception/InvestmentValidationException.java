package br.edu.ufop.web.investments.exception;

/**
 * Exceção customizada para validações de regras de negócio relacionadas a investimentos.
 * Segue o padrão UseCaseException identificado no workspace.
 */
public class InvestmentValidationException extends RuntimeException {

    public InvestmentValidationException(String message) {
        super(message);
    }

    public InvestmentValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}