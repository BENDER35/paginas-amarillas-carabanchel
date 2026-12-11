package es.madrid.carabanchel.paginasamarillas;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Motor de búsqueda con coincidencia sin acentos y puntuación por relevancia. */
public final class Buscador {

    public record Resultado(Contacto contacto, int puntuacion) { }

    private static final Map<String, Integer> ORDEN_TIPO = Map.of(
            "persona", 0,
            "sede", 1,
            "oficina", 2,
            "servicio", 3
    );

    private Buscador() { }

    public static List<Resultado> buscar(List<Contacto> contactos, String consulta, String tipo, int limite) {
        String consultaNormalizada = Texto.normalizar(consulta);
        String[] terminos = consultaNormalizada.isBlank() ? new String[0] : consultaNormalizada.split(" ");
        String tipoNormalizado = normalizarTipo(tipo);

        List<Resultado> resultados = new ArrayList<>();
        for (Contacto c : contactos) {
            if (tipoNormalizado != null && !tipoNormalizado.equals(c.tipo().toLowerCase(Locale.ROOT))) {
                continue;
            }
            if (terminos.length == 0) {
                resultados.add(new Resultado(c, 0));
                continue;
            }

            String texto = Texto.normalizar(c.textoBusqueda());
            boolean coincide = true;
            for (String termino : terminos) {
                if (!texto.contains(termino)) {
                    coincide = false;
                    break;
                }
            }
            if (!coincide) continue;

            resultados.add(new Resultado(c, puntuar(c, consultaNormalizada, terminos)));
        }

        resultados.sort(Comparator
                .comparingInt(Resultado::puntuacion).reversed()
                .thenComparingInt(r -> ORDEN_TIPO.getOrDefault(r.contacto().tipo().toLowerCase(Locale.ROOT), 9))
                .thenComparing(r -> Texto.normalizar(r.contacto().nombre())));

        if (limite > 0 && resultados.size() > limite) {
            return new ArrayList<>(resultados.subList(0, limite));
        }
        return resultados;
    }

    private static int puntuar(Contacto c, String consulta, String[] terminos) {
        String nombre = Texto.normalizar(c.nombre());
        String persona = Texto.normalizar(c.persona());
        String cargo = Texto.normalizar(c.cargo());
        String unidad = Texto.normalizar(c.unidad());
        String telefono = Texto.normalizar(c.telefono());
        String email = Texto.normalizar(c.email());
        String direccion = Texto.normalizar(c.direccion());
        String notas = Texto.normalizar(c.notas());

        int puntos = 0;
        if (nombre.equals(consulta)) puntos += 120;
        else if (nombre.contains(consulta)) puntos += 40;
        if (persona.equals(consulta)) puntos += 120;
        else if (persona.contains(consulta)) puntos += 40;
        if (c.id().equalsIgnoreCase(consulta)) puntos += 150;

        for (String termino : terminos) {
            if (nombre.contains(termino)) puntos += 8;
            if (persona.contains(termino)) puntos += 7;
            if (cargo.contains(termino)) puntos += 5;
            if (unidad.contains(termino)) puntos += 4;
            if (telefono.contains(termino)) puntos += 5;
            if (email.contains(termino)) puntos += 5;
            if (direccion.contains(termino)) puntos += 3;
            if (notas.contains(termino)) puntos += 1;
        }
        return puntos;
    }

    public static String normalizarTipo(String tipo) {
        if (tipo == null || tipo.isBlank()) return null;
        String t = Texto.normalizar(tipo);
        return switch (t) {
            case "persona", "personas", "contacto", "contactos" -> "persona";
            case "sede", "sedes" -> "sede";
            case "oficina", "oficinas" -> "oficina";
            case "servicio", "servicios", "centro", "centros" -> "servicio";
            case "todo", "todos", "todas" -> null;
            default -> t;
        };
    }

    public static List<Contacto> ordenarTodos(List<Contacto> contactos) {
        List<Contacto> copia = new ArrayList<>(contactos);
        copia.sort(Comparator
                .comparingInt((Contacto c) -> ORDEN_TIPO.getOrDefault(c.tipo().toLowerCase(Locale.ROOT), 9))
                .thenComparing(c -> Texto.normalizar(c.nombre())));
        return copia;
    }
}
