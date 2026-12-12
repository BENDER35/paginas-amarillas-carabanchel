package es.madrid.carabanchel.paginasamarillas;

import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Presentación por consola en texto y JSON. */
public final class Salida {

    public static final String PROGRAMA = "Páginas Amarillas del Ayuntamiento de Carabanchel";

    private Salida() { }

    public static void cabecera() {
        System.out.println("==============================================================");
        System.out.println("  " + PROGRAMA);
        System.out.println("  Directorio de contacto y personas de referencia");
        System.out.println("==============================================================");
        System.out.println();
    }

    public static void resultados(List<Buscador.Resultado> resultados, String consulta, int total) {
        if (resultados.isEmpty()) {
            sinResultados(consulta);
            return;
        }
        String etiqueta = consulta == null || consulta.isBlank()
                ? "Mostrando " + resultados.size() + " de " + total + " fichas"
                : resultados.size() + " " + Texto.plural(resultados.size(), "resultado", "resultados")
                  + " para \"" + consulta + "\"";
        System.out.println(etiqueta);
        System.out.println();
        System.out.printf(Locale.ROOT, "%-30s %-8s %-44s %-34s %-22s%n",
                "ID", "TIPO", "NOMBRE", "PERSONA / CARGO", "TELÉFONO");
        System.out.println("-".repeat(144));
        for (Buscador.Resultado r : resultados) {
            Contacto c = r.contacto();
            System.out.printf(Locale.ROOT, "%-30s %-8s %-44s %-34s %-22s%n",
                    Texto.recortar(c.id(), 30),
                    Texto.recortar(c.tipo(), 8),
                    Texto.recortar(c.nombre(), 44),
                    Texto.recortar(c.personaYCargo(), 34),
                    Texto.recortar(c.telefono(), 22));
        }
        System.out.println("-".repeat(144));
        System.out.println("Usa 'ver <ID>' para consultar la ficha completa. Ejemplo: ver jmd-carabanchel");
    }

    public static void sinResultados(String consulta) {
        System.out.println("No se han encontrado fichas para \"" + consulta + "\".");
        System.out.println();
        System.out.println("Sugerencias:");
        System.out.println("  - Prueba con una palabra más general: carabanchel, servicios sociales, cultura...");
        System.out.println("  - La búsqueda ignora mayúsculas y acentos.");
        System.out.println("  - Consulta todos los tipos con: listar");
        System.out.println("  - Teléfono general de atención municipal: 010 (914 800 010 desde fuera de Madrid).");
    }

    public static void ficha(Contacto c) {
        System.out.println("==============================================================");
        System.out.println("  " + c.nombre());
        System.out.println("==============================================================");
        campo("ID", c.id());
        campo("Tipo", c.tipo());
        if (!c.persona().isBlank() && !c.persona().equalsIgnoreCase(c.nombre())) {
            campo("Persona de referencia", c.persona());
        }
        campo("Cargo", c.cargo());
        campo("Unidad / organismo", c.unidad());
        campo("Dirección", c.direccionCompleta());
        campo("Teléfono", c.telefono());
        campo("Correo electrónico", c.email());
        campo("Horario", c.horario());
        campo("Web", c.web());
        campo("Notas", c.notas());
        System.out.println("--------------------------------------------------------------");
        campo("Fuente", c.fuente());
        campo("Datos actualizados", c.actualizado());
        System.out.println();
    }

    private static void campo(String etiqueta, String valor) {
        if (valor == null || valor.isBlank()) return;
        System.out.printf(Locale.ROOT, "%-24s %s%n", etiqueta + ":", valor);
    }

    public static void tipos(Map<String, Integer> conteo) {
        System.out.println("Tipos de ficha disponibles:");
        System.out.println();
        String[] orden = {"persona", "sede", "oficina", "servicio"};
        for (String tipo : orden) {
            int n = conteo.getOrDefault(tipo, 0);
            if (n > 0) {
                System.out.printf(Locale.ROOT, "  %-10s %3d %s%n", tipo, n,
                        Texto.plural(n, "ficha", "fichas"));
            }
        }
        for (Map.Entry<String, Integer> e : conteo.entrySet()) {
            if (!List.of(orden).contains(e.getKey())) {
                System.out.printf(Locale.ROOT, "  %-10s %3d %s%n", e.getKey(), e.getValue(),
                        Texto.plural(e.getValue(), "ficha", "fichas"));
            }
        }
        System.out.println();
        System.out.println("Filtra con: listar --tipo=persona|sede|oficina|servicio");
    }

    public static void ayuda() {
        System.out.println("USO");
        System.out.println("  java -jar paginas-amarillas-carabanchel.jar [COMANDO] [OPCIONES]");
        System.out.println("  ./iniciar.sh                     (Linux, menú interactivo)");
        System.out.println("  iniciar.bat                      (Windows, menú interactivo)");
        System.out.println();
        System.out.println("COMANDOS");
        System.out.println("  buscar <texto>       Busca por nombre, persona, cargo, dirección, teléfono, email...");
        System.out.println("  listar               Muestra todas las fichas.");
        System.out.println("  ver <ID>             Muestra la ficha completa de un registro.");
        System.out.println("  tipos                Cuenta las fichas por tipo.");
        System.out.println("  donde                Indica qué archivo de datos se está usando.");
        System.out.println("  ayuda                Muestra esta ayuda.");
        System.out.println("  version              Muestra la versión del programa.");
        System.out.println();
        System.out.println("OPCIONES");
        System.out.println("  --tipo=TIPO          Filtra por persona, sede, oficina o servicio.");
        System.out.println("  --limite=N           Número máximo de resultados (por defecto 20; 0 = sin límite).");
        System.out.println("  --json               Salida en JSON (para integrar con otros programas).");
        System.out.println("  --datos=RUTA         Usa un archivo CSV alternativo.");
        System.out.println();
        System.out.println("EJEMPLOS");
        System.out.println("  buscar Carlos Izquierdo");
        System.out.println("  buscar servicios sociales");
        System.out.println("  buscar 915 133 085");
        System.out.println("  listar --tipo=persona");
        System.out.println("  ver jmd-carabanchel");
        System.out.println("  buscar cultura --json");
        System.out.println();
        System.out.println("La búsqueda no distingue mayúsculas ni acentos. Los datos proceden del");
        System.out.println("Portal de Datos Abiertos del Ayuntamiento de Madrid (fecha de extracción:");
        System.out.println("2026-12-11). Carabanchel es un distrito de Madrid; su órgano competente es");
        System.out.println("la Junta Municipal de Distrito de Carabanchel.");
    }

    public static void version(String version, String origenDatos) {
        System.out.println(PROGRAMA + " " + version);
        System.out.println("Versión Java: " + System.getProperty("java.version"));
        System.out.println("Sistema: " + System.getProperty("os.name") + " " + System.getProperty("os.arch"));
        System.out.println("Datos: " + origenDatos);
        System.out.println("Licencia del código: MIT. Datos: Ayuntamiento de Madrid (datos abiertos).");
    }

    public static void donde(Directorio directorio) {
        System.out.println("Origen de los datos: " + directorio.origen());
        System.out.println("Fichas cargadas: " + directorio.contactos().size());
    }

    public static String json(List<Buscador.Resultado> resultados) {
        StringBuilder sb = new StringBuilder();
        sb.append("[\n");
        for (int i = 0; i < resultados.size(); i++) {
            sb.append(jsonContacto(resultados.get(i).contacto(), "  "));
            if (i + 1 < resultados.size()) sb.append(',');
            sb.append('\n');
        }
        sb.append("]\n");
        return sb.toString();
    }

    public static String json(Contacto c) {
        return jsonContacto(c, "") + "\n";
    }

    public static String jsonTipos(Map<String, Integer> conteo) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        int i = 0;
        for (Map.Entry<String, Integer> e : conteo.entrySet()) {
            sb.append("  \"").append(Texto.escaparJson(e.getKey())).append("\": ").append(e.getValue());
            if (++i < conteo.size()) sb.append(',');
            sb.append('\n');
        }
        sb.append("}\n");
        return sb.toString();
    }

    private static String jsonContacto(Contacto c, String sangria) {
        StringBuilder sb = new StringBuilder();
        sb.append(sangria).append("{\n");
        String[][] campos = {
                {"id", c.id()}, {"tipo", c.tipo()}, {"nombre", c.nombre()},
                {"persona", c.persona()}, {"cargo", c.cargo()}, {"unidad", c.unidad()},
                {"distrito", c.distrito()}, {"direccion", c.direccion()},
                {"codigo_postal", c.codigoPostal()}, {"localidad", c.localidad()},
                {"telefono", c.telefono()}, {"email", c.email()}, {"horario", c.horario()},
                {"web", c.web()}, {"fuente", c.fuente()}, {"actualizado", c.actualizado()},
                {"notas", c.notas()}
        };
        for (int i = 0; i < campos.length; i++) {
            sb.append(sangria).append("  \"").append(campos[i][0]).append("\": \"")
              .append(Texto.escaparJson(campos[i][1])).append('"');
            if (i + 1 < campos.length) sb.append(',');
            sb.append('\n');
        }
        sb.append(sangria).append('}');
        return sb.toString();
    }
}
