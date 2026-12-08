package br.com.robotica.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import br.com.robotica.dto.EquipamentoRoboticaRequest;
import br.com.robotica.dto.EquipamentoRoboticaResponse;
import br.com.robotica.model.EquipamentoRobotica;
import br.com.robotica.exception.RecursoNaoEncontradoException;
import br.com.robotica.exception.RegraNegocioException;
import br.com.robotica.repository.EquipamentoRoboticaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class EquipamentoRoboticaServiceTest {

    @Mock
    private EquipamentoRoboticaRepository repository;

    @InjectMocks
    private EquipamentoRoboticaService service;

    @Test
    void deveCadastrarEquipamentoValido() {
        // Arrange
        EquipamentoRoboticaRequest dados = new EquipamentoRoboticaRequest(
                "ESP32 30 Pinos", "Microcontrolador", "ROB-010", 5, "3.3V");
        EquipamentoRobotica salvo = new EquipamentoRobotica(
                dados.nome(), dados.categoria(), dados.codigoPatrimonio(),
                dados.quantidadeEstoque(), dados.tensaoOperacao());
        ReflectionTestUtils.setField(salvo, "id", 1L);
        when(repository.save(any(EquipamentoRobotica.class))).thenReturn(salvo);

        // Act
        EquipamentoRoboticaResponse resposta = service.cadastrar(dados);

        // Assert
        assertNotNull(resposta);
        assertEquals(1L, resposta.id());
        assertEquals("ESP32 30 Pinos", resposta.nome());
        assertEquals("Microcontrolador", resposta.categoria());
        assertEquals("ROB-010", resposta.codigoPatrimonio());
        assertEquals(5, resposta.quantidadeEstoque());
        assertEquals("3.3V", resposta.tensaoOperacao());
        verify(repository, times(1)).save(any(EquipamentoRobotica.class));
    }

    @Test
    void deveBuscarEquipamentoPorIdExistente() {
        // Arrange
        EquipamentoRobotica equipamento = new EquipamentoRobotica(
                "Ponte H L298N", "Driver de Motor", "ROB-011", 3, "12V");
        ReflectionTestUtils.setField(equipamento, "id", 1L);
        when(repository.findById(1L)).thenReturn(Optional.of(equipamento));

        // Act
        EquipamentoRoboticaResponse resposta = service.buscarPorId(1L);

        // Assert
        assertNotNull(resposta);
        assertEquals(1L, resposta.id());
        assertEquals("Ponte H L298N", resposta.nome());
        assertEquals("ROB-011", resposta.codigoPatrimonio());
        verify(repository).findById(1L);
    }

    @Test
    void deveAtualizarEquipamentoExistente() {
        // Arrange
        EquipamentoRobotica equipamento = new EquipamentoRobotica(
                "ESP32 30 Pinos", "Microcontrolador", "ROB-010", 5, "3.3V");
        ReflectionTestUtils.setField(equipamento, "id", 1L);
        EquipamentoRoboticaRequest alteracao = new EquipamentoRoboticaRequest(
                "ESP32 30 Pinos", "Microcontrolador", "ROB-010", 8, "5V");
        when(repository.findById(1L)).thenReturn(Optional.of(equipamento));
        when(repository.save(any(EquipamentoRobotica.class))).thenReturn(equipamento);

        // Act
        EquipamentoRoboticaResponse resposta = service.atualizar(1L, alteracao);

        // Assert
        assertNotNull(resposta);
        assertEquals(1L, resposta.id());
        assertEquals(8, resposta.quantidadeEstoque());
        assertEquals("5V", resposta.tensaoOperacao());
        verify(repository).findById(1L);
        verify(repository, times(1)).save(equipamento);
    }

    @Test
    void deveLancarExcecaoAoBuscarIdInexistente() {
        // Arrange
        when(repository.findById(99L)).thenReturn(Optional.empty());

        // Act
        RecursoNaoEncontradoException excecao = assertThrows(
                RecursoNaoEncontradoException.class, () -> service.buscarPorId(99L));

        // Assert
        assertEquals("Equipamento de robótica não encontrado para o ID 99", excecao.getMessage());
        verify(repository).findById(99L);
        verify(repository, never()).save(any());
    }

    @Test
    void deveLancarExcecaoAoCadastrarEquipamentoComEstoqueNegativo() {
        // Arrange
        EquipamentoRoboticaRequest dados = new EquipamentoRoboticaRequest(
                "ESP32 30 Pinos", "Microcontrolador", "ROB-010", -1, "3.3V");

        // Act
        RegraNegocioException excecao = assertThrows(
                RegraNegocioException.class, () -> service.cadastrar(dados));

        // Assert
        assertEquals("A quantidade em estoque não pode ser negativa", excecao.getMessage());
        verify(repository, never()).save(any());
    }
}
