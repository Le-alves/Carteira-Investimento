package br.com.ford.investment.core.repository;

import br.edu.ufop.web.investments.entity.InvestmentEntity;
import br.edu.ufop.web.investments.enums.InvestmentType;
import br.edu.ufop.web.investments.repository.IInvestmentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@DisplayName("Investment Repository Integration Tests")
class IInvestmentRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private IInvestmentRepository investmentRepository;

    private InvestmentEntity testInvestment1;
    private InvestmentEntity testInvestment2;
    private InvestmentEntity testDeletedInvestment;

    @BeforeEach
    void setUp() {
        // Create test data
        testInvestment1 = InvestmentEntity.builder()
                .id(UUID.randomUUID())
                .symbol("PETR4")
                .type(InvestmentType.ACAO)
                .purchasePrice(BigDecimal.valueOf(25.50))
                .quantity(BigDecimal.valueOf(100))
                .purchaseDate(LocalDate.now())
                .active(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        testInvestment2 = InvestmentEntity.builder()
                .id(UUID.randomUUID())
                .symbol("VALE3")
                .type(InvestmentType.ACAO)
                .purchasePrice(BigDecimal.valueOf(60.75))
                .quantity(BigDecimal.valueOf(50))
                .purchaseDate(LocalDate.now())
                .active(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        testDeletedInvestment = InvestmentEntity.builder()
                .id(UUID.randomUUID())
                .symbol("BBDC4")
                .type(InvestmentType.ACAO)
                .purchasePrice(BigDecimal.valueOf(15.25))
                .quantity(BigDecimal.valueOf(200))
                .purchaseDate(LocalDate.now().minusDays(1))
                .active(false) // Soft deleted
                .createdAt(LocalDateTime.now().minusDays(1))
                .updatedAt(LocalDateTime.now())
                .build();

        // Persist test data
        entityManager.persistAndFlush(testInvestment1);
        entityManager.persistAndFlush(testInvestment2);
        entityManager.persistAndFlush(testDeletedInvestment);
        entityManager.clear();
    }

    @Test
    @DisplayName("Should find all active investments")
    void testFindAllByActiveTrue() {
        List<InvestmentEntity> activeInvestments = investmentRepository.findAllByActiveTrue();

        assertThat(activeInvestments).hasSize(2);
        assertThat(activeInvestments)
                .extracting(InvestmentEntity::getSymbol)
                .containsExactlyInAnyOrder("PETR4", "VALE3");
        assertThat(activeInvestments)
                .allMatch(InvestmentEntity::getActive);
    }

    @Test
    @DisplayName("Should find active investments by symbol")
    void testFindBySymbolIgnoreCaseAndActiveTrue() {
        List<InvestmentEntity> found = investmentRepository.findBySymbolIgnoreCaseAndActiveTrue("PETR4");

        assertThat(found).hasSize(1);
        assertThat(found.get(0).getSymbol()).isEqualTo("PETR4");
        assertThat(found.get(0).getActive()).isTrue();
    }

    @Test
    @DisplayName("Should find active investments by type")
    void testFindByTypeAndActiveTrue() {
        List<InvestmentEntity> acaoInvestments = investmentRepository.findByTypeAndActiveTrue(InvestmentType.ACAO);

        assertThat(acaoInvestments).hasSize(2);
        assertThat(acaoInvestments)
                .extracting(InvestmentEntity::getType)
                .containsOnly(InvestmentType.ACAO);
        assertThat(acaoInvestments)
                .allMatch(InvestmentEntity::getActive);
    }

    @Test
    @DisplayName("Should count active investments")
    void testCountByActiveTrue() {
        Long count = investmentRepository.countByActiveTrue();
        assertThat(count).isEqualTo(2L);
    }

    @Test
    @DisplayName("Should count active investments by type")
    void testCountByTypeAndActiveTrue() {
        Long count = investmentRepository.countByTypeAndActiveTrue(InvestmentType.ACAO);
        assertThat(count).isEqualTo(2L);
    }

    @Test
    @DisplayName("Should calculate total invested value")
    void testCalculateTotalInvested() {
        BigDecimal totalValue = investmentRepository.calculateTotalInvested();

        // PETR4: 25.50 * 100 = 2550.00
        // VALE3: 60.75 * 50 = 3037.50
        // Total: 5587.50
        assertThat(totalValue).isEqualByComparingTo(BigDecimal.valueOf(5587.50));
    }

    @Test
    @DisplayName("Should calculate total invested by type")
    void testCalculateTotalInvestedByType() {
        BigDecimal totalValue = investmentRepository.calculateTotalInvestedByType(InvestmentType.ACAO);

        // PETR4: 25.50 * 100 = 2550.00
        // VALE3: 60.75 * 50 = 3037.50
        // Total: 5587.50
        assertThat(totalValue).isEqualByComparingTo(BigDecimal.valueOf(5587.50));
    }

    @Test
    @DisplayName("Should check if exists by symbol")
    void testExistsBySymbolIgnoreCaseAndActiveTrue() {
        boolean exists = investmentRepository.existsBySymbolIgnoreCaseAndActiveTrue("PETR4");
        assertThat(exists).isTrue();

        boolean notExists = investmentRepository.existsBySymbolIgnoreCaseAndActiveTrue("INVALID");
        assertThat(notExists).isFalse();
    }

    @Test
    @DisplayName("Should handle empty results gracefully")
    void testEmptyResults() {
       
        investmentRepository.deleteAll();
        entityManager.flush();
        entityManager.clear();

        List<InvestmentEntity> activeInvestments = investmentRepository.findAllByActiveTrue();
        Long count = investmentRepository.countByActiveTrue();
        BigDecimal totalValue = investmentRepository.calculateTotalInvested();

        assertThat(activeInvestments).isEmpty();
        assertThat(count).isEqualTo(0L);
        assertThat(totalValue).isEqualByComparingTo(BigDecimal.ZERO);
    }
}