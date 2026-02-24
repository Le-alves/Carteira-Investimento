package br.edu.ufop.web.investments.dto;

import br.edu.ufop.web.investments.enums.InvestmentType;

import java.math.BigDecimal;
import java.util.Map;

/**
 * DTO para resumo da carteira de investimentos.
 * Usado na resposta GET /investments/summary.
 * 
 * @param totalInvested valor total investido em todos os ativos
 * @param totalCurrentValue valor atual total de mercado da carteira
 * @param totalProfitLoss lucro ou prejuízo total da carteira
 * @param totalProfitLossPercentage percentual de lucro ou prejuízo da carteira
 * @param totalByType mapa com valor total por tipo de investimento
 * @param assetCount número total de ativos na carteira
 */
public record PortfolioSummaryDTO(
        BigDecimal totalInvested,
        BigDecimal totalCurrentValue,
        BigDecimal totalProfitLoss,
        BigDecimal totalProfitLossPercentage,
        Map<InvestmentType, BigDecimal> totalByType,
        Long assetCount
) {}