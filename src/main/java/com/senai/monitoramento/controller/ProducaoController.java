package com.senai.monitoramento.controller;

import java.util.LinkedHashMap;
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
import com.senai.monitoramento.models.Producao;
import com.senai.monitoramento.service.MaquinaService;
import com.senai.monitoramento.service.ProducaoService;

@RestController
@RequestMapping("/producao")
public class ProducaoController {

    private final ProducaoService producaoService;
    private final MaquinaService maquinaService;

    public ProducaoController(ProducaoService producaoService, MaquinaService maquinaService) {
        this.producaoService = producaoService;
        this.maquinaService = maquinaService;
    }

    // GET /producao -> consulta todos os registros de producao e consumo (RF04)
    @GetMapping
    public ResponseEntity<List<Producao>> listar() {
        return ResponseEntity.ok(producaoService.listar());
    }

    // GET /producao/{id} -> consulta um registro
    @GetMapping("/{id}")
    public ResponseEntity<?> buscar(@PathVariable Long id) {
        Producao producao = producaoService.buscarPorId(id);
        if (producao == null) {
            return erro(HttpStatus.NOT_FOUND, "Registro de produção " + id + " não encontrado");
        }
        return ResponseEntity.ok(producao);
    }

    // POST /producao -> registra os dados de producao de uma maquina (RF02)
    @PostMapping
    public ResponseEntity<?> registrar(@RequestBody Producao producao) {
        ResponseEntity<?> invalido = validar(producao);
        if (invalido != null) {
            return invalido;
        }
        Producao novo = producaoService.registrar(producao);
        return ResponseEntity.status(HttpStatus.CREATED).body(novo);
    }

    // PUT /producao/{id} -> corrige um registro de producao
    @PutMapping("/{id}")
    public ResponseEntity<?> atualizar(@PathVariable Long id, @RequestBody Producao dados) {
        if (producaoService.buscarPorId(id) == null) {
            return erro(HttpStatus.NOT_FOUND, "Registro de produção " + id + " não encontrado");
        }
        ResponseEntity<?> invalido = validar(dados);
        if (invalido != null) {
            return invalido;
        }
        return ResponseEntity.ok(producaoService.atualizar(id, dados));
    }

    // DELETE /producao/{id} -> remove um registro
    @DeleteMapping("/{id}")
    public ResponseEntity<?> remover(@PathVariable Long id) {
        if (!producaoService.remover(id)) {
            return erro(HttpStatus.NOT_FOUND, "Registro de produção " + id + " não encontrado");
        }
        return ResponseEntity.ok(Map.of("mensagem", "Registro de produção " + id + " removido com sucesso"));
    }

    // GET /producao/maquina/{maquinaId} -> historico basico de producao e consumo da maquina
    @GetMapping("/maquina/{maquinaId}")
    public ResponseEntity<?> historico(@PathVariable Long maquinaId) {
        Maquina maquina = maquinaService.buscarPorId(maquinaId);
        if (maquina == null) {
            return erro(HttpStatus.NOT_FOUND, "Máquina " + maquinaId + " não encontrada");
        }

        List<Producao> registros = producaoService.listarPorMaquina(maquinaId);
        double consumoTotal = 0;
        int pecasTotal = 0;
        for (Producao p : registros) {
            consumoTotal += p.getConsumoKw();
            pecasTotal += p.getPecasProduzidas();
        }

        Map<String, Object> resposta = new LinkedHashMap<>();
        resposta.put("maquina", maquina.getNome());
        resposta.put("status", maquina.getStatus());
        resposta.put("totalRegistros", registros.size());
        resposta.put("consumoTotalKw", consumoTotal);
        resposta.put("pecasProduzidasTotal", pecasTotal);
        resposta.put("registros", registros);
        return ResponseEntity.ok(resposta);
    }

    private ResponseEntity<?> validar(Producao producao) {
        if (producao.getMaquinaId() == null || maquinaService.buscarPorId(producao.getMaquinaId()) == null) {
            return erro(HttpStatus.NOT_FOUND, "Máquina informada não está cadastrada");
        }
        if (producao.getConsumoKw() < 0 || producao.getPecasProduzidas() < 0) {
            return erro(HttpStatus.BAD_REQUEST, "Consumo e peças produzidas não podem ser negativos");
        }
        if (producao.getHorarioAcionamento() == null || producao.getHorarioAcionamento().isBlank()) {
            return erro(HttpStatus.BAD_REQUEST, "Informe o horário de acionamento");
        }
        return null;
    }

    private ResponseEntity<?> erro(HttpStatus status, String mensagem) {
        return ResponseEntity.status(status).body(Map.of("erro", mensagem));
    }
}
