package br.ufc.crateus.abrigo.model.usuario;


public enum TipoUsuario {
    VOLUNTARIO("Voluntário"),
    VETERINARIO("Veterinário"),
    ADMINISTRADOR("Administrador");

    private final String descricao;

    TipoUsuario(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    @Override
    public String toString() {
        return descricao;
    }
}
