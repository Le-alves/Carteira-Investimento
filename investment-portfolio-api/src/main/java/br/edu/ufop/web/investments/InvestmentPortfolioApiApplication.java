package br.edu.ufop.web.investments;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Classe principal da aplicação Spring Boot para API de Gerenciamento de Carteira de Investimentos.
 * 
 * @author CSI607 - Sistemas WEB II
 * @version 1.0.0
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableJpaAuditing
public class InvestmentPortfolioApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(InvestmentPortfolioApiApplication.class, args);
    }
}