package br.com.robotica.dto;

import br.com.robotica.model.EquipamentoRobotica;

public record EquipamentoRoboticaResponse(
        Long id,
        String nome,
        String categoria,
        String codigoPatrimonio,
        Integer quantidadeEstoque,
        String tensaoOperacao
) {
    public static EquipamentoRoboticaResponse de(EquipamentoRobotica equipamento) {
        return new EquipamentoRoboticaResponse(
                equipamento.getId(),
                equipamento.getNome(),
                equipamento.getCategoria(),
                equipamento.getCodigoPatrimonio(),
                equipamento.getQuantidadeEstoque(),
                equipamento.getTensaoOperacao()
        );
    }
}
