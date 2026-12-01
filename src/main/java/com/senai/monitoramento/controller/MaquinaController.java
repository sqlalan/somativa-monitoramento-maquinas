package com.senai.monitoramento.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.senai.monitoramento.models.Maquina;
import com.senai.monitoramento.service.MaquinaService;

@RestController
@RequestMapping("/maquinas")
public class MaquinaController {

    private final MaquinaService maquinaService;

    public MaquinaController(MaquinaService maquinaService) {
        this.maquinaService = maquinaService;
    }

    // GET /maquinas -> lista todas as maquinas (RF03)
    @GetMapping
    public ResponseEntity<List<Maquina>> listar() {
        return ResponseEntity.ok(maquinaService.listar());
    }

    // GET /maquinas/{id} -> busca uma maquina
    @GetMapping("/{id}")
    public ResponseEntity<?> buscar(@PathVariable Long id) {
        Maquina maquina = maquinaService.buscarPorId(id);
        if (maquina == null) {
            return naoEncontrada(id);
        }
        return ResponseEntity.ok(maquina);
    }

    // POST /maquinas/cadastro -> cadastra uma maquina (RF01)
    @PostMapping("/cadastro")
    public ResponseEntity<?> cadastrar(@RequestBody Maquina maquina) {
        if (campoVazio(maquina.getNome()) || campoVazio(maquina.getTipo())
                || campoVazio(maquina.getSetor()) || campoVazio(maquina.getStatus())) {
            return ResponseEntity.badRequest()
                    .body(Map.of("erro", "Informe nome, tipo, setor e status da máquina"));
        }
        Maquina nova = maquinaService.cadastrar(maquina);
        return ResponseEntity.status(HttpStatus.CREATED).body(nova);
    }

    // PUT /maquinas/{id} -> atualiza os dados de uma maquina
    @PutMapping("/{id}")
    public ResponseEntity<?> atualizar(@PathVariable Long id, @RequestBody Maquina dados) {
        Maquina maquina = maquinaService.atualizar(id, dados);
        if (maquina == null) {
            return naoEncontrada(id);
        }
        return ResponseEntity.ok(maquina);
    }

    // DELETE /maquinas/{id} -> remove uma maquina
    @DeleteMapping("/{id}")
    public ResponseEntity<?> remover(@PathVariable Long id) {
        if (!maquinaService.remover(id)) {
            return naoEncontrada(id);
        }
        return ResponseEntity.ok(Map.of("mensagem", "Máquina " + id + " removida com sucesso"));
    }

    private ResponseEntity<?> naoEncontrada(Long id) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("erro", "Máquina " + id + " não encontrada"));
    }

    private boolean campoVazio(String valor) {
        return valor == null || valor.isBlank();
    }
}
