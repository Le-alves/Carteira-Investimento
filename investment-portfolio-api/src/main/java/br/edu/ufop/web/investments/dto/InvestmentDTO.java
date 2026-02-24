package br.edu.ufop.web.investments.dto;

import br.edu.ufop.web.investments.enums.InvestmentType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO para representação completa de um investimento.
 * Usado nas respostas GET /investments e outras consultas.
 * 
 * @param id identificador único do investimento
 * @param type tipo do investimento
 * @param symbol símbolo do ativo
 * @param quantity quantidade do ativo
 * @param purchasePrice preço de compra unitário
 * @param currentPrice preço atual de mercado
 * @param purchaseDate data da compra
 * @param totalInvested valor total investido (quantity * purchasePrice)
 * @param currentValue valor atual de mercado (quantity * currentPrice)
 * @param profitLoss lucro ou prejuízo (currentValue - totalInvested)
 * @param profitLossPercentage percentual de lucro ou prejuízo
 * @param createdAt data/hora de criação do registro
 * @param updatedAt data/hora da última atualização
 */
public record InvestmentDTO(
        UUID id,
        InvestmentType type,
        String symbol,
        BigDecimal quantity,
        BigDecimal purchasePrice,
        BigDecimal currentPrice,
        LocalDate purchaseDate,
        BigDecimal totalInvested,
        BigDecimal currentValue,
        BigDecimal profitLoss,
        BigDecimal profitLossPercentage,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}