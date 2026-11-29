package br.ufc.crateus.abrigo.exception;


public class PermissaoNegadaException extends AbrigoException {

    private static final long serialVersionUID = 1L;

    public PermissaoNegadaException(String mensagem) {
        super(mensagem);
    }

    @Override
    public String getTitulo() {
        return "Usuário sem permissão";
    }
}
