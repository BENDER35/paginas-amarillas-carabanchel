package es.madrid.carabanchel.paginasamarillas;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Una ficha del directorio: una sede, oficina, servicio o persona de referencia.
 */
public final class Contacto {

    private final Map<String, String> campos;

    public Contacto(Map<String, String> campos) {
        this.campos = new LinkedHashMap<>(campos);
    }

    public String get(String campo) {
        return campos.getOrDefault(campo, "");
    }

    public String id()            { return get("id"); }
    public String tipo()          { return get("tipo"); }
    public String nombre()        { return get("nombre"); }
    public String persona()       { return get("persona"); }
    public String cargo()         { return get("cargo"); }
    public String unidad()        { return get("unidad"); }
    public String distrito()      { return get("distrito"); }
    public String direccion()     { return get("direccion"); }
    public String codigoPostal()  { return get("codigo_postal"); }
    public String localidad()     { return get("localidad"); }
    public String telefono()      { return get("telefono"); }
    public String email()         { return get("email"); }
    public String horario()       { return get("horario"); }
    public String web()           { return get("web"); }
    public String fuente()        { return get("fuente"); }
    public String actualizado()   { return get("actualizado"); }
    public String notas()         { return get("notas"); }

    public Map<String, String> campos() {
        return new LinkedHashMap<>(campos);
    }

    /** Texto plano con todos los campos, para búsquedas. */
    public String textoBusqueda() {
        StringBuilder sb = new StringBuilder();
        for (String valor : campos.values()) {
            if (valor != null && !valor.isBlank()) {
                sb.append(valor).append(' ');
            }
        }
        return sb.toString();
    }

    public String direccionCompleta() {
        StringBuilder sb = new StringBuilder();
        if (!direccion().isBlank()) sb.append(direccion());
        if (!codigoPostal().isBlank()) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(codigoPostal());
        }
        if (!localidad().isBlank()) {
            if (sb.length() > 0) sb.append(' ');
            sb.append(localidad());
        }
        return sb.toString();
    }

    public String personaYCargo() {
        if (!persona().isBlank() && !cargo().isBlank()) return persona() + " (" + cargo() + ")";
        if (!persona().isBlank()) return persona();
        return cargo();
    }

    @Override
    public String toString() {
        return nombre() + " [" + id() + "]";
    }
}
