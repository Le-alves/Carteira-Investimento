package br.edu.ufop.web.investments.usecase;

import br.edu.ufop.web.investments.exception.InvestmentValidationException;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Use case para validação das regras de negócio na criação de investimentos.
 * Contém todas as validações necessárias antes da persistência.
 */
public class CreateInvestmentUseCase {

    /**
     * Valida os dados de criação de um novo investimento.
     * 
     * @param symbol símbolo do ativo
     * @param quantity quantidade do ativo
     * @param purchasePrice preço de compra
     * @param purchaseDate data de compra
     * @throws InvestmentValidationException se alguma validação falhar
     */
    public static void validate(String symbol, BigDecimal quantity, 
                              BigDecimal purchasePrice, LocalDate purchaseDate) {
        
        validateSymbol(symbol);
        validateQuantity(quantity);
        validatePurchasePrice(purchasePrice);
        validatePurchaseDate(purchaseDate);
    }

    /**
     * Valida se o símbolo do ativo é válido.
     * 
     * @param symbol símbolo a ser validado
     * @throws InvestmentValidationException se inválido
     */
    private static void validateSymbol(String symbol) {
        if (symbol == null || symbol.trim().isEmpty()) {
            throw new InvestmentValidationException("Símbolo do ativo não pode ser nulo ou vazio");
        }
        
        if (symbol.trim().length() > 20) {
            throw new InvestmentValidationException("Símbolo do ativo não pode exceder 20 caracteres");
        }
        
        // Validar formato do símbolo (apenas letras, números e alguns símbolos especiais)
        if (!symbol.trim().matches("^[A-Za-z0-9._-]+$")) {
            throw new InvestmentValidationException("Símbolo do ativo contém caracteres inválidos");
        }
    }

    /**
     * Valida se a quantidade é válida.
     * 
     * @param quantity quantidade a ser validada
     * @throws InvestmentValidationException se inválida
     */
    private static void validateQuantity(BigDecimal quantity) {
        if (quantity == null) {
            throw new InvestmentValidationException("Quantidade não pode ser nula");
        }
        
        if (quantity.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvestmentValidationException("Quantidade deve ser maior que zero");
        }
        
        // Verificar se não excede o limite de precisão (15 dígitos totais, 6 decimais)
        if (quantity.precision() > 15) {
            throw new InvestmentValidationException("Quantidade excede o limite de precisão permitido");
        }
    }

    /**
     * Valida se o preço de compra é válido.
     * 
     * @param purchasePrice preço a ser validado
     * @throws InvestmentValidationException se inválido
     */
    private static void validatePurchasePrice(BigDecimal purchasePrice) {
        if (purchasePrice == null) {
            throw new InvestmentValidationException("Preço de compra não pode ser nulo");
        }
        
        if (purchasePrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvestmentValidationException("Preço de compra deve ser maior que zero");
        }
        
        // Verificar se não excede o limite de precisão (15 dígitos totais, 2 decimais)
        if (purchasePrice.scale() > 2) {
            throw new InvestmentValidationException("Preço de compra não pode ter mais de 2 casas decimais");
        }
        
        if (purchasePrice.precision() > 15) {
            throw new InvestmentValidationException("Preço de compra excede o limite de precisão permitido");
        }
    }

    /**
     * Valida se a data de compra é válida.
     * 
     * @param purchaseDate data a ser validada
     * @throws InvestmentValidationException se inválida
     */
    private static void validatePurchaseDate(LocalDate purchaseDate) {
        if (purchaseDate == null) {
            throw new InvestmentValidationException("Data de compra não pode ser nula");
        }
        
        LocalDate today = LocalDate.now();
        if (purchaseDate.isAfter(today)) {
            throw new InvestmentValidationException("Data de compra não pode ser futura");
        }
        
        // Validar se a data não é muito antiga (ex: mais de 50 anos atrás)
        LocalDate minimumDate = today.minusYears(50);
        if (purchaseDate.isBefore(minimumDate)) {
            throw new InvestmentValidationException("Data de compra não pode ser anterior a " + minimumDate);
        }
    }
}