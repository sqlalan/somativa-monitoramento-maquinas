package com.senai.monitoramento.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.senai.monitoramento.models.Producao;

@Service
public class ProducaoService {

    private final List<Producao> registros = new ArrayList<>();
    private long proximoId = 1;

    public ProducaoService() {
        registrar(new Producao(null, 1L, 12.5, "08:30", 150));
        registrar(new Producao(null, 1L, 10.8, "13:00", 120));
        registrar(new Producao(null, 2L, 22.0, "07:45", 300));
    }

    public List<Producao> listar() {
        return registros;
    }

    public Producao buscarPorId(Long id) {
        for (Producao p : registros) {
            if (p.getId().equals(id)) {
                return p;
            }
        }
        return null;
    }

    public List<Producao> listarPorMaquina(Long maquinaId) {
        List<Producao> lista = new ArrayList<>();
        for (Producao p : registros) {
            if (p.getMaquinaId().equals(maquinaId)) {
                lista.add(p);
            }
        }
        return lista;
    }

    public Producao registrar(Producao producao) {
        producao.setId(proximoId++);
        registros.add(producao);
        return producao;
    }

    public Producao atualizar(Long id, Producao dados) {
        Producao producao = buscarPorId(id);
        if (producao == null) {
            return null;
        }
        producao.setMaquinaId(dados.getMaquinaId());
        producao.setConsumoKw(dados.getConsumoKw());
        producao.setHorarioAcionamento(dados.getHorarioAcionamento());
        producao.setPecasProduzidas(dados.getPecasProduzidas());
        return producao;
    }

    public boolean remover(Long id) {
        return registros.removeIf(p -> p.getId().equals(id));
    }
}
