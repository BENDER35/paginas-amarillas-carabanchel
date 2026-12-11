package es.madrid.carabanchel.paginasamarillas;

import java.text.Normalizer;
import java.util.Locale;

/** Utilidades de texto: normalización sin acentos, recorte y escape JSON. */
public final class Texto {

    private Texto() { }

    public static String normalizar(String texto) {
        if (texto == null) return "";
        String sinAcentos = Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "");
        return sinAcentos.toLowerCase(Locale.ROOT)
                .replaceAll("[^\\p{L}\\p{N}]+", " ")
                .trim()
                .replaceAll("\\s+", " ");
    }

    public static String recortar(String texto, int maximo) {
        if (texto == null) return "";
        String limpio = texto.replace('\n', ' ').replace('\r', ' ').replaceAll("\\s+", " ").trim();
        if (limpio.length() <= maximo) return limpio;
        if (maximo <= 1) return limpio.substring(0, maximo);
        return limpio.substring(0, maximo - 1) + "…";
    }

    public static String escaparJson(String texto) {
        if (texto == null) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < texto.length(); i++) {
            char c = texto.charAt(i);
            switch (c) {
                case '"'  -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\b' -> sb.append("\\b");
                case '\f' -> sb.append("\\f");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 0x20) sb.append(String.format("\\u%04x", (int) c));
                    else sb.append(c);
                }
            }
        }
        return sb.toString();
    }

    public static String plural(int cantidad, String singular, String plural) {
        return cantidad == 1 ? singular : plural;
    }
}
