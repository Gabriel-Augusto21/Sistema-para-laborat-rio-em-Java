package util;

public class Validador {

    public static boolean validarEmail(String email) {
        if (email == null || email.isEmpty()) {
            return true; // Email é opcional
        }
        return email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Z|a-z]{2,}$");
    }

    public static boolean validarTelefone(String telefone) {
        if (telefone == null || telefone.isEmpty()) {
            return true;
        }
        String limpo = telefone.replaceAll("[^0-9]", "");
        return limpo.length() >= 10 && limpo.length() <= 11;
    }

    public static boolean validarCRO(String cro) {
        if (cro == null || cro.isEmpty()) {
            return false; 
        }
        return cro.matches("^[0-9]{5,6}$");
    }

    public static boolean validarCampoObrigatorio(String campo) {
        return campo != null && !campo.trim().isEmpty();
    }

    public static boolean validarValor(String valor) {
        if (valor == null || valor.isEmpty()) {
            return true; 
        }
        try {
            double d = Double.parseDouble(valor.replace(",", "."));
            return d >= 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static String formatarValor(double valor) {
        return String.format("R$ %.2f", valor);
    }

    public static String limparString(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.trim().replaceAll("\\s+", " ");
    }

    public static boolean validarDataBrasileira(String data) {
        if (data == null || data.isEmpty()) {
            return false;
        }
        return data.matches("^(0[1-9]|[12][0-9]|3[01])/(0[1-9]|1[0-2])/([0-9]{4})$");
    }
}