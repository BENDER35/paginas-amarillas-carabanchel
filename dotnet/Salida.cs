using System.Runtime.InteropServices;
using System.Text.Encodings.Web;
using System.Text.Json;

namespace PaginasAmarillasCarabanchel;

/// <summary>Presentación por consola en texto y JSON.</summary>
public static class Salida
{
    public const string Programa = "Páginas Amarillas del Ayuntamiento de Carabanchel";

    private static readonly JsonSerializerOptions JsonOptions = new()
    {
        WriteIndented = true,
        Encoder = JavaScriptEncoder.UnsafeRelaxedJsonEscaping
    };

    public static void Cabecera()
    {
        Console.WriteLine("==============================================================");
        Console.WriteLine($"  {Programa}");
        Console.WriteLine("  Directorio de contacto y personas de referencia");
        Console.WriteLine("==============================================================");
        Console.WriteLine();
    }

    public static void Resultados(IReadOnlyList<Buscador.Resultado> resultados, string consulta, int total)
    {
        if (resultados.Count == 0)
        {
            SinResultados(consulta);
            return;
        }

        var etiqueta = string.IsNullOrWhiteSpace(consulta)
            ? $"Mostrando {resultados.Count} de {total} fichas"
            : $"{resultados.Count} {Texto.Plural(resultados.Count, "resultado", "resultados")} para \"{consulta}\"";

        Console.WriteLine(etiqueta);
        Console.WriteLine();
        Console.WriteLine("{0,-30} {1,-8} {2,-44} {3,-34} {4,-22}",
            "ID", "TIPO", "NOMBRE", "PERSONA / CARGO", "TELÉFONO");
        Console.WriteLine(new string('-', 144));
        foreach (var r in resultados)
        {
            var c = r.Contacto;
            Console.WriteLine("{0,-30} {1,-8} {2,-44} {3,-34} {4,-22}",
                Texto.Recortar(c.Id, 30),
                Texto.Recortar(c.Tipo, 8),
                Texto.Recortar(c.Nombre, 44),
                Texto.Recortar(c.PersonaYCargo(), 34),
                Texto.Recortar(c.Telefono, 22));
        }
        Console.WriteLine(new string('-', 144));
        Console.WriteLine("Usa 'ver <ID>' para consultar la ficha completa. Ejemplo: ver jmd-carabanchel");
    }

    public static void SinResultados(string consulta)
    {
        Console.WriteLine($"No se han encontrado fichas para \"{consulta}\".");
        Console.WriteLine();
        Console.WriteLine("Sugerencias:");
        Console.WriteLine("  - Prueba con una palabra más general: carabanchel, servicios sociales, cultura...");
        Console.WriteLine("  - La búsqueda ignora mayúsculas y acentos.");
        Console.WriteLine("  - Consulta todos los tipos con: listar");
        Console.WriteLine("  - Teléfono general de atención municipal: 010 (914 800 010 desde fuera de Madrid).");
    }

    public static void Ficha(Contacto c)
    {
        Console.WriteLine("==============================================================");
        Console.WriteLine($"  {c.Nombre}");
        Console.WriteLine("==============================================================");
        Campo("ID", c.Id);
        Campo("Tipo", c.Tipo);
        if (!string.IsNullOrWhiteSpace(c.Persona) && !string.Equals(c.Persona, c.Nombre, StringComparison.OrdinalIgnoreCase))
            Campo("Persona de referencia", c.Persona);
        Campo("Cargo", c.Cargo);
        Campo("Unidad / organismo", c.Unidad);
        Campo("Dirección", c.DireccionCompleta());
        Campo("Teléfono", c.Telefono);
        Campo("Correo electrónico", c.Email);
        Campo("Horario", c.Horario);
        Campo("Web", c.Web);
        Campo("Notas", c.Notas);
        Console.WriteLine("--------------------------------------------------------------");
        Campo("Fuente", c.Fuente);
        Campo("Datos actualizados", c.Actualizado);
        Console.WriteLine();
    }

    private static void Campo(string etiqueta, string? valor)
    {
        if (string.IsNullOrWhiteSpace(valor)) return;
        Console.WriteLine($"{etiqueta + ":",-24} {valor}");
    }

    public static void Tipos(IReadOnlyDictionary<string, int> conteo)
    {
        Console.WriteLine("Tipos de ficha disponibles:");
        Console.WriteLine();
        var orden = new[] { "persona", "sede", "oficina", "servicio" };
        foreach (var tipo in orden)
        {
            var n = conteo.GetValueOrDefault(tipo, 0);
            if (n > 0)
                Console.WriteLine($"  {tipo,-10} {n,3} {Texto.Plural(n, "ficha", "fichas")}");
        }
        foreach (var (tipo, n) in conteo)
        {
            if (orden.Contains(tipo)) continue;
            Console.WriteLine($"  {tipo,-10} {n,3} {Texto.Plural(n, "ficha", "fichas")}");
        }
        Console.WriteLine();
        Console.WriteLine("Filtra con: listar --tipo=persona|sede|oficina|servicio");
    }

    public static void Ayuda()
    {
        Console.WriteLine("USO");
        Console.WriteLine("  PaginasAmarillasCarabanchel.exe [COMANDO] [OPCIONES]");
        Console.WriteLine("  iniciar.bat                      (Windows, menú interactivo)");
        Console.WriteLine("  ./iniciar.sh                     (Linux, menú interactivo, versión Java)");
        Console.WriteLine();
        Console.WriteLine("COMANDOS");
        Console.WriteLine("  buscar <texto>       Busca por nombre, persona, cargo, dirección, teléfono, email...");
        Console.WriteLine("  listar               Muestra todas las fichas.");
        Console.WriteLine("  ver <ID>             Muestra la ficha completa de un registro.");
        Console.WriteLine("  tipos                Cuenta las fichas por tipo.");
        Console.WriteLine("  donde                Indica qué archivo de datos se está usando.");
        Console.WriteLine("  ayuda                Muestra esta ayuda.");
        Console.WriteLine("  version              Muestra la versión del programa.");
        Console.WriteLine();
        Console.WriteLine("OPCIONES");
        Console.WriteLine("  --tipo=TIPO          Filtra por persona, sede, oficina o servicio.");
        Console.WriteLine("  --limite=N           Número máximo de resultados (por defecto 20; 0 = sin límite).");
        Console.WriteLine("  --json               Salida en JSON (para integrar con otros programas).");
        Console.WriteLine("  --datos=RUTA         Usa un archivo CSV alternativo.");
        Console.WriteLine();
        Console.WriteLine("EJEMPLOS");
        Console.WriteLine("  buscar Carlos Izquierdo");
        Console.WriteLine("  buscar servicios sociales");
        Console.WriteLine("  buscar 915 133 085");
        Console.WriteLine("  listar --tipo=persona");
        Console.WriteLine("  ver jmd-carabanchel");
        Console.WriteLine("  buscar cultura --json");
        Console.WriteLine();
        Console.WriteLine("La búsqueda no distingue mayúsculas ni acentos. Los datos proceden del");
        Console.WriteLine("Portal de Datos Abiertos del Ayuntamiento de Madrid (fecha de extracción:");
        Console.WriteLine("2026-12-11). Carabanchel es un distrito de Madrid; su órgano competente es");
        Console.WriteLine("la Junta Municipal de Distrito de Carabanchel.");
    }

    public static void Version(string version, string origenDatos)
    {
        Console.WriteLine($"{Programa} {version}");
        Console.WriteLine($"Versión .NET: {Environment.Version}");
        Console.WriteLine($"Sistema: {RuntimeInformation.OSDescription} {RuntimeInformation.OSArchitecture}");
        Console.WriteLine($"Datos: {origenDatos}");
        Console.WriteLine("Licencia del código: MIT. Datos: Ayuntamiento de Madrid (datos abiertos).");
    }

    public static void Donde(Directorio directorio)
    {
        Console.WriteLine($"Origen de los datos: {directorio.Origen}");
        Console.WriteLine($"Fichas cargadas: {directorio.Contactos.Count}");
    }

    public static string Json(IReadOnlyList<Buscador.Resultado> resultados) =>
        JsonSerializer.Serialize(resultados.Select(r => JsonContacto(r.Contacto)).ToList(), JsonOptions) + Environment.NewLine;

    public static string Json(Contacto contacto) =>
        JsonSerializer.Serialize(JsonContacto(contacto), JsonOptions) + Environment.NewLine;

    public static string JsonTipos(IReadOnlyDictionary<string, int> conteo) =>
        JsonSerializer.Serialize(conteo, JsonOptions) + Environment.NewLine;

    public static string JsonDonde(Directorio directorio) =>
        JsonSerializer.Serialize(new { origen = directorio.Origen, fichas = directorio.Contactos.Count }, JsonOptions) + Environment.NewLine;

    private static Dictionary<string, string> JsonContacto(Contacto c) => new()
    {
        ["id"] = c.Id,
        ["tipo"] = c.Tipo,
        ["nombre"] = c.Nombre,
        ["persona"] = c.Persona,
        ["cargo"] = c.Cargo,
        ["unidad"] = c.Unidad,
        ["distrito"] = c.Distrito,
        ["direccion"] = c.Direccion,
        ["codigo_postal"] = c.CodigoPostal,
        ["localidad"] = c.Localidad,
        ["telefono"] = c.Telefono,
        ["email"] = c.Email,
        ["horario"] = c.Horario,
        ["web"] = c.Web,
        ["fuente"] = c.Fuente,
        ["actualizado"] = c.Actualizado,
        ["notas"] = c.Notas
    };
}
