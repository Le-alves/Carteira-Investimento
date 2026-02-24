package br.edu.ufop.web.investments.repository;

import br.edu.ufop.web.investments.entity.InvestmentEntity;
import br.edu.ufop.web.investments.enums.InvestmentType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
@DisplayName("Investment Repository - Profit/Loss Calculation Tests")
class IInvestmentRepositoryProfitLossTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private IInvestmentRepository investmentRepository;

    @Test
    @DisplayName("Should calculate total current value using current prices when available")
    void testCalculateTotalCurrentValue_WithCurrentPrices() {
        // Given
        InvestmentEntity investment1 = InvestmentEntity.builder()
                .type(InvestmentType.ACAO)
                .symbol("PETR4")
                .quantity(BigDecimal.valueOf(100))
                .purchasePrice(BigDecimal.valueOf(25.50))
                .currentPrice(BigDecimal.valueOf(28.75))
                .purchaseDate(LocalDate.now().minusDays(30))
                .active(true)
                .build();

        InvestmentEntity investment2 = InvestmentEntity.builder()
                .type(InvestmentType.CRIPTO)
                .symbol("BTC")
                .quantity(BigDecimal.valueOf(0.5))
                .purchasePrice(BigDecimal.valueOf(200000.00))
                .currentPrice(BigDecimal.valueOf(220000.00))
                .purchaseDate(LocalDate.now().minusDays(15))
                .active(true)
                .build();

        entityManager.persistAndFlush(investment1);
        entityManager.persistAndFlush(investment2);

        // When
        BigDecimal totalCurrentValue = investmentRepository.calculateTotalCurrentValue();

        // Then
        // Expected: (100 * 28.75) + (0.5 * 220000.00) = 2875.00 + 110000.00 = 112875.00
        assertThat(totalCurrentValue).isEqualByComparingTo(BigDecimal.valueOf(112875.00));
    }

    @Test
    @DisplayName("Should calculate total current value using purchase prices when current prices are null")
    void testCalculateTotalCurrentValue_WithoutCurrentPrices() {
        // Given
        InvestmentEntity investment1 = InvestmentEntity.builder()
                .type(InvestmentType.ACAO)
                .symbol("VALE3")
                .quantity(BigDecimal.valueOf(50))
                .purchasePrice(BigDecimal.valueOf(75.00))
                .currentPrice(null) // No current price
                .purchaseDate(LocalDate.now().minusDays(20))
                .active(true)
                .build();

        InvestmentEntity investment2 = InvestmentEntity.builder()
                .type(InvestmentType.FUNDO)
                .symbol("FUND01")
                .quantity(BigDecimal.valueOf(100))
                .purchasePrice(BigDecimal.valueOf(15.25))
                .currentPrice(null) // No current price
                .purchaseDate(LocalDate.now().minusDays(10))
                .active(true)
                .build();

        entityManager.persistAndFlush(investment1);
        entityManager.persistAndFlush(investment2);

        // When
        BigDecimal totalCurrentValue = investmentRepository.calculateTotalCurrentValue();

        // Then
        // Expected: (50 * 75.00) + (100 * 15.25) = 3750.00 + 1525.00 = 5275.00
        assertThat(totalCurrentValue).isEqualByComparingTo(BigDecimal.valueOf(5275.00));
    }

    @Test
    @DisplayName("Should calculate total profit/loss correctly with mixed scenarios")
    void testCalculateTotalProfitLoss_MixedScenarios() {
        // Given
        // Investment with profit
        InvestmentEntity profitInvestment = InvestmentEntity.builder()
                .type(InvestmentType.ACAO)
                .symbol("ITUB4")
                .quantity(BigDecimal.valueOf(200))
                .purchasePrice(BigDecimal.valueOf(30.00))
                .currentPrice(BigDecimal.valueOf(35.00))
                .purchaseDate(LocalDate.now().minusDays(60))
                .active(true)
                .build();

        // Investment with loss
        InvestmentEntity lossInvestment = InvestmentEntity.builder()
                .type(InvestmentType.CRIPTO)
                .symbol("ETH")
                .quantity(BigDecimal.valueOf(2.0))
                .purchasePrice(BigDecimal.valueOf(12000.00))
                .currentPrice(BigDecimal.valueOf(10500.00))
                .purchaseDate(LocalDate.now().minusDays(45))
                .active(true)
                .build();

        // Investment without current price (no profit/loss)
        InvestmentEntity noCurrentPrice = InvestmentEntity.builder()
                .type(InvestmentType.RENDA_FIXA)
                .symbol("LCI01")
                .quantity(BigDecimal.valueOf(1.0))
                .purchasePrice(BigDecimal.valueOf(10000.00))
                .currentPrice(null)
                .purchaseDate(LocalDate.now().minusDays(30))
                .active(true)
                .build();

        entityManager.persistAndFlush(profitInvestment);
        entityManager.persistAndFlush(lossInvestment);
        entityManager.persistAndFlush(noCurrentPrice);

        // When
        BigDecimal totalProfitLoss = investmentRepository.calculateTotalProfitLoss();

        // Then
        // Profit: (35.00 - 30.00) * 200 = 1000.00
        // Loss: (10500.00 - 12000.00) * 2.0 = -3000.00
        // No change: (10000.00 - 10000.00) * 1.0 = 0.00
        // Total: 1000.00 + (-3000.00) + 0.00 = -2000.00
        assertThat(totalProfitLoss).isEqualByComparingTo(BigDecimal.valueOf(-2000.00));
    }

    @Test
    @DisplayName("Should return zero for empty portfolio")
    void testCalculations_EmptyPortfolio() {
        // Given - empty database

        // When
        BigDecimal totalCurrentValue = investmentRepository.calculateTotalCurrentValue();
        BigDecimal totalProfitLoss = investmentRepository.calculateTotalProfitLoss();

        // Then
        assertThat(totalCurrentValue).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(totalProfitLoss).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    @DisplayName("Should ignore inactive investments in calculations")
    void testCalculations_IgnoreInactiveInvestments() {
        // Given
        InvestmentEntity activeInvestment = InvestmentEntity.builder()
                .type(InvestmentType.ACAO)
                .symbol("MGLU3")
                .quantity(BigDecimal.valueOf(100))
                .purchasePrice(BigDecimal.valueOf(20.00))
                .currentPrice(BigDecimal.valueOf(25.00))
                .purchaseDate(LocalDate.now().minusDays(30))
                .active(true)
                .build();

        InvestmentEntity inactiveInvestment = InvestmentEntity.builder()
                .type(InvestmentType.ACAO)
                .symbol("OIBR3")
                .quantity(BigDecimal.valueOf(500))
                .purchasePrice(BigDecimal.valueOf(10.00))
                .currentPrice(BigDecimal.valueOf(15.00))
                .purchaseDate(LocalDate.now().minusDays(90))
                .active(false) // Inactive
                .build();

        entityManager.persistAndFlush(activeInvestment);
        entityManager.persistAndFlush(inactiveInvestment);

        // When
        BigDecimal totalCurrentValue = investmentRepository.calculateTotalCurrentValue();
        BigDecimal totalProfitLoss = investmentRepository.calculateTotalProfitLoss();

        // Then
        // Should only consider active investment: 100 * 25.00 = 2500.00
        assertThat(totalCurrentValue).isEqualByComparingTo(BigDecimal.valueOf(2500.00));
        // Profit only from active: (25.00 - 20.00) * 100 = 500.00
        assertThat(totalProfitLoss).isEqualByComparingTo(BigDecimal.valueOf(500.00));
    }

    @Test
    @DisplayName("Should handle large decimal values correctly")
    void testCalculations_LargeDecimalValues() {
        // Given - Using values compatible with column precision (scale = 2 for prices)
        InvestmentEntity largeInvestment = InvestmentEntity.builder()
                .type(InvestmentType.CRIPTO)
                .symbol("BTC")
                .quantity(new BigDecimal("10.123456"))  // 6 decimal places (ok)
                .purchasePrice(new BigDecimal("45000.78"))  // 2 decimal places (matches column scale)
                .currentPrice(new BigDecimal("48500.12"))   // 2 decimal places (matches column scale)
                .purchaseDate(LocalDate.now().minusDays(14))
                .active(true)
                .build();

        entityManager.persistAndFlush(largeInvestment);

        // When
        BigDecimal totalCurrentValue = investmentRepository.calculateTotalCurrentValue();
        BigDecimal totalProfitLoss = investmentRepository.calculateTotalProfitLoss();

        // Then
        assertThat(totalCurrentValue).isNotNull();
        assertThat(totalProfitLoss).isNotNull();
        
        // Verify calculations are performed with precision matching database constraints
        BigDecimal expectedCurrentValue = largeInvestment.getQuantity()
                .multiply(largeInvestment.getCurrentPrice());
        BigDecimal expectedProfitLoss = largeInvestment.getQuantity()
                .multiply(largeInvestment.getCurrentPrice().subtract(largeInvestment.getPurchasePrice()));
        
        assertThat(totalCurrentValue).isEqualByComparingTo(expectedCurrentValue);
        assertThat(totalProfitLoss).isEqualByComparingTo(expectedProfitLoss);
    }
}