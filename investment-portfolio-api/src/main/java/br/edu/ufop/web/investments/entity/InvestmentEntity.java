package br.edu.ufop.web.investments.entity;

import br.edu.ufop.web.investments.enums.InvestmentType;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entidade JPA que representa um investimento na carteira.
 * Responsável pela persistência dos dados no banco PostgreSQL.
 * Segue o padrão de auditoria com campos de controle.
 */
@Entity
@Table(name = "tb_investments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InvestmentEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Enumerated(EnumType.ORDINAL)
    @Column(name = "type", nullable = false)
    private InvestmentType type;

    @Column(name = "symbol", nullable = false, length = 20)
    private String symbol;

    @Column(name = "quantity", nullable = false, precision = 15, scale = 6)
    private BigDecimal quantity;

    @Column(name = "purchase_price", nullable = false, precision = 15, scale = 2)
    private BigDecimal purchasePrice;

    @Column(name = "current_price", precision = 15, scale = 2)
    private BigDecimal currentPrice;

    @Column(name = "purchase_date", nullable = false)
    private LocalDate purchaseDate;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "active", nullable = false, columnDefinition = "boolean default true")
    private Boolean active;

    /**
     * Método executado antes de persistir a entidade.
     * Define os timestamps de criação e atualização.
     */
    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
        if (this.active == null) {
            this.active = true;
        }
    }

    /**
     * Método executado antes de atualizar a entidade.
     * Atualiza apenas o timestamp de atualização.
     */
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Calcula o valor total investido neste ativo.
     * 
     * @return valor total (quantidade * preço de compra)
     */
    public BigDecimal getTotalInvested() {
        if (quantity == null || purchasePrice == null) {
            return BigDecimal.ZERO;
        }
        return quantity.multiply(purchasePrice);
    }

    /**
     * Calcula o valor atual de mercado do ativo.
     * 
     * @return valor atual (quantidade * preço atual) ou valor investido se não há preço atual
     */
    public BigDecimal getCurrentValue() {
        if (quantity == null) {
            return BigDecimal.ZERO;
        }
        // Se não há preço atual, retorna o valor investido
        BigDecimal priceToUse = currentPrice != null ? currentPrice : purchasePrice;
        if (priceToUse == null) {
            return BigDecimal.ZERO;
        }
        return quantity.multiply(priceToUse);
    }

    /**
     * Calcula o lucro ou prejuízo do investimento.
     * 
     * @return diferença entre valor atual e valor investido
     */
    public BigDecimal getProfitLoss() {
        return getCurrentValue().subtract(getTotalInvested());
    }

    /**
     * Calcula o percentual de lucro ou prejuízo.
     * 
     * @return percentual (lucro/prejuízo / valor investido) * 100
     */
    public BigDecimal getProfitLossPercentage() {
        BigDecimal totalInvested = getTotalInvested();
        if (totalInvested.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return getProfitLoss()
                .multiply(BigDecimal.valueOf(100))
                .divide(totalInvested, 4, RoundingMode.HALF_UP);
    }

    /**
     * Verifica se o investimento está ativo.
     * 
     * @return true se ativo, false caso contrário
     */
    public boolean isActive() {
        return active != null && active;
    }

    /**
     * Realiza exclusão lógica do investimento.
     */
    public void softDelete() {
        this.active = false;
        this.updatedAt = LocalDateTime.now();
    }
}