package com.senai.monitoramento.controller;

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
class ProducaoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private static final String PRODUCAO_JSON = """
            {
              "maquinaId": 1,
              "consumoKw": 12.5,
              "horarioAcionamento": "08:30",
              "pecasProduzidas": 150
            }
            """;

    private Integer registrarProducao() throws Exception {
        MvcResult resultado = mockMvc.perform(post("/producao")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(PRODUCAO_JSON))
                .andExpect(status().isCreated())
                .andReturn();
        return JsonPath.read(resultado.getResponse().getContentAsString(), "$.id");
    }

    @Test
    void deveRegistrarDadosDeProducao() throws Exception {
        mockMvc.perform(post("/producao")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(PRODUCAO_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.maquinaId").value(1))
                .andExpect(jsonPath("$.consumoKw").value(12.5))
                .andExpect(jsonPath("$.horarioAcionamento").value("08:30"))
                .andExpect(jsonPath("$.pecasProduzidas").value(150));
    }

    @Test
    void naoDeveRegistrarProducaoDeMaquinaInexistente() throws Exception {
        String json = """
                { "maquinaId": 9999, "consumoKw": 5.0, "horarioAcionamento": "10:00", "pecasProduzidas": 10 }
                """;

        mockMvc.perform(post("/producao")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isNotFound());
    }

    @Test
    void naoDeveRegistrarConsumoNegativo() throws Exception {
        String json = """
                { "maquinaId": 1, "consumoKw": -3.0, "horarioAcionamento": "10:00", "pecasProduzidas": 10 }
                """;

        mockMvc.perform(post("/producao")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveConsultarDadosDeProducao() throws Exception {
        mockMvc.perform(get("/producao"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void deveConsultarHistoricoDaMaquina() throws Exception {
        registrarProducao();

        mockMvc.perform(get("/producao/maquina/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalRegistros").isNumber())
                .andExpect(jsonPath("$.consumoTotalKw").isNumber())
                .andExpect(jsonPath("$.pecasProduzidasTotal").isNumber())
                .andExpect(jsonPath("$.registros").isArray());
    }

    @Test
    void deveAtualizarRegistroDeProducao() throws Exception {
        Integer id = registrarProducao();
        String json = """
                { "maquinaId": 1, "consumoKw": 15.0, "horarioAcionamento": "09:00", "pecasProduzidas": 180 }
                """;

        mockMvc.perform(put("/producao/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.consumoKw").value(15.0))
                .andExpect(jsonPath("$.pecasProduzidas").value(180));
    }

    @Test
    void deveRemoverRegistroDeProducao() throws Exception {
        Integer id = registrarProducao();

        mockMvc.perform(delete("/producao/" + id))
                .andExpect(status().isOk());

        mockMvc.perform(get("/producao/" + id))
                .andExpect(status().isNotFound());
    }
}
