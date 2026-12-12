using System.Reflection;
using System.Text;

namespace PaginasAmarillasCarabanchel;

/// <summary>Carga y consulta el directorio local de Carabanchel.</summary>
public sealed class Directorio
{
    public const string NombreArchivo = "directorio_carabanchel.csv";
    public const string RecursoDatos = "datos/directorio_carabanchel.csv";

    private readonly List<Contacto> _contactos;

    private Directorio(List<Contacto> contactos, string origen)
    {
        _contactos = contactos.AsReadOnly().ToList();
        Origen = origen;
    }

    public IReadOnlyList<Contacto> Contactos => _contactos;
    public string Origen { get; }

    public static Directorio Cargar(string? rutaExplicita)
    {
        var ruta = rutaExplicita;
        if (string.IsNullOrWhiteSpace(ruta))
            ruta = Environment.GetEnvironmentVariable("PAGINAS_AMARILLAS_DATOS");

        if (!string.IsNullOrWhiteSpace(ruta))
            return CargarDesdeArchivo(ruta, "archivo indicado por el usuario");

        foreach (var candidato in CandidatosLocales())
        {
            if (File.Exists(candidato))
                return CargarDesdeArchivo(candidato, "archivo local");
        }

        var ensamblado = Assembly.GetExecutingAssembly();
        using var entrada = ensamblado.GetManifestResourceStream(RecursoDatos);
        if (entrada is not null)
        {
            using var lector = new StreamReader(entrada, Encoding.UTF8);
            return new Directorio(Parsear(lector.ReadToEnd()), "datos incluidos en el programa");
        }

        throw new InvalidOperationException(
            $"No se encontró {NombreArchivo}. Ejecuta el programa desde la carpeta del proyecto " +
            "o indica la ruta con --datos=RUTA.");
    }

    private static IEnumerable<string> CandidatosLocales()
    {
        var cwd = Directory.GetCurrentDirectory();
        yield return Path.Combine(cwd, "datos", NombreArchivo);
        yield return Path.Combine(cwd, "..", "datos", NombreArchivo);
        yield return Path.Combine(cwd, NombreArchivo);

        var baseDir = AppContext.BaseDirectory;
        yield return Path.Combine(baseDir, "datos", NombreArchivo);
        yield return Path.Combine(baseDir, "..", "datos", NombreArchivo);
        yield return Path.Combine(baseDir, "..", "..", "datos", NombreArchivo);
    }

    private static Directorio CargarDesdeArchivo(string ruta, string tipoOrigen)
    {
        var completo = Path.GetFullPath(ruta);
        try
        {
            var contenido = File.ReadAllText(completo, Encoding.UTF8);
            return new Directorio(Parsear(contenido), $"{tipoOrigen}: {completo}");
        }
        catch (Exception e) when (e is IOException or UnauthorizedAccessException)
        {
            throw new InvalidOperationException($"No se pudo leer {completo}: {e.Message}", e);
        }
    }

    private static List<Contacto> Parsear(string contenido)
    {
        var filas = Csv.Parsear(contenido, ';');
        if (filas.Count == 0)
            throw new InvalidOperationException("El archivo de datos está vacío.");

        var cabecera = filas[0];
        var indices = new Dictionary<string, int>(StringComparer.OrdinalIgnoreCase);
        for (var i = 0; i < cabecera.Count; i++)
            indices[cabecera[i].Trim().ToLowerInvariant()] = i;

        foreach (var obligatoria in new[] { "id", "tipo", "nombre" })
        {
            if (!indices.ContainsKey(obligatoria))
                throw new InvalidOperationException($"Falta la columna obligatoria '{obligatoria}' en el CSV.");
        }

        var contactos = new List<Contacto>();
        for (var f = 1; f < filas.Count; f++)
        {
            var fila = filas[f];
            var campos = new Dictionary<string, string>(StringComparer.OrdinalIgnoreCase);
            foreach (var (nombre, idx) in indices)
                campos[nombre] = idx < fila.Count ? fila[idx].Trim() : "";

            if (string.IsNullOrWhiteSpace(campos.GetValueOrDefault("id")) &&
                string.IsNullOrWhiteSpace(campos.GetValueOrDefault("nombre")))
                continue;

            contactos.Add(new Contacto(campos));
        }
        return contactos;
    }

    public List<Contacto> PorId(string id)
    {
        var buscado = Texto.Normalizar(id);
        var exactos = new List<Contacto>();
        var parciales = new List<Contacto>();
        foreach (var c in _contactos)
        {
            var actual = Texto.Normalizar(c.Id);
            if (actual == buscado) exactos.Add(c);
            else if (actual.StartsWith(buscado, StringComparison.Ordinal)) parciales.Add(c);
        }
        exactos.AddRange(parciales);
        return exactos;
    }

    public Dictionary<string, int> ConteoTipos()
    {
        var conteo = new Dictionary<string, int>();
        foreach (var c in _contactos)
        {
            var tipo = c.Tipo.ToLowerInvariant();
            conteo[tipo] = conteo.GetValueOrDefault(tipo) + 1;
        }
        return conteo;
    }
}
