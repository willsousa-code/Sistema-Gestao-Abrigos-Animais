package br.ufc.crateus.abrigo.exception;


public class VacinacaoDuplicadaException extends AbrigoException {

    private static final long serialVersionUID = 1L;

    public VacinacaoDuplicadaException(String vacina, String animal, String data) {
        super("A vacina \"" + vacina + "\" já foi registrada para " + animal + " em " + data + ".");
    }

    @Override
    public String getTitulo() {
        return "Vacinação duplicada";
    }
}
