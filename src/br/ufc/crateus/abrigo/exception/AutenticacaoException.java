package br.ufc.crateus.abrigo.exception;


public class AutenticacaoException extends AbrigoException {

    private static final long serialVersionUID = 1L;

    public AutenticacaoException(String mensagem) {
        super(mensagem);
    }

    @Override
    public String getTitulo() {
        return "Falha no login";
    }
}
