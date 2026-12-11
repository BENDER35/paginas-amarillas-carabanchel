package es.madrid.carabanchel.paginasamarillas;

import java.io.BufferedReader;
import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Punto de entrada de la versión Java (Linux). */
public final class Main {

    public static final String VERSION = "1.0.0";

    private record Opciones(String comando, List<String> argumentos, String tipo, int limite,
                            boolean json, String datos, boolean ayuda, boolean version) { }

    public static void main(String[] args) {
        configurarSalidaUtf8();
        Opciones opciones = parsear(args);

        if (opciones.ayuda()) {
            Salida.ayuda();
            return;
        }

        Directorio directorio;
        try {
            directorio = Directorio.cargar(opciones.datos());
        } catch (RuntimeException e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(3);
            return;
        }

        if (opciones.version()) {
            Salida.version(VERSION, directorio.origen());
            return;
        }

        if (opciones.comando() == null) {
            interactivo(directorio);
            return;
        }

        ejecutar(directorio, opciones);
    }

    private static void configurarSalidaUtf8() {
        try {
            System.setOut(new PrintStream(new FileOutputStream(FileDescriptor.out), true, StandardCharsets.UTF_8));
            System.setErr(new PrintStream(new FileOutputStream(FileDescriptor.err), true, StandardCharsets.UTF_8));
        } catch (RuntimeException ignored) {
            // Se mantiene la salida estándar del sistema.
        }
    }

    private static Opciones parsear(String[] args) {
        String tipo = null;
        int limite = 20;
        boolean json = false;
        String datos = null;
        boolean ayuda = false;
        boolean version = false;
        List<String> posicionales = new ArrayList<>();

        for (String arg : args) {
            if (arg.equals("-h") || arg.equals("--help") || arg.equals("ayuda") || arg.equals("help")) {
                ayuda = true;
            } else if (arg.equals("-v") || arg.equals("--version")) {
                version = true;
            } else if (arg.startsWith("--tipo=")) {
                tipo = arg.substring("--tipo=".length());
            } else if (arg.equals("--tipo") && posicionales.isEmpty()) {
                tipo = "";
            } else if (arg.startsWith("--limite=")) {
                limite = parsearEntero(arg.substring("--limite=".length()), 20);
            } else if (arg.startsWith("--datos=")) {
                datos = arg.substring("--datos=".length());
            } else if (arg.equals("--json")) {
                json = true;
            } else if (arg.startsWith("-")) {
                System.err.println("Opción no reconocida: " + arg + ". Usa --help para ver la ayuda.");
                System.exit(2);
            } else {
                posicionales.add(arg);
            }
        }

        String comando = posicionales.isEmpty() ? null : posicionales.remove(0).toLowerCase(Locale.ROOT);
        return new Opciones(comando, List.copyOf(posicionales), tipo, limite, json, datos, ayuda, version);
    }

    private static int parsearEntero(String valor, int porDefecto) {
        try {
            int n = Integer.parseInt(valor.trim());
            return Math.max(0, n);
        } catch (NumberFormatException e) {
            return porDefecto;
        }
    }

    private static void ejecutar(Directorio directorio, Opciones opciones) {
        String comando = opciones.comando();
        List<String> argumentos = opciones.argumentos();
        String consulta = String.join(" ", argumentos).trim();

        switch (comando) {
            case "buscar", "search", "b" -> {
                if (consulta.isBlank() && opciones.tipo() == null) {
                    System.out.println("Indica un texto a buscar. Ejemplo: buscar Carlos Izquierdo");
                    System.out.println("También puedes usar: listar --tipo=persona");
                    return;
                }
                buscar(directorio, consulta, opciones);
            }
            case "listar", "list", "ls" -> listar(directorio, opciones);
            case "ver", "show", "ficha" -> ver(directorio, consulta, opciones.json());
            case "tipos", "types" -> tipos(directorio, opciones.json());
            case "donde", "datos", "fuente" -> donde(directorio, opciones.json());
            case "interactivo", "menu", "menú" -> interactivo(directorio);
            case "version" -> Salida.version(VERSION, directorio.origen());
            case "ayuda", "help" -> Salida.ayuda();
            default -> {
                // Comodidad: si no se reconoce el comando, se interpreta como búsqueda.
                String texto = (comando + " " + consulta).trim();
                buscar(directorio, texto, opciones);
            }
        }
    }

    private static void buscar(Directorio directorio, String consulta, Opciones opciones) {
        int limite = opciones.limite();
        List<Buscador.Resultado> resultados = Buscador.buscar(
                directorio.contactos(), consulta, opciones.tipo(), limite);
        if (opciones.json()) {
            System.out.print(Salida.json(resultados));
            return;
        }
        Salida.cabecera();
        int total = Buscador.buscar(directorio.contactos(), consulta, opciones.tipo(), 0).size();
        Salida.resultados(resultados, consulta, total);
    }

    private static void listar(Directorio directorio, Opciones opciones) {
        List<Buscador.Resultado> resultados = Buscador.buscar(
                directorio.contactos(), "", opciones.tipo(), opciones.limite());
        if (opciones.json()) {
            System.out.print(Salida.json(resultados));
            return;
        }
        Salida.cabecera();
        int total = Buscador.buscar(directorio.contactos(), "", opciones.tipo(), 0).size();
        Salida.resultados(resultados, "", total);
    }

    private static void ver(Directorio directorio, String id, boolean json) {
        if (id.isBlank()) {
            System.out.println("Indica el ID de la ficha. Ejemplo: ver jmd-carabanchel");
            return;
        }
        List<Contacto> encontrados = directorio.porId(id);
        if (encontrados.isEmpty()) {
            System.out.println("No existe ninguna ficha con ID \"" + id + "\".");
            System.out.println("Prueba con: listar");
            return;
        }
        if (encontrados.size() > 1 && !json) {
            System.out.println("Hay varias fichas que coinciden. Sé más preciso:");
            for (Contacto c : encontrados) {
                System.out.println("  " + c.id() + "  " + c.nombre());
            }
            return;
        }
        if (json) {
            System.out.print(Salida.json(encontrados.get(0)));
            return;
        }
        Salida.cabecera();
        Salida.ficha(encontrados.get(0));
    }

    private static void tipos(Directorio directorio, boolean json) {
        Map<String, Integer> conteo = directorio.conteoTipos();
        if (json) {
            System.out.print(Salida.jsonTipos(conteo));
            return;
        }
        Salida.cabecera();
        Salida.tipos(conteo);
    }

    private static void donde(Directorio directorio, boolean json) {
        if (json) {
            String salida = "{\n  \"origen\": \"" + Texto.escaparJson(directorio.origen()) + "\",\n"
                    + "  \"fichas\": " + directorio.contactos().size() + "\n}\n";
            System.out.print(salida);
            return;
        }
        Salida.donde(directorio);
    }

    private static void interactivo(Directorio directorio) {
        BufferedReader lector = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        Salida.cabecera();
        System.out.println("Origen de datos: " + directorio.origen());
        System.out.println();

        while (true) {
            System.out.println("MENÚ PRINCIPAL");
            System.out.println("  1. Buscar por texto");
            System.out.println("  2. Ver todas las fichas");
            System.out.println("  3. Buscar por tipo");
            System.out.println("  4. Ver ficha por ID");
            System.out.println("  5. Ver tipos disponibles");
            System.out.println("  6. Ayuda");
            System.out.println("  7. Origen de los datos");
            System.out.println("  0. Salir");
            System.out.print("Elige una opción: ");
            System.out.flush();

            String opcion;
            try {
                opcion = lector.readLine();
            } catch (IOException e) {
                System.out.println("\nNo se pudo leer la entrada. Se cierra el menú.");
                return;
            }
            if (opcion == null) {
                System.out.println();
                return;
            }
            opcion = opcion.trim();

            switch (opcion) {
                case "0", "salir", "q" -> {
                    System.out.println("Hasta luego.");
                    return;
                }
                case "1" -> {
                    System.out.print("Texto a buscar: ");
                    System.out.flush();
                    String texto = leerLinea(lector);
                    if (texto == null) return;
                    System.out.println();
                    buscar(directorio, texto.trim(), new Opciones("buscar", List.of(), null, 10, false, null, false, false));
                    System.out.println();
                }
                case "2" -> {
                    System.out.println();
                    listar(directorio, new Opciones("listar", List.of(), null, 0, false, null, false, false));
                    System.out.println();
                }
                case "3" -> {
                    System.out.print("Tipo (persona/sede/oficina/servicio): ");
                    System.out.flush();
                    String tipo = leerLinea(lector);
                    if (tipo == null) return;
                    System.out.println();
                    listar(directorio, new Opciones("listar", List.of(), tipo.trim(), 0, false, null, false, false));
                    System.out.println();
                }
                case "4" -> {
                    System.out.print("ID de la ficha: ");
                    System.out.flush();
                    String id = leerLinea(lector);
                    if (id == null) return;
                    System.out.println();
                    ver(directorio, id.trim(), false);
                    System.out.println();
                }
                case "5" -> {
                    System.out.println();
                    tipos(directorio, false);
                    System.out.println();
                }
                case "6" -> {
                    System.out.println();
                    Salida.ayuda();
                    System.out.println();
                }
                case "7" -> {
                    System.out.println();
                    donde(directorio, false);
                    System.out.println();
                }
                default -> System.out.println("Opción no válida. Escribe un número del 0 al 7.\n");
            }
        }
    }

    private static String leerLinea(BufferedReader lector) {
        try {
            return lector.readLine();
        } catch (IOException e) {
            return null;
        }
    }
}
