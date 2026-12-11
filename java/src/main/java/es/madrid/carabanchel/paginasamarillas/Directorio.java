package es.madrid.carabanchel.paginasamarillas;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Carga y consulta el directorio local de Carabanchel. */
public final class Directorio {

    public static final String RECURSO_DATOS = "/datos/directorio_carabanchel.csv";
    public static final String NOMBRE_ARCHIVO = "directorio_carabanchel.csv";

    private final List<Contacto> contactos;
    private final String origen;

    private Directorio(List<Contacto> contactos, String origen) {
        this.contactos = List.copyOf(contactos);
        this.origen = origen;
    }

    public List<Contacto> contactos() {
        return contactos;
    }

    public String origen() {
        return origen;
    }

    public static Directorio cargar(String rutaExplicita) {
        String ruta = rutaExplicita;
        if (ruta == null || ruta.isBlank()) {
            ruta = System.getenv("PAGINAS_AMARILLAS_DATOS");
        }

        if (ruta != null && !ruta.isBlank()) {
            return cargarDesdeArchivo(Path.of(ruta), "archivo indicado por el usuario");
        }

        for (Path candidato : candidatosLocales()) {
            if (Files.isRegularFile(candidato)) {
                return cargarDesdeArchivo(candidato, "archivo local");
            }
        }

        try (InputStream entrada = Directorio.class.getResourceAsStream(RECURSO_DATOS)) {
            if (entrada != null) {
                String contenido = new String(entrada.readAllBytes(), StandardCharsets.UTF_8);
                return new Directorio(parsear(contenido), "datos incluidos en el programa");
            }
        } catch (IOException e) {
            throw new IllegalStateException("No se pudieron leer los datos incluidos: " + e.getMessage(), e);
        }

        throw new IllegalStateException(
                "No se encontró " + NOMBRE_ARCHIVO + ". Ejecuta el programa desde la carpeta del proyecto " +
                "o indica la ruta con --datos=RUTA.");
    }

    private static List<Path> candidatosLocales() {
        List<Path> candidatos = new ArrayList<>();
        Path cwd = Path.of("").toAbsolutePath();
        candidatos.add(cwd.resolve("datos").resolve(NOMBRE_ARCHIVO));
        candidatos.add(cwd.resolve("..").resolve("datos").resolve(NOMBRE_ARCHIVO));
        candidatos.add(cwd.resolve(NOMBRE_ARCHIVO));

        try {
            Path codigo = Path.of(Directorio.class.getProtectionDomain()
                    .getCodeSource().getLocation().toURI());
            Path base = Files.isDirectory(codigo) ? codigo : codigo.getParent();
            if (base != null) {
                candidatos.add(base.resolve("datos").resolve(NOMBRE_ARCHIVO));
                candidatos.add(base.resolve("..").resolve("datos").resolve(NOMBRE_ARCHIVO));
                candidatos.add(base.resolve("..").resolve("..").resolve("datos").resolve(NOMBRE_ARCHIVO));
            }
        } catch (Exception ignored) {
            // Sin información de ubicación: se usan solo las rutas relativas.
        }
        return candidatos;
    }

    private static Directorio cargarDesdeArchivo(Path ruta, String tipoOrigen) {
        try {
            String contenido = Files.readString(ruta, StandardCharsets.UTF_8);
            return new Directorio(parsear(contenido), tipoOrigen + ": " + ruta.toAbsolutePath().normalize());
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer " + ruta + ": " + e.getMessage(), e);
        }
    }

    private static List<Contacto> parsear(String contenido) {
        List<List<String>> filas = Csv.parsear(contenido, ';');
        if (filas.isEmpty()) {
            throw new IllegalStateException("El archivo de datos está vacío.");
        }

        List<String> cabecera = filas.get(0);
        Map<String, Integer> indices = new LinkedHashMap<>();
        for (int i = 0; i < cabecera.size(); i++) {
            indices.put(cabecera.get(i).trim().toLowerCase(Locale.ROOT), i);
        }
        for (String obligatoria : List.of("id", "tipo", "nombre")) {
            if (!indices.containsKey(obligatoria)) {
                throw new IllegalStateException("Falta la columna obligatoria '" + obligatoria + "' en el CSV.");
            }
        }

        List<Contacto> contactos = new ArrayList<>();
        for (int f = 1; f < filas.size(); f++) {
            List<String> fila = filas.get(f);
            Map<String, String> campos = new LinkedHashMap<>();
            for (Map.Entry<String, Integer> entrada : indices.entrySet()) {
                int idx = entrada.getValue();
                campos.put(entrada.getKey(), idx < fila.size() ? fila.get(idx).trim() : "");
            }
            if (campos.get("id").isBlank() && campos.get("nombre").isBlank()) continue;
            contactos.add(new Contacto(campos));
        }
        return contactos;
    }

    public List<Contacto> porId(String id) {
        String buscado = Texto.normalizar(id);
        List<Contacto> exactos = new ArrayList<>();
        List<Contacto> parciales = new ArrayList<>();
        for (Contacto c : contactos) {
            String actual = Texto.normalizar(c.id());
            if (actual.equals(buscado)) exactos.add(c);
            else if (actual.startsWith(buscado)) parciales.add(c);
        }
        exactos.addAll(parciales);
        return exactos;
    }

    public Map<String, Integer> conteoTipos() {
        Map<String, Integer> conteo = new LinkedHashMap<>();
        for (Contacto c : contactos) {
            conteo.merge(c.tipo().toLowerCase(Locale.ROOT), 1, Integer::sum);
        }
        return conteo;
    }
}
