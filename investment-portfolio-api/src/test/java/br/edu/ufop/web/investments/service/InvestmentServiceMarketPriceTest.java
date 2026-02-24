package br.edu.ufop.web.investments.service;

import br.edu.ufop.web.investments.dto.InvestmentDTO;
import br.edu.ufop.web.investments.dto.UpdateMarketPriceDTO;
import br.edu.ufop.web.investments.entity.InvestmentEntity;
import br.edu.ufop.web.investments.enums.InvestmentType;
import br.edu.ufop.web.investments.exception.InvestmentValidationException;
import br.edu.ufop.web.investments.repository.IInvestmentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Investment Service - Market Price Update Tests")
class InvestmentServiceMarketPriceTest {

    @Mock
    private IInvestmentRepository investmentRepository;

    @InjectMocks
    private InvestmentService investmentService;

    private UUID investmentId;
    private InvestmentEntity existingInvestment;
    private UpdateMarketPriceDTO updateMarketPriceDTO;

    @BeforeEach
    void setUp() {
        investmentId = UUID.randomUUID();
        
        existingInvestment = InvestmentEntity.builder()
                .id(investmentId)
                .type(InvestmentType.ACAO)
                .symbol("PETR4")
                .quantity(BigDecimal.valueOf(100))
                .purchasePrice(BigDecimal.valueOf(25.50))
                .purchaseDate(LocalDate.now().minusDays(30))
                .createdAt(LocalDateTime.now().minusDays(30))
                .updatedAt(LocalDateTime.now().minusDays(30))
                .active(true)
                .build();

        updateMarketPriceDTO = new UpdateMarketPriceDTO(BigDecimal.valueOf(28.75));
    }

    @Test
    @DisplayName("Should update market price successfully")
    void testUpdateMarketPrice_Success() {
        // Given
        when(investmentRepository.findByIdAndActiveTrue(investmentId))
                .thenReturn(Optional.of(existingInvestment));
        
        InvestmentEntity savedEntity = InvestmentEntity.builder()
                .id(investmentId)
                .type(InvestmentType.ACAO)
                .symbol("PETR4")
                .quantity(BigDecimal.valueOf(100))
                .purchasePrice(BigDecimal.valueOf(25.50))
                .currentPrice(BigDecimal.valueOf(28.75))
                .purchaseDate(LocalDate.now().minusDays(30))
                .createdAt(LocalDateTime.now().minusDays(30))
                .updatedAt(LocalDateTime.now())
                .active(true)
                .build();
                
        when(investmentRepository.save(any(InvestmentEntity.class)))
                .thenReturn(savedEntity);

        // When
        InvestmentDTO result = investmentService.updateMarketPrice(investmentId, updateMarketPriceDTO);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo(investmentId);
        assertThat(result.symbol()).isEqualTo("PETR4");
        assertThat(result.currentPrice()).isEqualByComparingTo(BigDecimal.valueOf(28.75));
        assertThat(result.profitLoss()).isEqualByComparingTo(BigDecimal.valueOf(325.00)); // (28.75 - 25.50) * 100
        assertThat(result.profitLossPercentage()).isNotNull();

        verify(investmentRepository).findByIdAndActiveTrue(investmentId);
        verify(investmentRepository).save(any(InvestmentEntity.class));
    }

    @Test
    @DisplayName("Should throw exception when investment not found")
    void testUpdateMarketPrice_InvestmentNotFound() {
        // Given
        when(investmentRepository.findByIdAndActiveTrue(investmentId))
                .thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> investmentService.updateMarketPrice(investmentId, updateMarketPriceDTO))
                .isInstanceOf(InvestmentValidationException.class)
                .hasMessageContaining("Investimento não encontrado ou inativo: " + investmentId);

        verify(investmentRepository).findByIdAndActiveTrue(investmentId);
        verify(investmentRepository, never()).save(any(InvestmentEntity.class));
    }

    @Test
    @DisplayName("Should update price and calculate loss correctly")
    void testUpdateMarketPrice_WithLoss() {
        // Given
        UpdateMarketPriceDTO lossUpdateDTO = new UpdateMarketPriceDTO(BigDecimal.valueOf(22.10));
        
        when(investmentRepository.findByIdAndActiveTrue(investmentId))
                .thenReturn(Optional.of(existingInvestment));
        
        InvestmentEntity savedEntityWithLoss = InvestmentEntity.builder()
                .id(investmentId)
                .type(InvestmentType.ACAO)
                .symbol("PETR4")
                .quantity(BigDecimal.valueOf(100))
                .purchasePrice(BigDecimal.valueOf(25.50))
                .currentPrice(BigDecimal.valueOf(22.10))
                .purchaseDate(LocalDate.now().minusDays(30))
                .createdAt(LocalDateTime.now().minusDays(30))
                .updatedAt(LocalDateTime.now())
                .active(true)
                .build();
                
        when(investmentRepository.save(any(InvestmentEntity.class)))
                .thenReturn(savedEntityWithLoss);

        // When
        InvestmentDTO result = investmentService.updateMarketPrice(investmentId, lossUpdateDTO);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.currentPrice()).isEqualByComparingTo(BigDecimal.valueOf(22.10));
        assertThat(result.profitLoss()).isEqualByComparingTo(BigDecimal.valueOf(-340.00)); // (22.10 - 25.50) * 100
        assertThat(result.profitLossPercentage()).isNegative();
    }

    @Test
    @DisplayName("Should handle crypto investment market price update")
    void testUpdateMarketPrice_CryptoCurrency() {
        // Given
        InvestmentEntity cryptoInvestment = InvestmentEntity.builder()
                .id(investmentId)
                .type(InvestmentType.CRIPTO)
                .symbol("BTC")
                .quantity(BigDecimal.valueOf(0.5))
                .purchasePrice(BigDecimal.valueOf(200000.00))
                .purchaseDate(LocalDate.now().minusDays(7))
                .createdAt(LocalDateTime.now().minusDays(7))
                .updatedAt(LocalDateTime.now().minusDays(7))
                .active(true)
                .build();

        UpdateMarketPriceDTO cryptoUpdateDTO = new UpdateMarketPriceDTO(BigDecimal.valueOf(250000.00));
        
        when(investmentRepository.findByIdAndActiveTrue(investmentId))
                .thenReturn(Optional.of(cryptoInvestment));
        
        InvestmentEntity savedCryptoEntity = InvestmentEntity.builder()
                .id(investmentId)
                .type(InvestmentType.CRIPTO)
                .symbol("BTC")
                .quantity(BigDecimal.valueOf(0.5))
                .purchasePrice(BigDecimal.valueOf(200000.00))
                .currentPrice(BigDecimal.valueOf(250000.00))
                .purchaseDate(LocalDate.now().minusDays(7))
                .createdAt(LocalDateTime.now().minusDays(7))
                .updatedAt(LocalDateTime.now())
                .active(true)
                .build();
                
        when(investmentRepository.save(any(InvestmentEntity.class)))
                .thenReturn(savedCryptoEntity);

        // When
        InvestmentDTO result = investmentService.updateMarketPrice(investmentId, cryptoUpdateDTO);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.type()).isEqualTo(InvestmentType.CRIPTO);
        assertThat(result.symbol()).isEqualTo("BTC");
        assertThat(result.currentPrice()).isEqualByComparingTo(BigDecimal.valueOf(250000.00));
        assertThat(result.profitLoss()).isEqualByComparingTo(BigDecimal.valueOf(25000.00)); // (250000 - 200000) * 0.5
        assertThat(result.profitLossPercentage()).isPositive();
    }

    @Test
    @DisplayName("Should verify entity currentPrice is set correctly")
    void testUpdateMarketPrice_VerifyEntityUpdate() {
        // Given
        when(investmentRepository.findByIdAndActiveTrue(investmentId))
                .thenReturn(Optional.of(existingInvestment));
        
        when(investmentRepository.save(any(InvestmentEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // When
        investmentService.updateMarketPrice(investmentId, updateMarketPriceDTO);

        // Then
        verify(investmentRepository).save(argThat(entity -> 
            entity.getCurrentPrice().equals(BigDecimal.valueOf(28.75))
        ));
    }
}