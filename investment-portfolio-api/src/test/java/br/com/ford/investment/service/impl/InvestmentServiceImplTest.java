package br.com.ford.investment.service.impl;

import br.edu.ufop.web.investments.entity.InvestmentEntity;
import br.edu.ufop.web.investments.enums.InvestmentType;
import br.edu.ufop.web.investments.repository.IInvestmentRepository;
import br.edu.ufop.web.investments.dto.CreateInvestmentDTO;
import br.edu.ufop.web.investments.dto.InvestmentDTO;
import br.edu.ufop.web.investments.dto.PortfolioSummaryDTO;
import br.edu.ufop.web.investments.service.InvestmentService;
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
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Investment Service Unit Tests")
class InvestmentServiceTest {

    @Mock
    private IInvestmentRepository investmentRepository;

    @InjectMocks
    private InvestmentService investmentService;

    private CreateInvestmentDTO createDTO;
    private InvestmentEntity existingEntity;
    private UUID testId;

    @BeforeEach
    void setUp() {
        testId = UUID.randomUUID();
        
        createDTO = new CreateInvestmentDTO(
                InvestmentType.ACAO,
                "PETR4",
                BigDecimal.valueOf(100),
                BigDecimal.valueOf(25.50),
                LocalDate.now()
        );

        existingEntity = InvestmentEntity.builder()
                .id(testId)
                .symbol("PETR4")
                .type(InvestmentType.ACAO)
                .purchasePrice(BigDecimal.valueOf(25.50))
                .quantity(BigDecimal.valueOf(100))
                .purchaseDate(LocalDate.now())
                .active(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    @Test
    @DisplayName("Should list all active investments")
    void testGetAllInvestments() {
        // Given
        List<InvestmentEntity> entities = Arrays.asList(existingEntity);
        when(investmentRepository.findAllByActiveTrue()).thenReturn(entities);

        // When
        List<InvestmentDTO> result = investmentService.getAllInvestments();

        // Then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).symbol()).isEqualTo("PETR4");

        verify(investmentRepository).findAllByActiveTrue();
    }

    @Test
    @DisplayName("Should get portfolio summary")
    void testGetPortfolioSummary() {
      
        when(investmentRepository.countByActiveTrue()).thenReturn(2L);
        when(investmentRepository.calculateTotalInvested()).thenReturn(BigDecimal.valueOf(5000.0));

    
        PortfolioSummaryDTO result = investmentService.getPortfolioSummary();

  
        assertThat(result).isNotNull();
        assertThat(result.assetCount()).isEqualTo(2L);
        assertThat(result.totalInvested()).isEqualByComparingTo(BigDecimal.valueOf(5000.0));

        verify(investmentRepository).countByActiveTrue();
        verify(investmentRepository).calculateTotalInvested();
    }
}