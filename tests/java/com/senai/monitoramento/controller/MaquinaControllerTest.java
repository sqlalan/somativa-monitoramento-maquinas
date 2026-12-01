package com.senai.monitoramento.controller;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.jayway.jsonpath.JsonPath;

@SpringBootTest
@AutoConfigureMockMvc
class MaquinaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private Integer cadastrarMaquina(String nome) throws Exception {
        String json = """
                {
                  "nome": "%s",
                  "tipo": "Torno",
                  "setor": "Usinagem",
                  "status": "em operação"
                }
                """.formatted(nome);

        MvcResult resultado = mockMvc.perform(post("/maquinas/cadastro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andReturn();

        return JsonPath.read(resultado.getResponse().getContentAsString(), "$.id");
    }

    @Test
    void deveCadastrarMaquina() throws Exception {
        String json = """
                {
                  "nome": "Máquina CNC 05",
                  "tipo": "CNC",
                  "setor": "Usinagem",
                  "status": "em operação"
                }
                """;

        mockMvc.perform(post("/maquinas/cadastro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.nome").value("Máquina CNC 05"))
                .andExpect(jsonPath("$.tipo").value("CNC"))
                .andExpect(jsonPath("$.setor").value("Usinagem"))
                .andExpect(jsonPath("$.status").value("em operação"));
    }

    @Test
    void naoDeveCadastrarMaquinaSemNome() throws Exception {
        String json = """
                { "tipo": "CNC", "setor": "Usinagem", "status": "parada" }
                """;

        mockMvc.perform(post("/maquinas/cadastro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveListarMaquinasCadastradas() throws Exception {
        cadastrarMaquina("Torno 10");

        mockMvc.perform(get("/maquinas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()", greaterThanOrEqualTo(1)));
    }

    @Test
    void deveBuscarMaquinaPorId() throws Exception {
        Integer id = cadastrarMaquina("Torno 11");

        mockMvc.perform(get("/maquinas/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Torno 11"));
    }

    @Test
    void deveRetornar404ParaMaquinaInexistente() throws Exception {
        mockMvc.perform(get("/maquinas/9999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveAtualizarMaquina() throws Exception {
        Integer id = cadastrarMaquina("Torno 12");
        String json = """
                {
                  "nome": "Torno 12",
                  "tipo": "Torno",
                  "setor": "Manutenção",
                  "status": "em manutenção"
                }
                """;

        mockMvc.perform(put("/maquinas/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.setor").value("Manutenção"))
                .andExpect(jsonPath("$.status").value("em manutenção"));
    }

    @Test
    void deveRemoverMaquina() throws Exception {
        Integer id = cadastrarMaquina("Torno 13");

        mockMvc.perform(delete("/maquinas/" + id))
                .andExpect(status().isOk());

        mockMvc.perform(get("/maquinas/" + id))
                .andExpect(status().isNotFound());
    }
}
