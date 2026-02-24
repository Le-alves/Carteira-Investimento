package br.edu.ufop.web.investments.usecase;

import br.edu.ufop.web.investments.exception.InvestmentValidationException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Use case para validação das regras de negócio na atualização de investimentos.
 */
public class UpdateInvestmentUseCase {

    /**
     * Valida os dados de atualização de um investimento.
     * 
     * @param id identificador do investimento
     * @param symbol símbolo do ativo
     * @param quantity quantidade do ativo
     * @param purchasePrice preço de compra
     * @param purchaseDate data de compra
     * @throws InvestmentValidationException se alguma validação falhar
     */
    public static void validate(UUID id, String symbol, BigDecimal quantity,
                              BigDecimal purchasePrice, LocalDate purchaseDate) {
        
        validateId(id);
        
        // Reutilizar validações do CreateInvestmentUseCase
        CreateInvestmentUseCase.validate(symbol, quantity, purchasePrice, purchaseDate);
    }

    /**
     * Valida se o ID do investimento é válido.
     * 
     * @param id identificador a ser validado
     * @throws InvestmentValidationException se inválido
     */
    private static void validateId(UUID id) {
        if (id == null) {
            throw new InvestmentValidationException("ID do investimento não pode ser nulo");
        }
    }
}