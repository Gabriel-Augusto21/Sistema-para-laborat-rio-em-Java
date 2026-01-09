package util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Classe utilitária para formatação e conversão de datas
 * @author Laboratório de Próteses
 */
public class FormatadorData {
    
    // Formatadores
    private static final DateTimeFormatter FORMATO_DATA_BR = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FORMATO_DATA_HORA_BR = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    private static final DateTimeFormatter FORMATO_DATA_HORA_CURTO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter FORMATO_ISO = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    /**
     * Formata LocalDate para formato brasileiro (dd/MM/yyyy)
     */
    public static String formatarData(LocalDate data) {
        if (data == null) {
            return "";
        }
        return data.format(FORMATO_DATA_BR);
    }

    /**
     * Formata LocalDateTime para formato brasileiro (dd/MM/yyyy HH:mm:ss)
     */
    public static String formatarDataHora(LocalDateTime dataHora) {
        if (dataHora == null) {
            return "";
        }
        return dataHora.format(FORMATO_DATA_HORA_BR);
    }

    /**
     * Formata LocalDateTime para formato brasileiro curto (dd/MM/yyyy HH:mm)
     */
    public static String formatarDataHoraCurto(LocalDateTime dataHora) {
        if (dataHora == null) {
            return "";
        }
        return dataHora.format(FORMATO_DATA_HORA_CURTO);
    }

    /**
     * Converte string no formato brasileiro para LocalDate
     * @param data formato dd/MM/yyyy
     */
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

    /**
     * Converte string no formato ISO para LocalDate
     * @param data formato yyyy-MM-dd
     */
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

    /**
     * Obtém a data de hoje formatada
     */
    public static String obterHojeFormatado() {
        return formatarData(LocalDate.now());
    }

    /**
     * Calcula a diferença em dias entre duas datas
     */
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

    /**
     * Verifica se uma data é futura
     */
    public static boolean ehDataFutura(LocalDate data) {
        if (data == null) {
            return false;
        }
        return data.isAfter(LocalDate.now());
    }

    /**
     * Verifica se uma data é passada
     */
    public static boolean ehDataPassada(LocalDate data) {
        if (data == null) {
            return false;
        }
        return data.isBefore(LocalDate.now());
    }

    /**
     * Formata uma data para o padrão ISO (yyyy-MM-dd)
     */
    public static String formatarDataISO(LocalDate data) {
        if (data == null) {
            return "";
        }
        return data.format(FORMATO_ISO);
    }
}