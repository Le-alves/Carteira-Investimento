package br.edu.ufop.web.investments.converter;

import br.edu.ufop.web.investments.dto.CreateInvestmentDTO;
import br.edu.ufop.web.investments.dto.InvestmentDTO;
import br.edu.ufop.web.investments.dto.PortfolioSummaryDTO;
import br.edu.ufop.web.investments.dto.UpdateInvestmentDTO;
import br.edu.ufop.web.investments.entity.InvestmentEntity;
import br.edu.ufop.web.investments.enums.InvestmentType;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Conversor estático para transformações entre entidades, DTOs e objetos de domínio.
 * Segue o padrão Converter identificado no workspace.
 */
public class InvestmentConverter {

    /**
     * Converte CreateInvestmentDTO para InvestmentEntity.
     * Usado na criação de novos investimentos.
     * 
     * @param dto DTO de criação
     * @return entidade JPA configurada
     */
    public static InvestmentEntity toEntity(CreateInvestmentDTO dto) {
        if (dto == null) {
            return null;
        }
        
        return InvestmentEntity.builder()
                .type(dto.type())
                .symbol(dto.symbol().trim().toUpperCase())
                .quantity(dto.quantity())
                .purchasePrice(dto.purchasePrice())
                .purchaseDate(dto.purchaseDate())
                .active(true)
                .build();
    }
    
    /**
     * Atualiza InvestmentEntity existente com dados do UpdateInvestmentDTO.
     * Usado na atualização de investimentos.
     * 
     * @param entity entidade existente
     * @param dto DTO de atualização
     * @return entidade atualizada
     */
    public static InvestmentEntity updateEntity(InvestmentEntity entity, UpdateInvestmentDTO dto) {
        if (entity == null || dto == null) {
            return entity;
        }
        
        entity.setType(dto.type());
        entity.setSymbol(dto.symbol().trim().toUpperCase());
        entity.setQuantity(dto.quantity());
        entity.setPurchasePrice(dto.purchasePrice());
        entity.setPurchaseDate(dto.purchaseDate());
        
        return entity;
    }
    
    /**
     * Converte InvestmentEntity para InvestmentDTO.
     * Usado nas consultas de investimentos.
     * 
     * @param entity entidade JPA
     * @return DTO de resposta
     */
    public static InvestmentDTO toDTO(InvestmentEntity entity) {
        if (entity == null) {
            return null;
        }
        
        return new InvestmentDTO(
                entity.getId(),
                entity.getType(),
                entity.getSymbol(),
                entity.getQuantity(),
                entity.getPurchasePrice(),
                entity.getCurrentPrice(),
                entity.getPurchaseDate(),
                entity.getTotalInvested(),
                entity.getCurrentValue(),
                entity.getProfitLoss(),
                entity.getProfitLossPercentage(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
    
    /**
     * Cria PortfolioSummaryDTO com dados agregados.
     * Usado no endpoint de resumo da carteira.
     * 
     * @param totalInvested valor total investido
     * @param totalCurrentValue valor atual total de mercado
     * @param totalProfitLoss lucro ou prejuízo total
     * @param totalProfitLossPercentage percentual de lucro ou prejuízo
     * @param totalByType mapa com totais por tipo
     * @param assetCount número de ativos
     * @return DTO de resumo da carteira
     */
    public static PortfolioSummaryDTO toPortfolioSummaryDTO(
            BigDecimal totalInvested,
            BigDecimal totalCurrentValue,
            BigDecimal totalProfitLoss,
            BigDecimal totalProfitLossPercentage,
            Map<InvestmentType, BigDecimal> totalByType,
            Long assetCount) {
        
        return new PortfolioSummaryDTO(
                totalInvested != null ? totalInvested : BigDecimal.ZERO,
                totalCurrentValue != null ? totalCurrentValue : BigDecimal.ZERO,
                totalProfitLoss != null ? totalProfitLoss : BigDecimal.ZERO,
                totalProfitLossPercentage != null ? totalProfitLossPercentage : BigDecimal.ZERO,
                totalByType != null ? totalByType : Map.of(),
                assetCount != null ? assetCount : 0L
        );
    }
}