package com.senai.monitoramento.controller;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {

    @Value("${app.versao}")
    private String versao;

    // GET / -> pagina inicial
    @GetMapping("/")
    public ResponseEntity<Map<String, Object>> inicio() {
        Map<String, Object> resposta = new LinkedHashMap<>();
        resposta.put("mensagem", "API de Monitoramento de Máquinas Industriais - CloudTech Solutions");
        resposta.put("endpoints", List.of(
                "GET /status",
                "GET /versao",
                "GET /maquinas",
                "GET /maquinas/{id}",
                "POST /maquinas/cadastro",
                "PUT /maquinas/{id}",
                "DELETE /maquinas/{id}",
                "GET /producao",
                "GET /producao/{id}",
                "GET /producao/maquina/{maquinaId}",
                "POST /producao",
                "PUT /producao/{id}",
                "DELETE /producao/{id}"));
        return ResponseEntity.ok(resposta);
    }

    // GET /status -> verifica se a aplicacao esta online (RF05)
    @GetMapping("/status")
    public ResponseEntity<Map<String, String>> status() {
        Map<String, String> resposta = new LinkedHashMap<>();
        resposta.put("status", "online");
        resposta.put("mensagem", "Aplicação de monitoramento em execução");
        return ResponseEntity.ok(resposta);
    }

    // GET /versao -> versao da aplicacao
    @GetMapping("/versao")
    public ResponseEntity<Map<String, String>> versao() {
        Map<String, String> resposta = new LinkedHashMap<>();
        resposta.put("aplicacao", "monitoramento-maquinas");
        resposta.put("versao", versao);
        return ResponseEntity.ok(resposta);
    }
}
