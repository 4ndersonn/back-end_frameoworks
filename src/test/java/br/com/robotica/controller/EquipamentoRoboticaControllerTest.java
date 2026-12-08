package br.com.robotica.controller;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.robotica.dto.EquipamentoRoboticaResponse;
import br.com.robotica.exception.RecursoNaoEncontradoException;
import br.com.robotica.service.EquipamentoRoboticaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(EquipamentoRoboticaController.class)
class EquipamentoRoboticaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EquipamentoRoboticaService service;

    @Test
    void deveRetornarEquipamentoExistente() throws Exception {
        // Arrange
        EquipamentoRoboticaResponse equipamento = new EquipamentoRoboticaResponse(
                1L, "ESP32 30 Pinos", "Microcontrolador", "ROB-010", 5, "3.3V");
        when(service.buscarPorId(1L)).thenReturn(equipamento);

        // Act
        var resultado = mockMvc.perform(get("/api/equipamentos/{id}", 1L));

        // Assert
        resultado.andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nome").value("ESP32 30 Pinos"))
                .andExpect(jsonPath("$.codigoPatrimonio").value("ROB-010"));
        verify(service).buscarPorId(1L);
    }

    @Test
    void deveRetornarNaoEncontradoParaIdInexistente() throws Exception {
        // Arrange
        when(service.buscarPorId(99L)).thenThrow(new RecursoNaoEncontradoException(99L));

        // Act
        var resultado = mockMvc.perform(get("/api/equipamentos/{id}", 99L));

        // Assert
        resultado.andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem")
                        .value("Equipamento de robótica não encontrado para o ID 99"));
        verify(service).buscarPorId(99L);
    }
}
