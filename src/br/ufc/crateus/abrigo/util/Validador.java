package br.ufc.crateus.abrigo.util;

import br.ufc.crateus.abrigo.exception.DadosObrigatoriosException;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public final class Validador {

    private static final Pattern EMAIL =
            Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");

    private Validador() {
    }

    
    public static String obrigatorio(String valor, String campo) throws DadosObrigatoriosException {
        if (valor == null || valor.isBlank()) {
            throw new DadosObrigatoriosException(campo);
        }
        return valor.trim();
    }

    
    public static <T> T obrigatorio(T valor, String campo) throws DadosObrigatoriosException {
        if (valor == null) {
            throw new DadosObrigatoriosException(campo);
        }
        return valor;
    }

    
    public static void obrigatorios(String... paresCampoValor) throws DadosObrigatoriosException {
        List<String> ausentes = new ArrayList<>();
        for (int i = 0; i + 1 < paresCampoValor.length; i += 2) {
            String valor = paresCampoValor[i + 1];
            if (valor == null || valor.isBlank()) {
                ausentes.add(paresCampoValor[i]);
            }
        }
        if (!ausentes.isEmpty()) {
            throw new DadosObrigatoriosException(ausentes);
        }
    }

    public static String email(String email) throws DadosObrigatoriosException {
        String valor = obrigatorio(email, "E-mail").toLowerCase();
        if (!EMAIL.matcher(valor).matches()) {
            throw new DadosObrigatoriosException("E-mail válido");
        }
        return valor;
    }

    public static void senha(String senha) throws DadosObrigatoriosException {
        obrigatorio(senha, "Senha");
        if (senha.length() < Constantes.TAMANHO_MINIMO_SENHA) {
            throw new DadosObrigatoriosException(
                    "Senha com pelo menos " + Constantes.TAMANHO_MINIMO_SENHA + " caracteres");
        }
    }

    public static int inteiroNaoNegativo(String texto, String campo) throws DadosObrigatoriosException {
        String valor = obrigatorio(texto, campo);
        try {
            int numero = Integer.parseInt(valor);
            if (numero < 0) {
                throw new DadosObrigatoriosException(campo + " (não pode ser negativo)");
            }
            return numero;
        } catch (NumberFormatException e) {
            throw new DadosObrigatoriosException(campo + " (informe um número inteiro)");
        }
    }

    public static double decimalNaoNegativo(String texto, String campo) throws DadosObrigatoriosException {
        String valor = obrigatorio(texto, campo).replace(',', '.');
        try {
            double numero = Double.parseDouble(valor);
            if (numero < 0) {
                throw new DadosObrigatoriosException(campo + " (não pode ser negativo)");
            }
            return numero;
        } catch (NumberFormatException e) {
            throw new DadosObrigatoriosException(campo + " (informe um número)");
        }
    }

    /** Converte número opcional: vazio vira 0. */
    public static double decimalOpcional(String texto, String campo) throws DadosObrigatoriosException {
        if (texto == null || texto.isBlank()) {
            return 0;
        }
        return decimalNaoNegativo(texto, campo);
    }
}
