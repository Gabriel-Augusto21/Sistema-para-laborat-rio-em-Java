package util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class FormatadorData {
    
    private static final DateTimeFormatter FORMATO_DATA_BR = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FORMATO_DATA_HORA_BR = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    private static final DateTimeFormatter FORMATO_DATA_HORA_CURTO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter FORMATO_ISO = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public static String formatarData(LocalDate data) {
        if (data == null) {
            return "";
        }
        return data.format(FORMATO_DATA_BR);
    }

    public static String formatarDataHora(LocalDateTime dataHora) {
        if (dataHora == null) {
            return "";
        }
        return dataHora.format(FORMATO_DATA_HORA_BR);
    }

    public static String formatarDataHoraCurto(LocalDateTime dataHora) {
        if (dataHora == null) {
            return "";
        }
        return dataHora.format(FORMATO_DATA_HORA_CURTO);
    }

    public static LocalDate converterParaLocalDate(String data) {
        if (data == null || data.isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(data, FORMATO_DATA_BR);
        } catch (Exception e) {
            System.err.println("Erro ao converter data: " + e.getMessage());
            return null;
        }
    }

    public static LocalDate converterISOParaLocalDate(String data) {
        if (data == null || data.isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(data, FORMATO_ISO);
        } catch (Exception e) {
            System.err.println("Erro ao converter data ISO: " + e.getMessage());
            return null;
        }
    }

    public static String obterHojeFormatado() {
        return formatarData(LocalDate.now());
    }

    public static long calcularDiasAtraso(LocalDate dataPrevista) {
        if (dataPrevista == null) {
            return 0;
        }
        LocalDate hoje = LocalDate.now();
        if (hoje.isAfter(dataPrevista)) {
            return java.time.temporal.ChronoUnit.DAYS.between(dataPrevista, hoje);
        }
        return 0;
    }

    public static boolean ehDataFutura(LocalDate data) {
        if (data == null) {
            return false;
        }
        return data.isAfter(LocalDate.now());
    }

    public static boolean ehDataPassada(LocalDate data) {
        if (data == null) {
            return false;
        }
        return data.isBefore(LocalDate.now());
    }

    public static String formatarDataISO(LocalDate data) {
        if (data == null) {
            return "";
        }
        return data.format(FORMATO_ISO);
    }
}