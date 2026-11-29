package br.ufc.crateus.abrigo.interfaces;


public interface Autenticavel {

    String getEmail();

    
    boolean autenticar(String senha);
}
