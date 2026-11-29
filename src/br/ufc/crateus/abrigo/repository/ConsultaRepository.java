package br.ufc.crateus.abrigo.repository;

import br.ufc.crateus.abrigo.model.saude.Consulta;
import br.ufc.crateus.abrigo.model.saude.StatusConsulta;

import java.util.Comparator;
import java.util.List;


public class ConsultaRepository extends RegistroMedicoRepository<Consulta> {

    public List<Consulta> listarAgendadas() {
        List<Consulta> agendadas = filtrar(c -> c.getStatus() == StatusConsulta.AGENDADA);
        agendadas.sort(Comparator.comparing(Consulta::getDataHora));
        return agendadas;
    }
}
