package br.com.robotica.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record EquipamentoRoboticaRequest(
        @NotBlank(message = "O nome é obrigatório") String nome,
        @NotBlank(message = "A categoria é obrigatória") String categoria,
        @NotBlank(message = "O código de patrimônio é obrigatório") String codigoPatrimonio,
        @NotNull(message = "A quantidade em estoque é obrigatória") Integer quantidadeEstoque,
        @NotBlank(message = "A tensão de operação é obrigatória") String tensaoOperacao
) {
}
