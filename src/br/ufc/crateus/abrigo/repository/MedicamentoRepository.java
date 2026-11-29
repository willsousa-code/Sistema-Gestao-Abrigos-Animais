package br.ufc.crateus.abrigo.repository;

import br.ufc.crateus.abrigo.model.saude.Medicamento;

import java.util.List;


public class MedicamentoRepository extends RegistroMedicoRepository<Medicamento> {

    public List<Medicamento> listarEmUso() {
        return filtrar(Medicamento::isEmUso);
    }
}
