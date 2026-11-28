package br.ufc.crateus.abrigo.exception;


public class AbrigoException extends Exception {

    private static final long serialVersionUID = 1L;

    public AbrigoException(String mensagem) {
        super(mensagem);
    }

   
    public String getTitulo() {
        return "Operação não permitida";
    }
}

