package br.edu.ufop.web.investments.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * DTO para atualização do preço atual de mercado de um investimento.
 * Permite simular mudanças nos valores de mercado para cálculo de lucro/prejuízo.
 */
public record UpdateMarketPriceDTO(
        
        @JsonProperty("currentPrice")
        @NotNull(message = "Preço atual é obrigatório")
        @DecimalMin(value = "0.0", inclusive = false, message = "Preço atual deve ser maior que zero")
        @Digits(integer = 13, fraction = 2, message = "Preço atual deve ter no máximo 13 dígitos inteiros e 2 decimais")
        BigDecimal currentPrice
) {
}