package br.edu.ufop.web.investments.controller;

import br.edu.ufop.web.investments.dto.*;
import br.edu.ufop.web.investments.enums.InvestmentType;
import br.edu.ufop.web.investments.service.InvestmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Controller REST para gerenciamento de carteira de investimentos.
 * Implementa todos os endpoints especificados nos requisitos funcionais.
 */
@RestController
@RequestMapping("/investments")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "http://localhost:3000")
public class InvestmentController {

    private final InvestmentService investmentService;

    /**
     * Endpoint 1: Cadastrar um novo ativo na carteira.
     * POST /investments
     * 
     * @param createDTO dados do novo investimento
     * @return investimento criado com status 201
     */
    @PostMapping
    public ResponseEntity<InvestmentDTO> createInvestment(
            @Valid @RequestBody CreateInvestmentDTO createDTO) {
        
        log.info("POST /investments - Criando novo investimento: {}", createDTO.symbol());
        
        InvestmentDTO created = investmentService.createInvestment(createDTO);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * Endpoints 2 e 3: Listar todos os ativos OU filtrar por tipo.
     * GET /investments
     * GET /investments?type=CRIPTO
     * 
     * @param type tipo opcional para filtro
     * @return lista de investimentos
     */
    @GetMapping
    public ResponseEntity<List<InvestmentDTO>> getAllInvestments(
            @RequestParam(required = false) InvestmentType type) {
        
        if (type != null) {
            log.info("GET /investments?type={} - Filtrando investimentos por tipo", type);
            List<InvestmentDTO> investments = investmentService.getInvestmentsByType(type);
            return ResponseEntity.ok(investments);
        } else {
            log.info("GET /investments - Listando todos os investimentos");
            List<InvestmentDTO> investments = investmentService.getAllInvestments();
            return ResponseEntity.ok(investments);
        }
    }

    /**
     * Endpoint para buscar um investimento específico por ID.
     * GET /investments/{id}
     * 
     * @param id identificador do investimento
     * @return investimento encontrado
     */
    @GetMapping("/{id}")
    public ResponseEntity<InvestmentDTO> getInvestmentById(@PathVariable UUID id) {
        
        log.info("GET /investments/{} - Buscando investimento por ID", id);
        
        InvestmentDTO investment = investmentService.getInvestmentById(id);
        
        return ResponseEntity.ok(investment);
    }

    /**
     * Endpoint 4: Atualizar um ativo existente.
     * PUT /investments/{id}
     * 
     * @param id identificador do investimento
     * @param updateDTO novos dados do investimento
     * @return investimento atualizado
     */
    @PutMapping("/{id}")
    public ResponseEntity<InvestmentDTO> updateInvestment(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateInvestmentDTO updateDTO) {
        
        log.info("PUT /investments/{} - Atualizando investimento", id);
        
        InvestmentDTO updated = investmentService.updateInvestment(id, updateDTO);
        
        return ResponseEntity.ok(updated);
    }

    /**
     * Endpoint 5: Remover um ativo da carteira.
     * DELETE /investments/{id}
     * 
     * @param id identificador do investimento
     * @return resposta sem conteúdo
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteInvestment(@PathVariable UUID id) {
        
        log.info("DELETE /investments/{} - Removendo investimento", id);
        
        investmentService.deleteInvestment(id);
        
        return ResponseEntity.noContent().build();
    }

    /**
     * Endpoint 6: Resumo da carteira.
     * GET /investments/summary
     * 
     * @return resumo com totais e estatísticas da carteira
     */
    @GetMapping("/summary")
    public ResponseEntity<PortfolioSummaryDTO> getPortfolioSummary() {
        
        log.info("GET /investments/summary - Gerando resumo da carteira");
        
        PortfolioSummaryDTO summary = investmentService.getPortfolioSummary();
        
        return ResponseEntity.ok(summary);
    }

    /**
     * Endpoint 7: Atualizar preço de mercado de um ativo.
     * PATCH /investments/{id}/market-price
     * 
     * @param id identificador do investimento
     * @param updateMarketPriceDTO dados do novo preço de mercado
     * @return investimento com preço de mercado atualizado
     */
    @PatchMapping("/{id}/market-price")
    public ResponseEntity<InvestmentDTO> updateMarketPrice(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateMarketPriceDTO updateMarketPriceDTO) {
        
        log.info("PATCH /investments/{}/market-price - Atualizando preço de mercado", id);
        
        InvestmentDTO result = investmentService.updateMarketPrice(id, updateMarketPriceDTO);
        
        log.info("Preço de mercado atualizado: lucro/prejuízo={}", result.profitLoss());
        
        return ResponseEntity.ok(result);
    }

    /**
     * Endpoint adicional: Verificar saúde da API.
     * GET /investments/health
     * 
     * @return status da API
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        log.info("GET /investments/health - Verificação de saúde");
        return ResponseEntity.ok("Investment Portfolio API - Status: UP");
    }
}