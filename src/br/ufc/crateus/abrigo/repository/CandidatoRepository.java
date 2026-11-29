package br.ufc.crateus.abrigo.repository;

import br.ufc.crateus.abrigo.model.adocao.Candidato;
import br.ufc.crateus.abrigo.model.usuario.Voluntario;

import java.util.Optional;

/** Armazena os candidatos à adoção. */
public class CandidatoRepository extends RepositorioEmMemoria<Candidato> {

    public Optional<Candidato> buscarPorVoluntario(Voluntario voluntario) {
        return filtrar(c -> voluntario.equals(c.getUsuarioVinculado())).stream().findFirst();
    }

    public Optional<Candidato> buscarPorEmail(String email) {
        return filtrar(c -> c.getEmail() != null && c.getEmail().equalsIgnoreCase(email)).stream().findFirst();
    }
}
