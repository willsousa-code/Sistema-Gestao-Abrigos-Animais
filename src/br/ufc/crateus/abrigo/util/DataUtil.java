package br.ufc.crateus.abrigo.util;

import br.ufc.crateus.abrigo.exception.DadosObrigatoriosException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.time.temporal.ChronoUnit;
import java.util.Locale;


public final class DataUtil {

    private static final DateTimeFormatter FORMATO_DATA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter FORMATO_DATA_HORA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm").withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter FORMATO_MES =
            DateTimeFormatter.ofPattern("MMM/uuuu", Locale.of("pt", "BR"));

    private static final DateTimeFormatter FORMATO_MES_CURTO =
            DateTimeFormatter.ofPattern("MMM/uu", Locale.of("pt", "BR"));

    private DataUtil() {
    }

    public static String formatar(LocalDate data) {
        return data == null ? "-" : data.format(FORMATO_DATA);
    }

    public static String formatar(LocalDateTime dataHora) {
        return dataHora == null ? "-" : dataHora.format(FORMATO_DATA_HORA);
    }

    
    public static String formatarCurto(YearMonth mes) {
        return mes == null ? "-" : mes.format(FORMATO_MES_CURTO).replace(".", "");
    }

    public static String formatar(YearMonth mes) {
        return mes == null ? "-" : mes.format(FORMATO_MES);
    }

    
    public static LocalDate converterData(String texto, String campo) throws DadosObrigatoriosException {
        if (texto == null || texto.isBlank()) {
            throw new DadosObrigatoriosException(campo);
        }
        try {
            return LocalDate.parse(texto.trim(), FORMATO_DATA);
        } catch (DateTimeParseException e) {
            throw new DadosObrigatoriosException(campo + " (use o formato dd/mm/aaaa)");
        }
    }

    
    public static LocalDate converterDataOpcional(String texto, String campo) throws DadosObrigatoriosException {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        return converterData(texto, campo);
    }

    
    public static LocalDateTime converterDataHora(String texto, String campo) throws DadosObrigatoriosException {
        if (texto == null || texto.isBlank()) {
            throw new DadosObrigatoriosException(campo);
        }
        try {
            return LocalDateTime.parse(texto.trim(), FORMATO_DATA_HORA);
        } catch (DateTimeParseException e) {
            throw new DadosObrigatoriosException(campo + " (use o formato dd/mm/aaaa hh:mm)");
        }
    }

   
    public static long diasAte(LocalDate data) {
        return ChronoUnit.DAYS.between(LocalDate.now(), data);
    }

    public static boolean estaNoMes(LocalDate data, YearMonth mes) {
        return data != null && YearMonth.from(data).equals(mes);
    }
}
