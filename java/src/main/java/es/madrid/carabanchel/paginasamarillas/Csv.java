package es.madrid.carabanchel.paginasamarillas;

import java.util.ArrayList;
import java.util.List;

/**
 * Lector CSV mínimo, con soporte para campos entre comillas, comillas escapadas
 * ("") y finales de línea CRLF o LF. No depende de librerías externas.
 */
public final class Csv {

    private Csv() { }

    public static List<List<String>> parsear(String contenido, char separador) {
        List<List<String>> filas = new ArrayList<>();
        List<String> fila = new ArrayList<>();
        StringBuilder campo = new StringBuilder();
        boolean entreComillas = false;
        boolean campoIniciado = false;

        String texto = contenido;
        if (!texto.isEmpty() && texto.charAt(0) == '\uFEFF') {
            texto = texto.substring(1);
        }

        for (int i = 0; i < texto.length(); i++) {
            char c = texto.charAt(i);
            if (entreComillas) {
                if (c == '"') {
                    if (i + 1 < texto.length() && texto.charAt(i + 1) == '"') {
                        campo.append('"');
                        i++;
                    } else {
                        entreComillas = false;
                    }
                } else {
                    campo.append(c);
                }
            } else if (c == '"') {
                entreComillas = true;
                campoIniciado = true;
            } else if (c == separador) {
                fila.add(campo.toString());
                campo.setLength(0);
                campoIniciado = false;
            } else if (c == '\n') {
                fila.add(campo.toString());
                campo.setLength(0);
                campoIniciado = false;
                if (!filaVacia(fila)) filas.add(fila);
                fila = new ArrayList<>();
            } else if (c == '\r') {
                // Se ignora; el salto real se procesa con '\n'.
            } else {
                campo.append(c);
                campoIniciado = true;
            }
        }

        if (campoIniciado || campo.length() > 0 || !fila.isEmpty()) {
            fila.add(campo.toString());
            if (!filaVacia(fila)) filas.add(fila);
        }
        return filas;
    }

    private static boolean filaVacia(List<String> fila) {
        for (String valor : fila) {
            if (valor != null && !valor.isBlank()) return false;
        }
        return true;
    }
}
