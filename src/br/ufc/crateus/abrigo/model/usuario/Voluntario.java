package br.ufc.crateus.abrigo.model.usuario;

import java.util.EnumSet;
import java.util.Set;

/** Voluntário da ONG: acompanha animais, participa de ações e pode solicitar adoções. */
public class Voluntario extends Usuario {

    private static final Set<Permissao> PERMISSOES = EnumSet.of(
            Permissao.VISUALIZAR_ANIMAIS,
            Permissao.SOLICITAR_ADOCAO,
            Permissao.INSCREVER_ATIVIDADE);

    private String disponibilidade;
    private String areasInteresse;

    public Voluntario(String nome, String email, String senha, String telefone,
                      String disponibilidade, String areasInteresse) {
        super(nome, email, senha, telefone);
        this.disponibilidade = disponibilidade;
        this.areasInteresse = areasInteresse;
    }

    @Override
    public TipoUsuario getTipo() {
        return TipoUsuario.VOLUNTARIO;
    }

    @Override
    protected Set<Permissao> definirPermissoes() {
        return PERMISSOES;
    }

    @Override
    public String getDetalhePerfil() {
        return "Disponibilidade: " + (disponibilidade == null || disponibilidade.isBlank() ? "não informada" : disponibilidade);
    }

    public String getDisponibilidade() {
        return disponibilidade;
    }

    public void setDisponibilidade(String disponibilidade) {
        this.disponibilidade = disponibilidade;
    }

    public String getAreasInteresse() {
        return areasInteresse;
    }

    public void setAreasInteresse(String areasInteresse) {
        this.areasInteresse = areasInteresse;
    }
}
