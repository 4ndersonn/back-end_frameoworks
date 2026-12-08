package br.com.robotica.controller;

import java.net.URI;
import java.util.List;

import br.com.robotica.dto.EquipamentoRoboticaRequest;
import br.com.robotica.dto.EquipamentoRoboticaResponse;
import br.com.robotica.service.EquipamentoRoboticaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/equipamentos")
public class EquipamentoRoboticaController {

    private final EquipamentoRoboticaService service;

    public EquipamentoRoboticaController(EquipamentoRoboticaService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<EquipamentoRoboticaResponse> cadastrar(@Valid @RequestBody EquipamentoRoboticaRequest dados) {
        EquipamentoRoboticaResponse criado = service.cadastrar(dados);
        return ResponseEntity.created(URI.create("/api/equipamentos/" + criado.id())).body(criado);
    }

    @GetMapping
    public ResponseEntity<List<EquipamentoRoboticaResponse>> listarTodos() {
        return ResponseEntity.ok(service.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<EquipamentoRoboticaResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<EquipamentoRoboticaResponse> atualizar(
            @PathVariable Long id, @Valid @RequestBody EquipamentoRoboticaRequest dados) {
        return ResponseEntity.ok(service.atualizar(id, dados));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
