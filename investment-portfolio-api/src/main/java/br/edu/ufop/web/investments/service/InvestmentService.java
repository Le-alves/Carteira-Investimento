package br.edu.ufop.web.investments.service;

import br.edu.ufop.web.investments.converter.InvestmentConverter;
import br.edu.ufop.web.investments.dto.*;
import br.edu.ufop.web.investments.entity.InvestmentEntity;
import br.edu.ufop.web.investments.enums.InvestmentType;
import br.edu.ufop.web.investments.exception.InvestmentValidationException;
import br.edu.ufop.web.investments.repository.IInvestmentRepository;
import br.edu.ufop.web.investments.usecase.CreateInvestmentUseCase;
import br.edu.ufop.web.investments.usecase.DeleteInvestmentUseCase;
import br.edu.ufop.web.investments.usecase.UpdateInvestmentUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.Optional; 

/**
 * Serviço responsável pela lógica de negócio relacionada a investimentos.
 * Orquestra os use cases, repositório e conversões entre camadas.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class InvestmentService {

    private final IInvestmentRepository investmentRepository;

    /**
     * Cria um novo investimento na carteira.
     * 
     * @param createDTO dados do investimento a ser criado
     * @return DTO do investimento criado
     * @throws InvestmentValidationException se os dados forem inválidos
     */
    @Transactional
    public InvestmentDTO createInvestment(CreateInvestmentDTO createDTO) {
        log.info("Criando novo investimento: tipo={}, símbolo={}", createDTO.type(), createDTO.symbol());
        
        // Validar regras de negócio
        CreateInvestmentUseCase.validate(
                createDTO.symbol(),
                createDTO.quantity(),
                createDTO.purchasePrice(),
                createDTO.purchaseDate()
        );
        
        // Converter DTO para entidade
        InvestmentEntity entity = InvestmentConverter.toEntity(createDTO);
        
        // Persistir no banco
        InvestmentEntity savedEntity = investmentRepository.save(entity);
        
        log.info("Investimento criado com sucesso: id={}", savedEntity.getId());
        
        // Converter entidade para DTO de resposta
        return InvestmentConverter.toDTO(savedEntity);
    }

    /**
     * Lista todos os investimentos ativos.
     * 
     * @return lista de investimentos
     */
    @Transactional(readOnly = true)
    public List<InvestmentDTO> getAllInvestments() {
        log.info("Listando todos os investimentos ativos");
        
        List<InvestmentEntity> entities = investmentRepository.findAllByActiveTrue();
        
        return entities.stream()
                .map(InvestmentConverter::toDTO)
                .toList();
    }

    /**
     * Lista investimentos de um tipo específico.
     * 
     * @param type tipo do investimento
     * @return lista de investimentos do tipo especificado
     */
    @Transactional(readOnly = true)
    public List<InvestmentDTO> getInvestmentsByType(InvestmentType type) {
        log.info("Listando investimentos por tipo: {}", type);
        
        List<InvestmentEntity> entities = investmentRepository.findByTypeAndActiveTrue(type);
        
        return entities.stream()
                .map(InvestmentConverter::toDTO)
                .toList();
    }

    /**
     * Busca um investimento específico por ID.
     * 
     * @param id identificador do investimento
     * @return DTO do investimento encontrado
     * @throws InvestmentValidationException se o investimento não for encontrado
     */
    @Transactional(readOnly = true)
    public InvestmentDTO getInvestmentById(UUID id) {
        log.info("Buscando investimento por ID: {}", id);
        
        InvestmentEntity entity = investmentRepository
                .findByIdAndActiveTrue(id)
                .orElseThrow(() -> {
                    log.error("Investimento não encontrado: id={}", id);
                    return new InvestmentValidationException("Investimento não encontrado: " + id);
                });
        
        return InvestmentConverter.toDTO(entity);
    }

    /**
     * Atualiza um investimento existente.
     * 
     * @param id identificador do investimento
     * @param updateDTO novos dados do investimento
     * @return DTO do investimento atualizado
     * @throws InvestmentValidationException se o investimento não for encontrado ou dados inválidos
     */
    @Transactional
    public InvestmentDTO updateInvestment(UUID id, UpdateInvestmentDTO updateDTO) {
        log.info("Atualizando investimento: id={}", id);
        
        // Validar regras de negócio
        UpdateInvestmentUseCase.validate(
                id,
                updateDTO.symbol(),
                updateDTO.quantity(),
                updateDTO.purchasePrice(),
                updateDTO.purchaseDate()
        );
        
        // Buscar investimento existente
        InvestmentEntity existingEntity = investmentRepository
                .findByIdAndActiveTrue(id)
                .orElseThrow(() -> new InvestmentValidationException(
                        "Investimento não encontrado ou inativo: " + id));
        
        // Atualizar entidade com novos dados
        InvestmentEntity updatedEntity = InvestmentConverter.updateEntity(existingEntity, updateDTO);
        
        // Persistir alterações
        InvestmentEntity savedEntity = investmentRepository.save(updatedEntity);
        
        log.info("Investimento atualizado com sucesso: id={}", savedEntity.getId());
        
        return InvestmentConverter.toDTO(savedEntity);
    }

    /**
     * Remove um investimento da carteira (soft delete).
     * 
     * @param id identificador do investimento
     * @throws InvestmentValidationException se o investimento não for encontrado
     */
    @Transactional
    public void deleteInvestment(UUID id) {
        log.info("Removendo investimento: id={}", id);
        
        // Validar regras de negócio
        DeleteInvestmentUseCase.validate(id);
        
        // Buscar investimento existente
        InvestmentEntity entity = investmentRepository
                .findByIdAndActiveTrue(id)
                .orElseThrow(() -> new InvestmentValidationException(
                        "Investimento não encontrado ou já inativo: " + id));
        
        // Realizar soft delete
        entity.softDelete();
        investmentRepository.save(entity);
        
        log.info("Investimento removido com sucesso: id={}", id);
    }

    /**
     * Atualiza o preço atual de mercado de um investimento.
     * Permite simular mudanças no valor do ativo para cálculo de lucro/prejuízo.
     * 
     * @param id identificador do investimento
     * @param updateMarketPriceDTO dados do novo preço de mercado
     * @return DTO do investimento atualizado
     * @throws InvestmentValidationException se o investimento não for encontrado
     */
    @Transactional
    public InvestmentDTO updateMarketPrice(UUID id, UpdateMarketPriceDTO updateMarketPriceDTO) {
        log.info("Atualizando preço de mercado: id={}, novoPreço={}", id, updateMarketPriceDTO.currentPrice());
        
        // Buscar investimento existente
        InvestmentEntity entity = investmentRepository
                .findByIdAndActiveTrue(id)
                .orElseThrow(() -> new InvestmentValidationException(
                        "Investimento não encontrado ou inativo: " + id));
        
        // Atualizar preço atual
        entity.setCurrentPrice(updateMarketPriceDTO.currentPrice());
        
        // Persistir alterações
        InvestmentEntity savedEntity = investmentRepository.save(entity);
        
        log.info("Preço de mercado atualizado com sucesso: id={}, lucro/prejuízo={}", 
                savedEntity.getId(), savedEntity.getProfitLoss());
        
        return InvestmentConverter.toDTO(savedEntity);
    }

    /**
     * Gera resumo da carteira de investimentos.
     * 
     * @return DTO com resumo da carteira
     */
    @Transactional(readOnly = true)
    public PortfolioSummaryDTO getPortfolioSummary() {
        
        // Calcular valor total investido
        BigDecimal totalInvested = Optional.ofNullable(investmentRepository.calculateTotalInvested())
                .orElse(BigDecimal.ZERO);
        
        // Calcular valor atual total de mercado
        BigDecimal totalCurrentValue = Optional.ofNullable(investmentRepository.calculateTotalCurrentValue())
                .orElse(BigDecimal.ZERO);
        
        // Calcular lucro/prejuízo total
        BigDecimal totalProfitLoss = Optional.ofNullable(investmentRepository.calculateTotalProfitLoss())
                .orElse(BigDecimal.ZERO);
        
        // Calcular percentual de lucro/prejuízo
        BigDecimal totalProfitLossPercentage = BigDecimal.ZERO;
        if (totalInvested.compareTo(BigDecimal.ZERO) > 0) {
            totalProfitLossPercentage = totalProfitLoss
                    .multiply(BigDecimal.valueOf(100))
                    .divide(totalInvested, 4, RoundingMode.HALF_UP);
        }
        
        // Calcular total por tipo
        Map<InvestmentType, BigDecimal> totalByType = new HashMap<>();
        for (InvestmentType type : InvestmentType.values()) {
            BigDecimal typeTotal = Optional.ofNullable(investmentRepository.calculateTotalInvestedByType(type))
                    .orElse(BigDecimal.ZERO);
            if (typeTotal.compareTo(BigDecimal.ZERO) > 0) {
                totalByType.put(type, typeTotal);
            }
        }
        
        // Contar número total de ativos
        Long assetCount = investmentRepository.countByActiveTrue();
        
        log.info("Resumo da carteira gerado: total={}, atual={}, lucro={}, ativos={}", 
                totalInvested, totalCurrentValue, totalProfitLoss, assetCount);
        
        return InvestmentConverter.toPortfolioSummaryDTO(
                totalInvested, totalCurrentValue, totalProfitLoss, 
                totalProfitLossPercentage, totalByType, assetCount);
    }
}