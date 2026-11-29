package ui.validation;

import java.util.regex.Pattern;

/**
 * Validador centralizado de entradas para formularios y reglas de dominio.
 * Rechaza campos vacíos, valores compuestos únicamente por ceros o caracteres repetidos,
 * y exige formatos reales para documentos, teléfonos, correos y datos técnicos.
 */
public final class InputValidator {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern HAS_LETTER_PATTERN =
            Pattern.compile(".*[a-zA-ZáéíóúÁÉÍÓÚñÑ].*");
    private static final Pattern ALPHANUM_PATTERN =
            Pattern.compile(".*[a-zA-Z0-9áéíóúÁÉÍÓÚñÑ].*");

    private InputValidator() {}

    public static boolean esVacio(String s) {
        return s == null || s.trim().isEmpty();
    }

    public static boolean esBasuraOCeros(String s) {
        if (esVacio(s)) return true;
        String clean = s.trim().replaceAll("[\\s\\-_.]+", "");
        if (clean.isEmpty()) return true;
        if (clean.matches("0+")) return true;
        // Rechazar cadena de 4+ caracteres iguales (ej. 11111111, aaaa)
        if (clean.length() >= 4 && clean.chars().distinct().count() == 1) return true;
        return !ALPHANUM_PATTERN.matcher(clean).matches();
    }

    public static boolean contieneLetras(String s) {
        return s != null && HAS_LETTER_PATTERN.matcher(s).matches();
    }

    public static String validarDni(String dni) {
        if (esVacio(dni)) return "El DNI es obligatorio.";
        String v = dni.trim();
        if (!v.matches("\\d{8}")) return "El DNI debe tener exactamente 8 dígitos numéricos.";
        if (v.chars().distinct().count() == 1) return "El DNI ingresado no es válido (dígitos repetidos).";
        return null;
    }

    public static String validarRuc(String ruc) {
        if (esVacio(ruc)) return "El RUC es obligatorio.";
        String v = ruc.trim();
        if (!v.matches("\\d{11}") || (!v.startsWith("10") && !v.startsWith("20"))) {
            return "El RUC debe tener 11 dígitos y comenzar con 10 o 20.";
        }
        if (v.substring(2).chars().distinct().count() == 1) return "El RUC ingresado no es válido.";
        return null;
    }

    public static String validarNombre(String nombre, String etiqueta) {
        if (esVacio(nombre)) return etiqueta + " es obligatorio.";
        String v = nombre.trim();
        if (v.length() < 3) return etiqueta + " debe tener al menos 3 caracteres.";
        if (esBasuraOCeros(v) || !contieneLetras(v)) {
            return etiqueta + " debe contener letras válidas (no ceros ni solo números).";
        }
        return null;
    }

    public static String validarTelefono(String tel) {
        if (esVacio(tel)) return "El teléfono es obligatorio.";
        String digits = tel.trim().replaceAll("[\\s\\-+()]", "");
        if (!digits.matches("\\d{7,15}")) {
            return "Ingrese un teléfono válido (entre 7 y 15 dígitos).";
        }
        if (digits.chars().distinct().count() == 1) {
            return "El número de teléfono no es válido (dígitos repetidos).";
        }
        return null;
    }

    public static String validarEmail(String email) {
        if (esVacio(email)) return "El correo electrónico es obligatorio.";
        String v = email.trim();
        if (!EMAIL_PATTERN.matcher(v).matches()) {
            return "Ingrese un correo válido (ej. nombre@dominio.com).";
        }
        return null;
    }

    public static String validarDireccion(String dir) {
        if (esVacio(dir)) return "La dirección es obligatoria.";
        String v = dir.trim();
        if (v.length() < 5 || esBasuraOCeros(v) || !contieneLetras(v)) {
            return "Ingrese una dirección real de al menos 5 caracteres.";
        }
        return null;
    }

    public static String validarTextoTecnico(String texto, int minLen, String campo) {
        if (esVacio(texto)) return campo + " es obligatorio.";
        String v = texto.trim();
        if (v.length() < minLen) return campo + " debe tener al menos " + minLen + " caracteres.";
        if (esBasuraOCeros(v) || !contieneLetras(v)) {
            return campo + " debe describir información válida (no ceros ni solo números).";
        }
        return null;
    }

    public static String validarSerie(String serie) {
        if (esVacio(serie)) return "El número de serie es obligatorio.";
        String v = serie.trim();
        if (v.length() < 4 || esBasuraOCeros(v)) {
            return "Ingrese un número de serie válido (mínimo 4 caracteres, no ceros).";
        }
        return null;
    }

    public static String validarImei(String imei) {
        if (esVacio(imei)) return "El IMEI del smartphone es obligatorio.";
        String v = imei.trim();
        if (!v.matches("\\d{15}")) return "El IMEI debe tener exactamente 15 dígitos numéricos.";
        if (v.chars().distinct().count() == 1) return "El IMEI no es válido (dígitos repetidos o ceros).";
        return null;
    }

    public static String validarSku(String sku) {
        if (esVacio(sku)) return "El código SKU es obligatorio.";
        String v = sku.trim();
        if (v.length() < 3 || esBasuraOCeros(v) || !contieneLetras(v)) {
            return "Ingrese un código válido (ej. REP-005).";
        }
        return null;
    }

    public static String validarMontoPositivo(String raw, String campo) {
        if (esVacio(raw)) return campo + " es obligatorio.";
        try {
            double val = Double.parseDouble(raw.trim().replace(",", "."));
            if (Double.isNaN(val) || Double.isInfinite(val) || val <= 0.0) {
                return campo + " debe ser mayor a 0.";
            }
            return null;
        } catch (NumberFormatException e) {
            return campo + " debe ser un número válido mayor a 0.";
        }
    }

    public static String validarEnteroPositivo(String raw, String campo) {
        if (esVacio(raw)) return campo + " es obligatorio.";
        try {
            int val = Integer.parseInt(raw.trim());
            if (val <= 0) return campo + " debe ser mayor a 0.";
            return null;
        } catch (NumberFormatException e) {
            return campo + " debe ser un número entero mayor a 0.";
        }
    }
}
