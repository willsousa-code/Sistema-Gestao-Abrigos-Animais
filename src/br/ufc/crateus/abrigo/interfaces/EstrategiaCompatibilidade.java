package br.ufc.crateus.abrigo.interfaces;

import br.ufc.crateus.abrigo.model.adocao.Adocao;
import br.ufc.crateus.abrigo.model.adocao.Candidato;
import br.ufc.crateus.abrigo.model.adocao.ResultadoCompatibilidade;
import br.ufc.crateus.abrigo.model.animal.Animal;

import java.util.List;


public interface EstrategiaCompatibilidade {

    String getNome();

    ResultadoCompatibilidade calcular(Candidato candidato, Animal animal, List<Adocao> historicoCandidato);
}
