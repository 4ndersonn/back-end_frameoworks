package br.com.robotica.service;

import java.util.List;

import br.com.robotica.dto.EquipamentoRoboticaRequest;
import br.com.robotica.dto.EquipamentoRoboticaResponse;
import br.com.robotica.model.EquipamentoRobotica;
import br.com.robotica.exception.RecursoNaoEncontradoException;
import br.com.robotica.exception.RegraNegocioException;
import br.com.robotica.repository.EquipamentoRoboticaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EquipamentoRoboticaService {

    private static final Logger logger = LoggerFactory.getLogger(EquipamentoRoboticaService.class);

    private final EquipamentoRoboticaRepository repository;

    public EquipamentoRoboticaService(EquipamentoRoboticaRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public EquipamentoRoboticaResponse cadastrar(EquipamentoRoboticaRequest dados) {
        validarRegras(dados);
        EquipamentoRobotica equipamento = new EquipamentoRobotica(
                dados.nome(), dados.categoria(), dados.codigoPatrimonio(),
                dados.quantidadeEstoque(), dados.tensaoOperacao());
        EquipamentoRobotica salvo = repository.save(equipamento);
        logger.info("Equipamento de robótica cadastrado com ID {}", salvo.getId());
        return EquipamentoRoboticaResponse.de(salvo);
    }

    @Transactional(readOnly = true)
    public List<EquipamentoRoboticaResponse> listarTodos() {
        logger.info("Listando equipamentos de robótica");
        return repository.findAll().stream().map(EquipamentoRoboticaResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public EquipamentoRoboticaResponse buscarPorId(Long id) {
        logger.info("Buscando equipamento de robótica com ID {}", id);
        return EquipamentoRoboticaResponse.de(localizar(id));
    }

    @Transactional
    public EquipamentoRoboticaResponse atualizar(Long id, EquipamentoRoboticaRequest dados) {
        EquipamentoRobotica equipamento = localizar(id);
        validarRegras(dados);
        equipamento.atualizarDados(dados.nome(), dados.categoria(), dados.codigoPatrimonio(),
                dados.quantidadeEstoque(), dados.tensaoOperacao());
        EquipamentoRobotica salvo = repository.save(equipamento);
        logger.info("Equipamento de robótica atualizado com ID {}", id);
        return EquipamentoRoboticaResponse.de(salvo);
    }

    @Transactional
    public void excluir(Long id) {
        EquipamentoRobotica equipamento = localizar(id);
        repository.delete(equipamento);
        logger.info("Equipamento de robótica excluído com ID {}", id);
    }

    private EquipamentoRobotica localizar(Long id) {
        return repository.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException(id));
    }

    private void validarRegras(EquipamentoRoboticaRequest dados) {
        if (dados.quantidadeEstoque() != null && dados.quantidadeEstoque() < 0) {
            throw new RegraNegocioException("A quantidade em estoque não pode ser negativa");
        }
        if (dados.codigoPatrimonio() == null || dados.codigoPatrimonio().isBlank()) {
            throw new RegraNegocioException("O código de patrimônio não pode estar em branco");
        }
    }
}
