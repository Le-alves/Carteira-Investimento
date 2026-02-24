package br.edu.ufop.web.investments.usecase;

import br.edu.ufop.web.investments.exception.InvestmentValidationException;

import java.util.UUID;

/**
 * Use case para validação das regras de negócio na exclusão de investimentos.
 */
public class DeleteInvestmentUseCase {

    /**
     * Valida os dados de exclusão de um investimento.
     * 
     * @param id identificador do investimento
     * @throws InvestmentValidationException se alguma validação falhar
     */
    public static void validate(UUID id) {
        validateId(id);
    }

    /**
     * Valida se o ID do investimento é válido para exclusão.
     * 
     * @param id identificador a ser validado
     * @throws InvestmentValidationException se inválido
     */
    private static void validateId(UUID id) {
        if (id == null) {
            throw new InvestmentValidationException("ID do investimento para exclusão não pode ser nulo");
        }
    }
}