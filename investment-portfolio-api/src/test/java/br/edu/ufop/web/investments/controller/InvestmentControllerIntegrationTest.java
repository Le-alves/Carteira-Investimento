package br.edu.ufop.web.investments.controller;

import br.edu.ufop.web.investments.enums.InvestmentType;
import br.edu.ufop.web.investments.dto.CreateInvestmentDTO;
import br.edu.ufop.web.investments.dto.InvestmentDTO;
import br.edu.ufop.web.investments.dto.UpdateInvestmentDTO;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.junit.jupiter.api.Order;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@TestMethodOrder(OrderAnnotation.class)
@DisplayName("Investment Controller Integration Tests")
class InvestmentControllerIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    private CreateInvestmentDTO validCreateDTO;
    private String baseUrl;
    private static UUID createdInvestmentId;

    @BeforeEach
    void setUp() {
        baseUrl = "http://localhost:" + port;
        
        validCreateDTO = new CreateInvestmentDTO(
                InvestmentType.ACAO,
                "PETR4", 
                BigDecimal.valueOf(100),
                BigDecimal.valueOf(25.50),
                LocalDate.now().minusDays(1)
        );
    }

    @Test
    @Order(1)
    @DisplayName("Should return OK for health check endpoint")
    void testHealthCheck() {
        ResponseEntity<String> response = restTemplate.getForEntity(
                baseUrl + "/investments/health", String.class);
        
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo("Investment Portfolio API - Status: UP");
    }

    @Test
    @Order(2)
    @DisplayName("Should create investment successfully with valid data")
    void testCreateInvestment_Success() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<CreateInvestmentDTO> entity = new HttpEntity<>(validCreateDTO, headers);
        
        ResponseEntity<InvestmentDTO> response = restTemplate.postForEntity(
                baseUrl + "/investments", entity, InvestmentDTO.class);
        
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().symbol()).isEqualTo("PETR4");
        assertThat(response.getBody().type()).isEqualTo(InvestmentType.ACAO);
        
        createdInvestmentId = response.getBody().id();
        assertThat(createdInvestmentId).isNotNull();
    }

    @Test
    @Order(3)
    @DisplayName("Should list all active investments")
    void testListActiveInvestments() {
        ResponseEntity<InvestmentDTO[]> response = restTemplate.getForEntity(
                baseUrl + "/investments", InvestmentDTO[].class);
        
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody()).isNotEmpty();
    }

    @Test
    @Order(4)
    @DisplayName("Should get portfolio summary with profit/loss calculations")
    void testGetPortfolioSummary() {
        ResponseEntity<String> response = restTemplate.getForEntity(
                baseUrl + "/investments/summary", String.class);
        
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        
        // Verify the response contains all expected fields including profit/loss
        assertThat(response.getBody()).contains("totalInvested");
        assertThat(response.getBody()).contains("totalCurrentValue");
        assertThat(response.getBody()).contains("totalProfitLoss");
        assertThat(response.getBody()).contains("totalProfitLossPercentage");
        assertThat(response.getBody()).contains("totalByType");
        assertThat(response.getBody()).contains("assetCount");
    }
}