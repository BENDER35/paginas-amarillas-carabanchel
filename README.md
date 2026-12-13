# Páginas Amarillas del Ayuntamiento de Carabanchel

Directorio de contacto y personas de referencia del **distrito de Carabanchel (Madrid)**. El programa permite buscar sedes municipales, oficinas, servicios y responsables públicos por nombre, cargo, dirección, teléfono, correo electrónico o palabras clave.

Dos versiones con el mismo comportamiento:

| Plataforma | Tecnología | Requisitos |
|---|---|---|
| **Linux** | Java | Java 17 o superior |
| **Windows** | .NET | Windows 10/11. El ZIP incluye un `.exe` autocontenido (no hace falta instalar .NET) |

**Idiomas:** [Español](README.md) · [English](README.en.md) · [Euskara](README.eu.md) · [Bable / Asturianu](README.ast.md)

> **Nota importante:** Carabanchel es un **distrito del Ayuntamiento de Madrid**, no un municipio independiente. No existe un "ayuntamiento de Carabanchel" separado; el órgano competente es la **Junta Municipal de Distrito de Carabanchel**. Se mantiene el nombre solicitado para el programa.

---

## Qué hace

- Busca en **28 fichas** de sedes, oficinas, servicios y personas de referencia.
- Ignora mayúsculas y acentos: `maria teresa` encuentra `María Teresa`.
- Busca por teléfono, correo, cargo, unidad, dirección, horario y notas.
- Filtra por tipo: `persona`, `sede`, `oficina` o `servicio`.
- Muestra fichas completas con fuente y fecha de actualización.
- Ofrece salida **JSON** para integrarla en otros programas.
- Incluye menú interactivo si se ejecuta sin argumentos.
- Funciona sin conexión: los datos van incluidos en el programa.

## Inicio rápido

### Linux

```bash
cd paginas-amarillas-carabanchel
./iniciar.sh
```

Búsquedas directas:

```bash
./iniciar.sh buscar "Carlos Izquierdo"
./iniciar.sh buscar "servicios sociales"
./iniciar.sh listar --tipo=persona
./iniciar.sh ver jmd-carabanchel
```

También puedes usar la versión Java directamente:

```bash
java -jar java/dist/paginas-amarillas-carabanchel.jar buscar "OMIC"
```

### Windows

Descomprime el ZIP y ejecuta cualquiera de estas opciones:

```bat
iniciar.bat
```

o directamente el ejecutable autocontenido:

```bat
dotnet\publicar\win-x64\PaginasAmarillasCarabanchel.exe
```

Ejemplos:

```bat
iniciar.bat buscar "servicios sociales"
iniciar.bat listar --tipo=persona
iniciar.bat ver css-zaida
```

Si prefieres compilar desde el código fuente necesitas el **SDK de .NET 8 o superior**:

```bat
cd dotnet
dotnet build -c Release
dotnet run -c Release -- buscar "cultura"
```

## Comandos

| Comando | Descripción |
|---|---|
| `buscar <texto>` | Busca por cualquier campo. Admite varias palabras. |
| `listar` | Muestra todas las fichas. |
| `ver <ID>` | Muestra la ficha completa de un registro. |
| `tipos` | Cuenta las fichas por tipo. |
| `donde` | Indica el archivo de datos que se está usando. |
| `ayuda` | Muestra la ayuda. |
| `version` | Muestra la versión y el origen de los datos. |
| `interactivo` | Abre el menú interactivo. |

### Opciones

| Opción | Descripción |
|---|---|
| `--tipo=persona\|sede\|oficina\|servicio` | Filtra por tipo de ficha. |
| `--limite=N` | Número máximo de resultados (por defecto 20; `0` = sin límite). |
| `--json` | Salida JSON. |
| `--datos=RUTA` | Usa un CSV alternativo. |
| `-h`, `--help` | Ayuda. |
| `-v`, `--version` | Versión. |

### Ejemplos

```bash
# Persona de referencia del distrito
./iniciar.sh buscar "Carlos Izquierdo"

# Teléfono de la Agencia para el Empleo
./iniciar.sh buscar "915 133 085"

# Centros de servicios sociales
./iniciar.sh buscar "servicios sociales"

# Solo personas
./iniciar.sh listar --tipo=persona

# Ficha completa
./iniciar.sh ver jmd-carabanchel

# Integración con otros programas
./iniciar.sh buscar "cultura" --json
```

Salida JSON de ejemplo (resumida):

```json
[
  {
    "id": "cc-fernando-lazaro",
    "tipo": "servicio",
    "nombre": "Centro Cultural Fernando Lázaro Carreter (Carabanchel)",
    "persona": "",
    "cargo": "",
    "unidad": "Centros Culturales - Ayuntamiento de Madrid",
    "distrito": "Carabanchel",
    "direccion": "Calle Verdad, 29",
    "codigo_postal": "28019",
    "localidad": "Madrid",
    "telefono": "914 690 895",
    "email": "cclazaro@madrid.es",
    "horario": "Consultar horario completo en la web municipal.",
    "web": "https://www.madrid.es/...",
    "fuente": "Datos Abiertos del Ayuntamiento de Madrid: Centros culturales municipales (200304)",
    "actualizado": "2026-12-11",
    "notas": ""
  }
]
```

## Contenido del directorio

| Tipo | Fichas | Ejemplos |
|---|---:|---|
| Persona | 3 | Concejal Presidente, Coordinadora del Distrito, Secretaria de Distrito |
| Sede | 1 | Junta Municipal de Distrito de Carabanchel |
| Oficina | 3 | OAC Carabanchel, OMIC, Agencia de Proximidad de Carabanchel |
| Servicio | 21 | Servicios sociales, Madrid Salud, cultura, mayores, deportes, empleo, vivero de empresas |

Los datos se extrajeron del **Portal de Datos Abiertos del Ayuntamiento de Madrid** el **11 de diciembre de 2026**. El detalle de las fuentes está en [`datos/LEEME.md`](datos/LEEME.md).

## Estructura del proyecto

```text
paginas-amarillas-carabanchel/
├── datos/
│   ├── directorio_carabanchel.csv   # 28 fichas
│   └── LEEME.md                     # fuentes y columnas
├── java/                            # versión Linux (Java 17+)
│   ├── src/main/java/...
│   ├── construir.sh
│   ├── ejecutar.sh
│   └── dist/                        # JAR generado
├── dotnet/                          # versión Windows (.NET 8)
│   ├── *.cs
│   ├── PaginasAmarillasCarabanchel.csproj
│   ├── construir.sh
│   └── publicar/win-x64/            # EXE autocontenido generado
├── pruebas/                         # pruebas automáticas
├── docs/                            # guías didácticas traducidas
├── herramientas/                    # verificación del espejo
├── .github/workflows/mirror.yml     # GitHub → GitLab
├── .gitlab-ci.yml                   # GitLab → GitHub
├── iniciar.sh                       # lanzador Linux
├── iniciar.bat                      # lanzador Windows
├── README.md                        # este documento
├── GUIA_DIDACTICA.md                # guía didáctica en español
├── LICENSE
└── CHANGELOG.md
```

## Compilar desde cero

### Java (Linux)

```bash
cd java
./construir.sh
./ejecutar.sh version
```

El JAR se genera en `java/dist/paginas-amarillas-carabanchel.jar` e incluye los datos como recurso interno.

### .NET (Windows o Linux)

```bash
cd dotnet
dotnet build -c Release
dotnet run -c Release -- version
```

Publicar un ejecutable autocontenido para Windows x64:

```bash
cd dotnet
./publicar_windows.sh
```

El resultado queda en `dotnet/publicar/win-x64/PaginasAmarillasCarabanchel.exe`.

## Pruebas

```bash
./pruebas/probar_todo.sh
```

El script valida el CSV, compila las dos versiones y ejecuta 15 pruebas en cada una: búsqueda por persona, teléfono, tipo, acentos, fichas, JSON, modo interactivo y carga de datos externos.

También puedes ejecutar solo una versión:

```bash
./pruebas/probar_java.sh
./pruebas/probar_dotnet.sh
```

## Actualizar los datos

1. Descarga los conjuntos de datos oficiales indicados en [`datos/LEEME.md`](datos/LEEME.md).
2. Edita `datos/directorio_carabanchel.csv` manteniendo las columnas y el separador `;`.
3. Actualiza la fecha de la columna `actualizado`.
4. Ejecuta `./pruebas/probar_todo.sh`.

El programa carga el CSV externo si existe; si no, usa la copia incluida en el JAR o en el ejecutable. También puedes indicar otro archivo con `--datos=RUTA`.

## Espejo y releases

- **GitHub:** https://github.com/BENDER35/paginas-amarillas-carabanchel
- **GitLab:** https://gitlab.com/BENDER_5000/paginas-amarillas-carabanchel
- **Release:** https://github.com/BENDER35/paginas-amarillas-carabanchel/releases/latest

El repositorio tiene un **espejo automático bidireccional**:

- `.github/workflows/mirror.yml` replica cada push de GitHub hacia GitLab.
- `.gitlab-ci.yml` replica cada push de GitLab hacia GitHub.
- Ambos flujos comparan primero el SHA remoto para evitar bucles.
- Los tokens se guardan como secretos de CI (`GITLAB_TOKEN` en GitHub y `GH_MIRROR_TOKEN` en GitLab). **Nunca se guardan en el repositorio.**

Para comprobar que las dos ramas `main` coinciden:

```bash
./herramientas/verificar_espejo.sh --esperar
```

## Privacidad, ética y licencia

- Los nombres y cargos de las personas de referencia proceden de conjuntos de datos públicos del Ayuntamiento de Madrid (organigrama y juntas de distrito). Se incluyen con finalidad de transparencia y contacto institucional.
- No se incluyen datos personales privados, teléfonos particulares ni información sensible.
- Si eres una persona afectada y quieres solicitar una corrección o eliminación, abre una incidencia en el repositorio.
- **Código:** licencia MIT (ver [`LICENSE`](LICENSE)).
- **Datos:** reutilizados del Portal de Datos Abiertos del Ayuntamiento de Madrid; consulta sus condiciones en https://datos.madrid.es.

## Aviso

Este proyecto es informativo y no oficial. Aunque los datos proceden de fuentes oficiales, pueden cambiar. Para trámites importantes, confirma siempre en [madrid.es](https://www.madrid.es) o llama al **010** (desde fuera de Madrid: **914 800 010**).

## Créditos

- Datos: Ayuntamiento de Madrid, Portal de Datos Abiertos.
- Desarrollo y mantenimiento: BENDER35.
- Nombre del programa: “Páginas Amarillas del Ayuntamiento de Carabanchel”.

---

## Aviso legal

- **Carácter no oficial:** Este proyecto es una iniciativa ciudadana e informativa, sin vinculación con la administración, organismo o empresa cuyos datos se recopilan. No es un canal oficial de atención ni de tramitación.
- **Veracidad y actualización:** Los datos proceden de fuentes públicas y oficiales cuando así se indica, pero pueden contener errores o quedar desactualizados sin previo aviso. Verifica siempre la información en la fuente oficial antes de cualquier uso oficial o relevante.
- **Datos personales:** Solo se incluyen datos de contacto públicos (cargos, teléfonos de centralita/servicios y webs institucionales). Si eres una persona afectada y quieres solicitar la corrección, actualización o eliminación de tus datos, abre un *issue* en este repositorio o contacta con la persona titular del proyecto. El tratamiento se realiza conforme al Reglamento (UE) 2016/679 (RGPD) y la Ley Orgánica 3/2018 (LOPDGDD).
- **Propiedad intelectual y reutilización:** El código se distribuye bajo la licencia indicada en `LICENSE`, si existe. Los datos y contenidos de terceros pertenecen a sus respectivos titulares y deben reutilizarse respetando las condiciones publicadas por cada fuente (por ejemplo, términos de *open data* o licencia ODbL cuando proceda).
- **Responsabilidad:** La persona autora no responde del uso que se haga de la información ni de los daños derivados de decisiones tomadas basándose en ella, ni de los contenidos de los sitios enlazados. El uso de este proyecto implica aceptar este aviso.
- **Emergencias y envío de currículums:** No utilices los teléfonos, correos electrónicos ni direcciones de este directorio para casos de emergencia ni para enviar tu currículum al departamento de recursos humanos de ningún organismo o empresa. En caso de emergencia llama al 112 o contacta directamente con el servicio oficial correspondiente, y para enviar tu currículum utiliza únicamente los canales oficiales de empleo de cada organismo o empresa. Este proyecto es solo un directorio informativo y no es un canal oficial de atención, tramitación ni selección de personal.

<!-- email-linkedin-v1.1.0 -->
## Búsqueda por correo y LinkedIn (v1.1.0, 2026-12-13)

Todas las bases de datos de esta serie aceptan búsqueda por correo electrónico y por cuenta de LinkedIn. Herramienta común sin dependencias:

```bash
python3 buscar_contactos.py --email texto
python3 buscar_contactos.py --linkedin empresa
python3 buscar_contactos.py --con-email
python3 buscar_contactos.py --con-linkedin
```

La columna `email_verificacion` indica el estado de cada correo (`ok_mx`, `sintaxis_ok_sin_mx`, `sintaxis_invalida`, `sin_correo_publicado`) y la columna `linkedin` contiene la página corporativa verificada cuando existe. Detalle por repositorio: `VERIFICACION_EMAIL_LINKEDIN_2026-12-13.md`.
