package br.edu.ufop.web.investments.repository;

import br.edu.ufop.web.investments.entity.InvestmentEntity;
import br.edu.ufop.web.investments.enums.InvestmentType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Interface de acesso a dados para entidades de investimento.
 * Segue o padrão Repository do Spring Data JPA.
 * Fornece métodos de consulta customizados para operações de negócio.
 */
@Repository
public interface IInvestmentRepository extends JpaRepository<InvestmentEntity, UUID> {
    
    /**
     * Encontra todos os investimentos ativos.
     * 
     * @return lista de investimentos ativos
     */
    List<InvestmentEntity> findAllByActiveTrue();
    
    /**
     * Encontra investimento por ID apenas se estiver ativo.
     * 
     * @param id identificador do investimento
     * @return Optional contendo o investimento se encontrado e ativo
     */
    Optional<InvestmentEntity> findByIdAndActiveTrue(UUID id);
    
    /**
     * Encontra todos os investimentos ativos de um tipo específico.
     * 
     * @param type tipo do investimento
     * @return lista de investimentos do tipo especificado
     */
    List<InvestmentEntity> findByTypeAndActiveTrue(InvestmentType type);
    
    /**
     * Encontra investimentos por símbolo (ativos).
     * 
     * @param symbol símbolo do ativo
     * @return lista de investimentos com o símbolo especificado
     */
    List<InvestmentEntity> findBySymbolIgnoreCaseAndActiveTrue(String symbol);
    
    /**
     * Calcula o valor total investido em todos os ativos ativos.
     * 
     * @return valor total investido
     */
    @Query("SELECT COALESCE(SUM(i.quantity * i.purchasePrice), 0.0) FROM InvestmentEntity i WHERE i.active = true")
    BigDecimal calculateTotalInvested();
    
    /**
     * Calcula o valor total investido por tipo de investimento.
     * 
     * @param type tipo do investimento
     * @return valor total investido no tipo especificado
     */
    @Query("SELECT COALESCE(SUM(i.quantity * i.purchasePrice), 0.0) FROM InvestmentEntity i WHERE i.type = :type AND i.active = true")
    BigDecimal calculateTotalInvestedByType(@Param("type") InvestmentType type);
    
    /**
     * Calcula o valor atual total de mercado de todos os ativos ativos.
     * Se não houver preço atual, usa o preço de compra.
     * 
     * @return valor atual total de mercado
     */
    @Query("SELECT COALESCE(SUM(i.quantity * COALESCE(i.currentPrice, i.purchasePrice)), 0.0) FROM InvestmentEntity i WHERE i.active = true")
    BigDecimal calculateTotalCurrentValue();
    
    /**
     * Calcula o lucro ou prejuízo total da carteira.
     * 
     * @return diferença entre valor atual total e valor investido total
     */
    @Query("SELECT COALESCE(SUM(i.quantity * COALESCE(i.currentPrice, i.purchasePrice)) - SUM(i.quantity * i.purchasePrice), 0.0) FROM InvestmentEntity i WHERE i.active = true")
    BigDecimal calculateTotalProfitLoss();
    
    /**
     * Conta o número total de ativos ativos na carteira.
     * 
     * @return número de investimentos ativos
     */
    long countByActiveTrue();
    
    /**
     * Conta o número de investimentos ativos por tipo.
     * 
     * @param type tipo do investimento
     * @return número de investimentos do tipo especificado
     */
    long countByTypeAndActiveTrue(InvestmentType type);
    
    /**
     * Verifica se existe algum investimento com o símbolo especificado (ativo).
     * 
     * @param symbol símbolo a verificar
     * @return true se existir investimento com o símbolo
     */
    boolean existsBySymbolIgnoreCaseAndActiveTrue(String symbol);
}