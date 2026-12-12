namespace PaginasAmarillasCarabanchel;

/// <summary>Búsqueda sin acentos con puntuación por relevancia.</summary>
public static class Buscador
{
    public sealed record Resultado(Contacto Contacto, int Puntuacion);

    private static readonly Dictionary<string, int> OrdenTipo = new()
    {
        ["persona"] = 0,
        ["sede"] = 1,
        ["oficina"] = 2,
        ["servicio"] = 3
    };

    public static List<Resultado> Buscar(
        IReadOnlyList<Contacto> contactos,
        string consulta,
        string? tipo,
        int limite)
    {
        var consultaNormalizada = Texto.Normalizar(consulta);
        var terminos = string.IsNullOrWhiteSpace(consultaNormalizada)
            ? Array.Empty<string>()
            : consultaNormalizada.Split(' ', StringSplitOptions.RemoveEmptyEntries);
        var tipoNormalizado = NormalizarTipo(tipo);

        var resultados = new List<Resultado>();
        foreach (var c in contactos)
        {
            if (tipoNormalizado is not null && tipoNormalizado != c.Tipo.ToLowerInvariant())
                continue;

            if (terminos.Length == 0)
            {
                resultados.Add(new Resultado(c, 0));
                continue;
            }

            var texto = Texto.Normalizar(c.TextoBusqueda());
            if (!terminos.All(texto.Contains)) continue;

            resultados.Add(new Resultado(c, Puntuar(c, consultaNormalizada, terminos)));
        }

        var ordenados = resultados
            .OrderByDescending(r => r.Puntuacion)
            .ThenBy(r => OrdenTipo.GetValueOrDefault(r.Contacto.Tipo.ToLowerInvariant(), 9))
            .ThenBy(r => Texto.Normalizar(r.Contacto.Nombre))
            .ToList();

        if (limite > 0 && ordenados.Count > limite)
            return ordenados.Take(limite).ToList();
        return ordenados;
    }

    private static int Puntuar(Contacto c, string consulta, string[] terminos)
    {
        var nombre = Texto.Normalizar(c.Nombre);
        var persona = Texto.Normalizar(c.Persona);
        var cargo = Texto.Normalizar(c.Cargo);
        var unidad = Texto.Normalizar(c.Unidad);
        var telefono = Texto.Normalizar(c.Telefono);
        var email = Texto.Normalizar(c.Email);
        var direccion = Texto.Normalizar(c.Direccion);
        var notas = Texto.Normalizar(c.Notas);

        var puntos = 0;
        if (nombre == consulta) puntos += 120;
        else if (nombre.Contains(consulta, StringComparison.Ordinal)) puntos += 40;
        if (persona == consulta) puntos += 120;
        else if (persona.Contains(consulta, StringComparison.Ordinal)) puntos += 40;
        if (string.Equals(c.Id, consulta, StringComparison.OrdinalIgnoreCase)) puntos += 150;

        foreach (var termino in terminos)
        {
            if (nombre.Contains(termino, StringComparison.Ordinal)) puntos += 8;
            if (persona.Contains(termino, StringComparison.Ordinal)) puntos += 7;
            if (cargo.Contains(termino, StringComparison.Ordinal)) puntos += 5;
            if (unidad.Contains(termino, StringComparison.Ordinal)) puntos += 4;
            if (telefono.Contains(termino, StringComparison.Ordinal)) puntos += 5;
            if (email.Contains(termino, StringComparison.Ordinal)) puntos += 5;
            if (direccion.Contains(termino, StringComparison.Ordinal)) puntos += 3;
            if (notas.Contains(termino, StringComparison.Ordinal)) puntos += 1;
        }
        return puntos;
    }

    public static string? NormalizarTipo(string? tipo)
    {
        if (string.IsNullOrWhiteSpace(tipo)) return null;
        var t = Texto.Normalizar(tipo);
        return t switch
        {
            "persona" or "personas" or "contacto" or "contactos" => "persona",
            "sede" or "sedes" => "sede",
            "oficina" or "oficinas" => "oficina",
            "servicio" or "servicios" or "centro" or "centros" => "servicio",
            "todo" or "todos" or "todas" => null,
            _ => t
        };
    }
}
