package br.ufc.crateus.abrigo.exception;

public class SolicitacaoInvalidaException extends AbrigoException {

    private static final long serialVersionUID = 1L;

    public SolicitacaoInvalidaException(String mensagem) {
        super(mensagem);
    }

    @Override
    public String getTitulo() {
        return "Solicitação de adoção inválida";
    }
}
