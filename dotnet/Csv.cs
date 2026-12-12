using System.Text;

namespace PaginasAmarillasCarabanchel;

/// <summary>Lector CSV mínimo con soporte de comillas, comillas escapadas y CRLF/LF.</summary>
public static class Csv
{
    public static List<List<string>> Parsear(string contenido, char separador = ';')
    {
        var filas = new List<List<string>>();
        var fila = new List<string>();
        var campo = new StringBuilder();
        var entreComillas = false;
        var campoIniciado = false;

        if (!string.IsNullOrEmpty(contenido) && contenido[0] == '\uFEFF')
            contenido = contenido[1..];

        for (var i = 0; i < contenido.Length; i++)
        {
            var c = contenido[i];
            if (entreComillas)
            {
                if (c == '"')
                {
                    if (i + 1 < contenido.Length && contenido[i + 1] == '"')
                    {
                        campo.Append('"');
                        i++;
                    }
                    else
                    {
                        entreComillas = false;
                    }
                }
                else
                {
                    campo.Append(c);
                }
            }
            else if (c == '"')
            {
                entreComillas = true;
                campoIniciado = true;
            }
            else if (c == separador)
            {
                fila.Add(campo.ToString());
                campo.Clear();
                campoIniciado = false;
            }
            else if (c == '\n')
            {
                fila.Add(campo.ToString());
                campo.Clear();
                campoIniciado = false;
                if (!FilaVacia(fila)) filas.Add(fila);
                fila = new List<string>();
            }
            else if (c == '\r')
            {
                // El salto real se procesa con '\n'.
            }
            else
            {
                campo.Append(c);
                campoIniciado = true;
            }
        }

        if (campoIniciado || campo.Length > 0 || fila.Count > 0)
        {
            fila.Add(campo.ToString());
            if (!FilaVacia(fila)) filas.Add(fila);
        }
        return filas;
    }

    private static bool FilaVacia(List<string> fila) =>
        fila.All(valor => string.IsNullOrWhiteSpace(valor));
}
