package br.ufc.crateus.abrigo.exception;


public class TratamentoCriticoException extends AbrigoException {

    private static final long serialVersionUID = 1L;

    public TratamentoCriticoException(String nomeAnimal) {
        super("O animal \"" + nomeAnimal + "\" está em tratamento crítico e não pode ser disponibilizado para adoção.");
    }

    @Override
    public String getTitulo() {
        return "Animal em tratamento crítico";
    }
}
