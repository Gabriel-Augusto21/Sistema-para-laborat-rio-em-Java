package util;

/**
 * Classe utilitária para validações de dados
 * @author Laboratório de Próteses
 */
public class Validador {

    /**
     * Valida um email
     */
    public static boolean validarEmail(String email) {
        if (email == null || email.isEmpty()) {
            return true; // Email é opcional
        }
        return email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Z|a-z]{2,}$");
    }

    /**
     * Valida um telefone (formato brasileiro)
     */
    public static boolean validarTelefone(String telefone) {
        if (telefone == null || telefone.isEmpty()) {
            return true; // Telefone é opcional
        }
        // Remove caracteres especiais
        String limpo = telefone.replaceAll("[^0-9]", "");
        return limpo.length() >= 10 && limpo.length() <= 11;
    }

    /**
     * Valida CRO (Conselho Regional de Odontologia)
     */
    public static boolean validarCRO(String cro) {
        if (cro == null || cro.isEmpty()) {
            return false; // CRO é obrigatório
        }
        // CRO tem formato numérico com 5-6 dígitos
        return cro.matches("^[0-9]{5,6}$");
    }

    /**
     * Valida se uma string não está vazia
     */
    public static boolean validarCampoObrigatorio(String campo) {
        return campo != null && !campo.trim().isEmpty();
    }

    /**
     * Valida um valor monetário
     */
    public static boolean validarValor(String valor) {
        if (valor == null || valor.isEmpty()) {
            return true; // Valor é opcional
        }
        try {
            double d = Double.parseDouble(valor.replace(",", "."));
            return d >= 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Formata um valor monetário
     */
    public static String formatarValor(double valor) {
        return String.format("R$ %.2f", valor);
    }

    /**
     * Limpa uma string removendo espaços extras
     */
    public static String limparString(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.trim().replaceAll("\\s+", " ");
    }

    /**
     * Valida data no formato dd/MM/yyyy
     */
    public static boolean validarDataBrasileira(String data) {
        if (data == null || data.isEmpty()) {
            return false;
        }
        return data.matches("^(0[1-9]|[12][0-9]|3[01])/(0[1-9]|1[0-2])/([0-9]{4})$");
    }
}