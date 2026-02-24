package br.edu.ufop.web.investments.entity;

import br.edu.ufop.web.investments.enums.InvestmentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.*;

@DisplayName("Investment Entity - Profit/Loss Calculation Tests")
class InvestmentEntityProfitLossTest {

    private InvestmentEntity investment;

    @BeforeEach
    void setUp() {
        investment = InvestmentEntity.builder()
                .type(InvestmentType.ACAO)
                .symbol("PETR4")
                .quantity(BigDecimal.valueOf(100))
                .purchasePrice(BigDecimal.valueOf(25.50))
                .purchaseDate(LocalDate.now().minusDays(30))
                .active(true)
                .build();
    }

    @Test
    @DisplayName("Should calculate current value using current price when available")
    void testGetCurrentValue_WithCurrentPrice() {
 
        investment.setCurrentPrice(BigDecimal.valueOf(28.75));
        

        BigDecimal currentValue = investment.getCurrentValue();
        
        assertThat(currentValue).isEqualByComparingTo(new BigDecimal("2875.00"));
    }

    @Test
    @DisplayName("Should calculate current value using purchase price when current price is null")
    void testGetCurrentValue_WithoutCurrentPrice() {
        investment.setCurrentPrice(null);
        
        BigDecimal currentValue = investment.getCurrentValue();
        
        assertThat(currentValue).isEqualTo(BigDecimal.valueOf(2550.00)); // 100 * 25.50
    }

    @Test
    @DisplayName("Should calculate profit when current price is higher than purchase price")
    void testGetProfitLoss_Profit() {
        investment.setCurrentPrice(BigDecimal.valueOf(28.75));
        
        BigDecimal profitLoss = investment.getProfitLoss();
        
        assertThat(profitLoss).isEqualByComparingTo(new BigDecimal("325.00")); // (28.75 - 25.50) * 100
    }

    @Test
    @DisplayName("Should calculate loss when current price is lower than purchase price")
    void testGetProfitLoss_Loss() {
        investment.setCurrentPrice(BigDecimal.valueOf(22.10));
        
        BigDecimal profitLoss = investment.getProfitLoss();
        
        assertThat(profitLoss).isEqualTo(BigDecimal.valueOf(-340.00)); // (22.10 - 25.50) * 100
    }

    @Test
    @DisplayName("Should calculate zero profit/loss when current price equals purchase price")
    void testGetProfitLoss_NoChange() {
        investment.setCurrentPrice(BigDecimal.valueOf(25.50));
        
        BigDecimal profitLoss = investment.getProfitLoss();
        
        assertThat(profitLoss).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    @DisplayName("Should calculate zero profit/loss when current price is null")
    void testGetProfitLoss_NullCurrentPrice() {
        
        investment.setCurrentPrice(null);
        
      
        BigDecimal profitLoss = investment.getProfitLoss();
        

        assertThat(profitLoss).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    @DisplayName("Should calculate positive percentage for profit")
    void testGetProfitLossPercentage_Profit() {
      
        investment.setCurrentPrice(BigDecimal.valueOf(28.75)); // +12.75% profit
        
        
        BigDecimal percentage = investment.getProfitLossPercentage();

        assertThat(percentage).isEqualByComparingTo(BigDecimal.valueOf(12.7451)); // Rounded to 4 decimals
    }

    @Test
    @DisplayName("Should calculate negative percentage for loss")
    void testGetProfitLossPercentage_Loss() {
        investment.setCurrentPrice(BigDecimal.valueOf(22.95)); // -10% loss
        
        BigDecimal percentage = investment.getProfitLossPercentage();
        
     
        assertThat(percentage).isEqualByComparingTo(BigDecimal.valueOf(-10.0000)); // Exactly -10%
    }

    @Test
    @DisplayName("Should calculate zero percentage when current price equals purchase price")
    void testGetProfitLossPercentage_NoChange() {
     
        investment.setCurrentPrice(BigDecimal.valueOf(25.50));
        
   
        BigDecimal percentage = investment.getProfitLossPercentage();
        
   
        assertThat(percentage).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    @DisplayName("Should handle zero total invested for percentage calculation")
    void testGetProfitLossPercentage_ZeroInvested() {
        investment.setQuantity(BigDecimal.ZERO);
        investment.setCurrentPrice(BigDecimal.valueOf(28.75));
        
        BigDecimal percentage = investment.getProfitLossPercentage();
        
       
        assertThat(percentage).isEqualTo(BigDecimal.ZERO);
    }

    @Test
    @DisplayName("Should handle null values gracefully")
    void testNullValueHandling() {
        
        investment.setQuantity(null);
        investment.setPurchasePrice(null);
        investment.setCurrentPrice(BigDecimal.valueOf(28.75));
        

        assertThat(investment.getTotalInvested()).isEqualTo(BigDecimal.ZERO);
        assertThat(investment.getCurrentValue()).isEqualTo(BigDecimal.ZERO);
        assertThat(investment.getProfitLoss()).isEqualTo(BigDecimal.ZERO);
        assertThat(investment.getProfitLossPercentage()).isEqualTo(BigDecimal.ZERO);
    }
}