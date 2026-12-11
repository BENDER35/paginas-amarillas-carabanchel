using System.Text;

namespace PaginasAmarillasCarabanchel;

/// <summary>Una ficha del directorio: sede, oficina, servicio o persona de referencia.</summary>
public sealed class Contacto
{
    private readonly Dictionary<string, string> _campos;

    public Contacto(Dictionary<string, string> campos)
    {
        _campos = new Dictionary<string, string>(campos, StringComparer.OrdinalIgnoreCase);
    }

    public string Get(string campo) => _campos.TryGetValue(campo, out var valor) ? valor : "";

    public string Id => Get("id");
    public string Tipo => Get("tipo");
    public string Nombre => Get("nombre");
    public string Persona => Get("persona");
    public string Cargo => Get("cargo");
    public string Unidad => Get("unidad");
    public string Distrito => Get("distrito");
    public string Direccion => Get("direccion");
    public string CodigoPostal => Get("codigo_postal");
    public string Localidad => Get("localidad");
    public string Telefono => Get("telefono");
    public string Email => Get("email");
    public string Horario => Get("horario");
    public string Web => Get("web");
    public string Fuente => Get("fuente");
    public string Actualizado => Get("actualizado");
    public string Notas => Get("notas");

    public IReadOnlyDictionary<string, string> Campos => _campos;

    public string TextoBusqueda()
    {
        var sb = new StringBuilder();
        foreach (var valor in _campos.Values)
        {
            if (!string.IsNullOrWhiteSpace(valor)) sb.Append(valor).Append(' ');
        }
        return sb.ToString();
    }

    public string DireccionCompleta()
    {
        var sb = new StringBuilder();
        if (!string.IsNullOrWhiteSpace(Direccion)) sb.Append(Direccion);
        if (!string.IsNullOrWhiteSpace(CodigoPostal))
        {
            if (sb.Length > 0) sb.Append(", ");
            sb.Append(CodigoPostal);
        }
        if (!string.IsNullOrWhiteSpace(Localidad))
        {
            if (sb.Length > 0) sb.Append(' ');
            sb.Append(Localidad);
        }
        return sb.ToString();
    }

    public string PersonaYCargo()
    {
        if (!string.IsNullOrWhiteSpace(Persona) && !string.IsNullOrWhiteSpace(Cargo))
            return $"{Persona} ({Cargo})";
        if (!string.IsNullOrWhiteSpace(Persona)) return Persona;
        return Cargo;
    }

    public override string ToString() => $"{Nombre} [{Id}]";
}
