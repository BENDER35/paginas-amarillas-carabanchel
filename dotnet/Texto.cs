using System.Globalization;
using System.Text;
using System.Text.RegularExpressions;

namespace PaginasAmarillasCarabanchel;

/// <summary>Normalización sin acentos, recorte y plurales.</summary>
public static partial class Texto
{
    private static readonly Regex NoAlfanumerico = new(@"[^\p{L}\p{N}]+", RegexOptions.Compiled);
    private static readonly Regex Espacios = new(@"\s+", RegexOptions.Compiled);
    private static readonly Regex Marcas = new(@"\p{M}+", RegexOptions.Compiled);

    public static string Normalizar(string? texto)
    {
        if (string.IsNullOrEmpty(texto)) return "";
        var descompuesto = texto.Normalize(NormalizationForm.FormD);
        var sinMarcas = Marcas.Replace(descompuesto, "");
        return Espacios.Replace(NoAlfanumerico.Replace(sinMarcas.ToLowerInvariant(), " ").Trim(), " ");
    }

    public static string Recortar(string? texto, int maximo)
    {
        if (string.IsNullOrEmpty(texto)) return "";
        var limpio = Espacios.Replace(texto.Replace('\n', ' ').Replace('\r', ' '), " ").Trim();
        if (limpio.Length <= maximo) return limpio;
        if (maximo <= 1) return limpio[..maximo];
        return limpio[..(maximo - 1)] + "…";
    }

    public static string Plural(int cantidad, string singular, string plural) =>
        cantidad == 1 ? singular : plural;
}
