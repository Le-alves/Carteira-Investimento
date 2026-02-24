package br.edu.ufop.web.investments.dto;

import br.edu.ufop.web.investments.enums.InvestmentType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO para atualização de investimento existente.
 * Usado nas requisições PUT /investments/{id}.
 * 
 * @param type tipo do investimento (obrigatório)
 * @param symbol símbolo do ativo (obrigatório, máximo 20 caracteres)
 * @param quantity quantidade (obrigatório, positivo, máximo 15 dígitos)
 * @param purchasePrice preço de compra (obrigatório, positivo, 2 decimais)
 * @param purchaseDate data de compra (obrigatório, não futura)
 */
public record UpdateInvestmentDTO(
        
        @NotNull(message = "Tipo do investimento é obrigatório")
        InvestmentType type,
        
        @NotBlank(message = "Símbolo do ativo é obrigatório")
        @Size(max = 20, message = "Símbolo não pode exceder 20 caracteres")
        @Pattern(regexp = "^[A-Za-z0-9._-]+$", message = "Símbolo contém caracteres inválidos")
        String symbol,
        
        @NotNull(message = "Quantidade é obrigatória")
        @DecimalMin(value = "0.0", inclusive = false, message = "Quantidade deve ser maior que zero")
        @Digits(integer = 15, fraction = 6, message = "Quantidade excede precisão permitida (15 dígitos, 6 decimais)")
        BigDecimal quantity,
        
        @NotNull(message = "Preço de compra é obrigatório")
        @DecimalMin(value = "0.0", inclusive = false, message = "Preço deve ser maior que zero")
        @Digits(integer = 13, fraction = 2, message = "Preço excede precisão permitida (15 dígitos, 2 decimais)")
        BigDecimal purchasePrice,
        
        @NotNull(message = "Data de compra é obrigatória")
        @PastOrPresent(message = "Data de compra não pode ser futura")
        LocalDate purchaseDate
        
) {}