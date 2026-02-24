package br.edu.ufop.web.investments.config;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Classe de resposta padronizada para erros da API.
 * Segue o padrão RFC 7807 para representação de problemas em APIs HTTP.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErrorResponse {

    /**
     * Timestamp do erro
     */
    private LocalDateTime timestamp;

    /**
     * Código de status HTTP
     */
    private int status;

    /**
     * Nome do erro HTTP
     */
    private String error;

    /**
     * Mensagem descritiva do erro
     */
    private String message;

    /**
     * Caminho da requisição que causou o erro
     */
    private String path;

    /**
     * Detalhes de erros de validação (opcional)
     */
    private Map<String, String> validationErrors;
}