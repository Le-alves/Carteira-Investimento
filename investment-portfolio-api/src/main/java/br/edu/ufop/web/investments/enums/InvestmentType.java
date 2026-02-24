package br.edu.ufop.web.investments.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Enum que define os tipos de investimentos suportados no sistema.
 * Cada tipo possui um código único e uma descrição legível.
 */
@Getter
@AllArgsConstructor
public enum InvestmentType {

    ACAO(1, "Ações"),
    CRIPTO(2, "Criptomoedas"),
    FUNDO(3, "Fundos de Investimento"),
    RENDA_FIXA(4, "Renda Fixa"),
    OUTRO(5, "Outros");

    private final Integer code;
    private final String description;

    /**
     * Retorna o tipo de investimento com base no código fornecido.
     * 
     * @param code código do tipo de investimento
     * @return InvestmentType correspondente
     * @throws IllegalArgumentException se o código não for encontrado
     */
    public static InvestmentType fromCode(Integer code) {
        for (InvestmentType type : InvestmentType.values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Código de tipo de investimento inválido: " + code);
    }

    /**
     * Retorna o tipo de investimento com base na descrição fornecida.
     * 
     * @param description descrição do tipo de investimento
     * @return InvestmentType correspondente
     * @throws IllegalArgumentException se a descrição não for encontrada
     */
    public static InvestmentType fromDescription(String description) {
        for (InvestmentType type : InvestmentType.values()) {
            if (type.getDescription().equalsIgnoreCase(description)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Descrição de tipo de investimento inválida: " + description);
    }
}