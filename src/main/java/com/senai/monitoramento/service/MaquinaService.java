package com.senai.monitoramento.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.senai.monitoramento.models.Maquina;

@Service
public class MaquinaService {

    private final List<Maquina> maquinas = new ArrayList<>();
    private long proximoId = 1;

    public MaquinaService() {
        // maquinas de exemplo para a API nao comecar vazia
        cadastrar(new Maquina(null, "Máquina CNC 01", "CNC", "Usinagem", "em operação"));
        cadastrar(new Maquina(null, "Prensa Hidráulica 02", "Prensa", "Estamparia", "parada"));
    }

    public List<Maquina> listar() {
        return maquinas;
    }

    public Maquina buscarPorId(Long id) {
        for (Maquina m : maquinas) {
            if (m.getId().equals(id)) {
                return m;
            }
        }
        return null;
    }

    public Maquina cadastrar(Maquina maquina) {
        maquina.setId(proximoId++);
        maquinas.add(maquina);
        return maquina;
    }

    public Maquina atualizar(Long id, Maquina dados) {
        Maquina maquina = buscarPorId(id);
        if (maquina == null) {
            return null;
        }
        maquina.setNome(dados.getNome());
        maquina.setTipo(dados.getTipo());
        maquina.setSetor(dados.getSetor());
        maquina.setStatus(dados.getStatus());
        return maquina;
    }

    public boolean remover(Long id) {
        return maquinas.removeIf(m -> m.getId().equals(id));
    }
}
