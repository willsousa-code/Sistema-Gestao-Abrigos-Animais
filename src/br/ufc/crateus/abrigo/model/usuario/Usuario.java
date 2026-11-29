package br.ufc.crateus.abrigo.model.usuario;

import br.ufc.crateus.abrigo.interfaces.Autenticavel;
import br.ufc.crateus.abrigo.interfaces.Identificavel;
import br.ufc.crateus.abrigo.util.GeradorId;
import br.ufc.crateus.abrigo.util.SenhaUtil;

import java.time.LocalDate;
import java.util.Collections;
import java.util.Objects;
import java.util.Set;


public abstract class Usuario implements Identificavel, Autenticavel {

    private final int id;
    private String nome;
    private String email;
    private String telefone;
  
    private String senhaHash;
    private boolean ativo;
    private final LocalDate dataCadastro;

    protected Usuario(String nome, String email, String senha, String telefone) {
        this.id = GeradorId.proximo(Usuario.class);
        this.nome = nome;
        this.email = email;
        this.telefone = telefone;
        this.senhaHash = SenhaUtil.gerarHash(senha);
        this.ativo = true;
        this.dataCadastro = LocalDate.now();
    }

    public abstract TipoUsuario getTipo();

    
    protected abstract Set<Permissao> definirPermissoes();

    
    public abstract String getDetalhePerfil();

    
    public final boolean possuiPermissao(Permissao permissao) {
        return ativo && definirPermissoes().contains(permissao);
    }

    public Set<Permissao> getPermissoes() {
        return Collections.unmodifiableSet(definirPermissoes());
    }

    @Override
    public boolean autenticar(String senha) {
        return SenhaUtil.conferir(senha, senhaHash);
    }

    
    public boolean alterarSenha(String senhaAtual, String novaSenha) {
        if (!autenticar(senhaAtual)) {
            return false;
        }
        this.senhaHash = SenhaUtil.gerarHash(novaSenha);
        return true;
    }

    
    public void redefinirSenha(String novaSenha) {
        this.senhaHash = SenhaUtil.gerarHash(novaSenha);
    }

    
    @Override
    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    @Override
    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    public LocalDate getDataCadastro() {
        return dataCadastro;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Usuario outro)) {
            return false;
        }
        return id == outro.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return nome + " (" + getTipo().getDescricao() + ")";
    }
}
