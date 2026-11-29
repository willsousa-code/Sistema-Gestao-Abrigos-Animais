package br.ufc.crateus.abrigo.service;

import br.ufc.crateus.abrigo.exception.AbrigoException;
import br.ufc.crateus.abrigo.interfaces.EstrategiaCompatibilidade;
import br.ufc.crateus.abrigo.model.adocao.Candidato;
import br.ufc.crateus.abrigo.model.adocao.ResultadoCompatibilidade;
import br.ufc.crateus.abrigo.model.animal.Animal;
import br.ufc.crateus.abrigo.model.usuario.Permissao;
import br.ufc.crateus.abrigo.model.usuario.Usuario;
import br.ufc.crateus.abrigo.repository.BancoDeDados;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


public class CompatibilidadeService {

    private final BancoDeDados db;
    private final AnimalService animalService;
    private EstrategiaCompatibilidade estrategia;

    public CompatibilidadeService(BancoDeDados db, AnimalService animalService, EstrategiaCompatibilidade estrategia) {
        this.db = db;
        this.animalService = animalService;
        this.estrategia = estrategia;
    }

    public ResultadoCompatibilidade calcular(Candidato candidato, Animal animal) {
        return estrategia.calcular(candidato, animal, db.getAdocoes().listarPorCandidato(candidato));
    }

    
    public List<ResultadoCompatibilidade> sugerirAdotantes(Usuario executor, int animalId, int limite)
            throws AbrigoException {
        ControleAcesso.exigir(executor, Permissao.GERENCIAR_CANDIDATOS);
        Animal animal = animalService.buscar(animalId);
        List<ResultadoCompatibilidade> resultados = new ArrayList<>();
        for (Candidato candidato : db.getCandidatos().listarTodos()) {
            resultados.add(calcular(candidato, animal));
        }
        Collections.sort(resultados);
        return resultados.subList(0, Math.min(limite, resultados.size()));
    }

    
    public List<ResultadoCompatibilidade> sugerirAnimais(Candidato candidato, int limite) {
        List<ResultadoCompatibilidade> resultados = new ArrayList<>();
        for (Animal animal : animalService.listarDisponiveis()) {
            resultados.add(calcular(candidato, animal));
        }
        Collections.sort(resultados);
        return resultados.subList(0, Math.min(limite, resultados.size()));
    }

    public EstrategiaCompatibilidade getEstrategia() {
        return estrategia;
    }

   
    public void setEstrategia(EstrategiaCompatibilidade estrategia) {
        this.estrategia = estrategia;
    }
}
