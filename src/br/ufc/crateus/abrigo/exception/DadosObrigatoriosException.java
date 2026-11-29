package br.ufc.crateus.abrigo.exception;

import java.util.Collections;
import java.util.List;


public class DadosObrigatoriosException extends AbrigoException {

    private static final long serialVersionUID = 1L;

    private final transient List<String> campos;

    public DadosObrigatoriosException(String campo) {
        this(List.of(campo));
    }

    public DadosObrigatoriosException(List<String> campos) {
        super("Preencha corretamente: " + String.join(", ", campos) + ".");
        this.campos = List.copyOf(campos);
    }

    public List<String> getCampos() {
        return Collections.unmodifiableList(campos);
    }

    @Override
    public String getTitulo() {
        return "Dados obrigatórios ausentes";
    }
}
