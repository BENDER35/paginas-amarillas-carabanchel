using System.Globalization;
using System.Text;

namespace PaginasAmarillasCarabanchel;

/// <summary>Punto de entrada de la versión .NET (Windows).</summary>
public static class Program
{
    public const string Version = "1.0.0";

    private sealed record Opciones(
        string? Comando,
        IReadOnlyList<string> Argumentos,
        string? Tipo,
        int Limite,
        bool Json,
        string? Datos,
        bool Ayuda,
        bool PedirVersion);

    public static int Main(string[] args)
    {
        try
        {
            Console.OutputEncoding = Encoding.UTF8;
        }
        catch (IOException)
        {
            // La salida puede estar redirigida; se mantiene la codificación del sistema.
        }

        var opciones = Parsear(args);
        if (opciones.Ayuda)
        {
            Salida.Ayuda();
            return 0;
        }

        Directorio directorio;
        try
        {
            directorio = Directorio.Cargar(opciones.Datos);
        }
        catch (InvalidOperationException e)
        {
            Console.Error.WriteLine($"Error: {e.Message}");
            return 3;
        }

        if (opciones.PedirVersion)
        {
            Salida.Version(Version, directorio.Origen);
            return 0;
        }

        if (opciones.Comando is null)
        {
            Interactivo(directorio);
            return 0;
        }

        return Ejecutar(directorio, opciones);
    }

    private static Opciones Parsear(string[] args)
    {
        string? tipo = null;
        var limite = 20;
        var json = false;
        string? datos = null;
        var ayuda = false;
        var version = false;
        var posicionales = new List<string>();

        foreach (var arg in args)
        {
            if (arg is "-h" or "--help" or "ayuda" or "help")
                ayuda = true;
            else if (arg is "-v" or "--version")
                version = true;
            else if (arg.StartsWith("--tipo=", StringComparison.Ordinal))
                tipo = arg["--tipo=".Length..];
            else if (arg.StartsWith("--limite=", StringComparison.Ordinal))
                limite = ParsearEntero(arg["--limite=".Length..], 20);
            else if (arg.StartsWith("--datos=", StringComparison.Ordinal))
                datos = arg["--datos=".Length..];
            else if (arg == "--json")
                json = true;
            else if (arg.StartsWith('-'))
            {
                Console.Error.WriteLine($"Opción no reconocida: {arg}. Usa --help para ver la ayuda.");
                Environment.Exit(2);
            }
            else
                posicionales.Add(arg);
        }

        string? comando = posicionales.Count == 0 ? null : posicionales[0].ToLowerInvariant();
        if (posicionales.Count > 0) posicionales.RemoveAt(0);
        return new Opciones(comando, posicionales, tipo, limite, json, datos, ayuda, version);
    }

    private static int ParsearEntero(string valor, int porDefecto)
    {
        return int.TryParse(valor.Trim(), NumberStyles.Integer, CultureInfo.InvariantCulture, out var n)
            ? Math.Max(0, n)
            : porDefecto;
    }

    private static int Ejecutar(Directorio directorio, Opciones opciones)
    {
        var comando = opciones.Comando!;
        var consulta = string.Join(" ", opciones.Argumentos).Trim();

        switch (comando)
        {
            case "buscar" or "search" or "b":
                if (string.IsNullOrWhiteSpace(consulta) && opciones.Tipo is null)
                {
                    Console.WriteLine("Indica un texto a buscar. Ejemplo: buscar Carlos Izquierdo");
                    Console.WriteLine("También puedes usar: listar --tipo=persona");
                    return 0;
                }
                Buscar(directorio, consulta, opciones);
                return 0;

            case "listar" or "list" or "ls":
                Listar(directorio, opciones);
                return 0;

            case "ver" or "show" or "ficha":
                Ver(directorio, consulta, opciones.Json);
                return 0;

            case "tipos" or "types":
                Tipos(directorio, opciones.Json);
                return 0;

            case "donde" or "datos" or "fuente":
                Donde(directorio, opciones.Json);
                return 0;

            case "interactivo" or "menu" or "menú":
                Interactivo(directorio);
                return 0;

            case "version":
                Salida.Version(Version, directorio.Origen);
                return 0;

            case "ayuda" or "help":
                Salida.Ayuda();
                return 0;

            default:
                // Comodidad: si no se reconoce el comando, se interpreta como búsqueda.
                var texto = string.IsNullOrWhiteSpace(consulta) ? comando : $"{comando} {consulta}";
                Buscar(directorio, texto, opciones);
                return 0;
        }
    }

    private static void Buscar(Directorio directorio, string consulta, Opciones opciones)
    {
        var resultados = Buscador.Buscar(directorio.Contactos, consulta, opciones.Tipo, opciones.Limite);
        if (opciones.Json)
        {
            Console.Write(Salida.Json(resultados));
            return;
        }
        Salida.Cabecera();
        var total = Buscador.Buscar(directorio.Contactos, consulta, opciones.Tipo, 0).Count;
        Salida.Resultados(resultados, consulta, total);
    }

    private static void Listar(Directorio directorio, Opciones opciones)
    {
        var resultados = Buscador.Buscar(directorio.Contactos, "", opciones.Tipo, opciones.Limite);
        if (opciones.Json)
        {
            Console.Write(Salida.Json(resultados));
            return;
        }
        Salida.Cabecera();
        var total = Buscador.Buscar(directorio.Contactos, "", opciones.Tipo, 0).Count;
        Salida.Resultados(resultados, "", total);
    }

    private static void Ver(Directorio directorio, string id, bool json)
    {
        if (string.IsNullOrWhiteSpace(id))
        {
            Console.WriteLine("Indica el ID de la ficha. Ejemplo: ver jmd-carabanchel");
            return;
        }
        var encontrados = directorio.PorId(id);
        if (encontrados.Count == 0)
        {
            Console.WriteLine($"No existe ninguna ficha con ID \"{id}\".");
            Console.WriteLine("Prueba con: listar");
            return;
        }
        if (encontrados.Count > 1 && !json)
        {
            Console.WriteLine("Hay varias fichas que coinciden. Sé más preciso:");
            foreach (var c in encontrados)
                Console.WriteLine($"  {c.Id}  {c.Nombre}");
            return;
        }
        if (json)
        {
            Console.Write(Salida.Json(encontrados[0]));
            return;
        }
        Salida.Cabecera();
        Salida.Ficha(encontrados[0]);
    }

    private static void Tipos(Directorio directorio, bool json)
    {
        var conteo = directorio.ConteoTipos();
        if (json)
        {
            Console.Write(Salida.JsonTipos(conteo));
            return;
        }
        Salida.Cabecera();
        Salida.Tipos(conteo);
    }

    private static void Donde(Directorio directorio, bool json)
    {
        if (json)
        {
            Console.Write(Salida.JsonDonde(directorio));
            return;
        }
        Salida.Donde(directorio);
    }

    private static void Interactivo(Directorio directorio)
    {
        Salida.Cabecera();
        Console.WriteLine($"Origen de datos: {directorio.Origen}");
        Console.WriteLine();

        while (true)
        {
            Console.WriteLine("MENÚ PRINCIPAL");
            Console.WriteLine("  1. Buscar por texto");
            Console.WriteLine("  2. Ver todas las fichas");
            Console.WriteLine("  3. Buscar por tipo");
            Console.WriteLine("  4. Ver ficha por ID");
            Console.WriteLine("  5. Ver tipos disponibles");
            Console.WriteLine("  6. Ayuda");
            Console.WriteLine("  7. Origen de los datos");
            Console.WriteLine("  0. Salir");
            Console.Write("Elige una opción: ");

            var opcion = Console.ReadLine();
            if (opcion is null)
            {
                Console.WriteLine();
                return;
            }
            opcion = opcion.Trim();

            switch (opcion)
            {
                case "0" or "salir" or "q":
                    Console.WriteLine("Hasta luego.");
                    return;

                case "1":
                    Console.Write("Texto a buscar: ");
                    var texto = Console.ReadLine();
                    if (texto is null) return;
                    Console.WriteLine();
                    Buscar(directorio, texto.Trim(), new Opciones("buscar", Array.Empty<string>(), null, 10, false, null, false, false));
                    Console.WriteLine();
                    break;

                case "2":
                    Console.WriteLine();
                    Listar(directorio, new Opciones("listar", Array.Empty<string>(), null, 0, false, null, false, false));
                    Console.WriteLine();
                    break;

                case "3":
                    Console.Write("Tipo (persona/sede/oficina/servicio): ");
                    var tipo = Console.ReadLine();
                    if (tipo is null) return;
                    Console.WriteLine();
                    Listar(directorio, new Opciones("listar", Array.Empty<string>(), tipo.Trim(), 0, false, null, false, false));
                    Console.WriteLine();
                    break;

                case "4":
                    Console.Write("ID de la ficha: ");
                    var id = Console.ReadLine();
                    if (id is null) return;
                    Console.WriteLine();
                    Ver(directorio, id.Trim(), false);
                    Console.WriteLine();
                    break;

                case "5":
                    Console.WriteLine();
                    Tipos(directorio, false);
                    Console.WriteLine();
                    break;

                case "6":
                    Console.WriteLine();
                    Salida.Ayuda();
                    Console.WriteLine();
                    break;

                case "7":
                    Console.WriteLine();
                    Donde(directorio, false);
                    Console.WriteLine();
                    break;

                default:
                    Console.WriteLine("Opción no válida. Escribe un número del 0 al 7.");
                    Console.WriteLine();
                    break;
            }
        }
    }
}
