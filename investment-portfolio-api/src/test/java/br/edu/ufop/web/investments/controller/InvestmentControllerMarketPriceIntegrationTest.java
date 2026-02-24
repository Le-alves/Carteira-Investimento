package br.edu.ufop.web.investments.controller;

import br.edu.ufop.web.investments.dto.CreateInvestmentDTO;
import br.edu.ufop.web.investments.dto.InvestmentDTO;
import br.edu.ufop.web.investments.dto.UpdateMarketPriceDTO;
import br.edu.ufop.web.investments.enums.InvestmentType;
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
@DisplayName("Investment Controller - Market Price Integration Tests")
class InvestmentControllerMarketPriceIntegrationTest {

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
    @DisplayName("Should create investment for market price testing")
    void testCreateInvestmentForMarketPriceTest() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<CreateInvestmentDTO> entity = new HttpEntity<>(validCreateDTO, headers);
        
        ResponseEntity<InvestmentDTO> response = restTemplate.postForEntity(
                baseUrl + "/investments", entity, InvestmentDTO.class);
        
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().profitLoss()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(response.getBody().currentPrice()).isNull();
        
        createdInvestmentId = response.getBody().id();
    }

    @Test
    @Order(2)
    @DisplayName("Should update market price successfully with profit")
    void testUpdateMarketPrice_WithProfit() {
        UpdateMarketPriceDTO updateDTO = new UpdateMarketPriceDTO(BigDecimal.valueOf(28.75));
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<UpdateMarketPriceDTO> entity = new HttpEntity<>(updateDTO, headers);
        
        ResponseEntity<InvestmentDTO> response = restTemplate.exchange(
                baseUrl + "/investments/" + createdInvestmentId + "/market-price", 
                HttpMethod.PATCH, entity, InvestmentDTO.class);
        
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().currentPrice()).isEqualByComparingTo(BigDecimal.valueOf(28.75));
        assertThat(response.getBody().profitLoss()).isEqualByComparingTo(BigDecimal.valueOf(325.00)); // (28.75 - 25.50) * 100
        assertThat(response.getBody().profitLossPercentage()).isPositive();
    }

    @Test
    @Order(3)
    @DisplayName("Should update market price successfully with loss")
    void testUpdateMarketPrice_WithLoss() {
        UpdateMarketPriceDTO updateDTO = new UpdateMarketPriceDTO(BigDecimal.valueOf(22.10));
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<UpdateMarketPriceDTO> entity = new HttpEntity<>(updateDTO, headers);
        
        ResponseEntity<InvestmentDTO> response = restTemplate.exchange(
                baseUrl + "/investments/" + createdInvestmentId + "/market-price", 
                HttpMethod.PATCH, entity, InvestmentDTO.class);
        
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().currentPrice()).isEqualByComparingTo(BigDecimal.valueOf(22.10));
        assertThat(response.getBody().profitLoss()).isEqualByComparingTo(BigDecimal.valueOf(-340.00)); // (22.10 - 25.50) * 100
        assertThat(response.getBody().profitLossPercentage()).isNegative();
    }

    @Test
    @Order(4)
    @DisplayName("Should return 404 for non-existent investment")
    void testUpdateMarketPrice_InvestmentNotFound() {
        UUID nonExistentId = UUID.randomUUID();
        UpdateMarketPriceDTO updateDTO = new UpdateMarketPriceDTO(BigDecimal.valueOf(30.00));
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<UpdateMarketPriceDTO> entity = new HttpEntity<>(updateDTO, headers);
        
        ResponseEntity<String> response = restTemplate.exchange(
                baseUrl + "/investments/" + nonExistentId + "/market-price", 
                HttpMethod.PATCH, entity, String.class);
        
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    @Order(5)
    @DisplayName("Should return 400 for invalid request body")
    void testUpdateMarketPrice_InvalidRequestBody() {
        // Test with null currentPrice
        UpdateMarketPriceDTO invalidDTO = new UpdateMarketPriceDTO(null);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<UpdateMarketPriceDTO> entity = new HttpEntity<>(invalidDTO, headers);
        
        ResponseEntity<String> response = restTemplate.exchange(
                baseUrl + "/investments/" + createdInvestmentId + "/market-price", 
                HttpMethod.PATCH, entity, String.class);
        
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    @Order(6)
    @DisplayName("Should return 400 for negative price")
    void testUpdateMarketPrice_NegativePrice() {
        UpdateMarketPriceDTO invalidDTO = new UpdateMarketPriceDTO(BigDecimal.valueOf(-10.00));
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<UpdateMarketPriceDTO> entity = new HttpEntity<>(invalidDTO, headers);
        
        ResponseEntity<String> response = restTemplate.exchange(
                baseUrl + "/investments/" + createdInvestmentId + "/market-price", 
                HttpMethod.PATCH, entity, String.class);
        
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    @Order(7)
    @DisplayName("Should verify updated investment appears in list")
    void testListInvestments_ContainsUpdatedMarketPrice() {
        ResponseEntity<InvestmentDTO[]> response = restTemplate.getForEntity(
                baseUrl + "/investments", InvestmentDTO[].class);
        
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody()).isNotEmpty();
        

        InvestmentDTO foundInvestment = null;
        for (InvestmentDTO investment : response.getBody()) {
            if (investment.id().equals(createdInvestmentId)) {
                foundInvestment = investment;
                break;
            }
        }
        
        assertThat(foundInvestment).isNotNull();
        assertThat(foundInvestment.currentPrice()).isNotNull();
        assertThat(foundInvestment.profitLoss()).isNotNull();
        assertThat(foundInvestment.profitLossPercentage()).isNotNull();
    }

    @Test
    @Order(8)
    @DisplayName("Should verify portfolio summary includes profit/loss calculations")
    void testPortfolioSummary_IncludesProfitLoss() {
        ResponseEntity<String> response = restTemplate.getForEntity(
                baseUrl + "/investments/summary", String.class);
        
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        
        // Verify the response contains profit/loss fields
        assertThat(response.getBody()).contains("totalCurrentValue");
        assertThat(response.getBody()).contains("totalProfitLoss");
        assertThat(response.getBody()).contains("totalProfitLossPercentage");
    }

    @Test
    @Order(9)
    @DisplayName("Should handle multiple price updates correctly")
    void testUpdateMarketPrice_MultipleUpdates() {
  
        UpdateMarketPriceDTO firstUpdate = new UpdateMarketPriceDTO(BigDecimal.valueOf(30.00));
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<UpdateMarketPriceDTO> entity1 = new HttpEntity<>(firstUpdate, headers);
        
        ResponseEntity<InvestmentDTO> response1 = restTemplate.exchange(
                baseUrl + "/investments/" + createdInvestmentId + "/market-price", 
                HttpMethod.PATCH, entity1, InvestmentDTO.class);
        
        assertThat(response1.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response1.getBody().currentPrice()).isEqualByComparingTo(BigDecimal.valueOf(30.00));
        assertThat(response1.getBody().profitLoss()).isPositive();
        
        // Second update - back to original price
        UpdateMarketPriceDTO secondUpdate = new UpdateMarketPriceDTO(BigDecimal.valueOf(25.50));
        HttpEntity<UpdateMarketPriceDTO> entity2 = new HttpEntity<>(secondUpdate, headers);
        
        ResponseEntity<InvestmentDTO> response2 = restTemplate.exchange(
                baseUrl + "/investments/" + createdInvestmentId + "/market-price", 
                HttpMethod.PATCH, entity2, InvestmentDTO.class);
        
        assertThat(response2.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response2.getBody().currentPrice()).isEqualByComparingTo(BigDecimal.valueOf(25.50));
        assertThat(response2.getBody().profitLoss()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(response2.getBody().profitLossPercentage()).isEqualByComparingTo(BigDecimal.ZERO);
    }
}