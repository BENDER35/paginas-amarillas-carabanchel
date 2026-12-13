# Carabanchel Town Hall Yellow Pages

Contact directory and reference persons for the **district of Carabanchel (Madrid)**. The program searches municipal offices, services and public officials by name, role, address, phone, email or keyword.

Two versions with the same behaviour:

| Platform | Technology | Requirements |
|---|---|---|
| **Linux** | Java | Java 17 or later |
| **Windows** | .NET | Windows 10/11. The ZIP includes a self-contained `.exe` (no .NET installation needed) |

**Languages:** [Español](README.md) · [English](README.en.md) · [Euskara](README.eu.md) · [Bable / Asturianu](README.ast.md)

> **Important note:** Carabanchel is a **district of the City of Madrid**, not an independent municipality. There is no separate "Carabanchel town hall"; the competent body is the **Junta Municipal de Distrito de Carabanchel** (Carabanchel District Board). The requested program name is kept for consistency.

---

## What it does

- Searches **28 records** of offices, services and reference persons.
- Ignores case and accents: `maria teresa` finds `María Teresa`.
- Searches phone, email, role, unit, address, opening hours and notes.
- Filters by type: `persona`, `sede`, `oficina` or `servicio`.
- Shows full records with source and update date.
- Provides **JSON** output for integration.
- Includes an interactive menu when run without arguments.
- Works offline: the data is bundled with the program.

## Quick start

### Linux

```bash
cd paginas-amarillas-carabanchel
./iniciar.sh
```

Direct searches:

```bash
./iniciar.sh buscar "Carlos Izquierdo"
./iniciar.sh buscar "servicios sociales"
./iniciar.sh listar --tipo=persona
./iniciar.sh ver jmd-carabanchel
```

You can also run the Java version directly:

```bash
java -jar java/dist/paginas-amarillas-carabanchel.jar buscar "OMIC"
```

### Windows

Unzip the release and run one of these:

```bat
iniciar.bat
```

or the self-contained executable:

```bat
dotnet\publicar\win-x64\PaginasAmarillasCarabanchel.exe
```

Examples:

```bat
iniciar.bat buscar "servicios sociales"
iniciar.bat listar --tipo=persona
iniciar.bat ver css-zaida
```

To build from source you need the **.NET 8 SDK or later**:

```bat
cd dotnet
dotnet build -c Release
dotnet run -c Release -- buscar "cultura"
```

## Commands

| Command | Description |
|---|---|
| `buscar <text>` | Searches every field. Multiple words allowed. |
| `listar` | Lists all records. |
| `ver <ID>` | Shows the full record. |
| `tipos` | Counts records by type. |
| `donde` | Shows which data file is in use. |
| `ayuda` | Shows help. |
| `version` | Shows version and data source. |
| `interactivo` | Opens the interactive menu. |

### Options

| Option | Description |
|---|---|
| `--tipo=persona\|sede\|oficina\|servicio` | Filters by record type. |
| `--limite=N` | Maximum number of results (default 20; `0` = no limit). |
| `--json` | JSON output. |
| `--datos=PATH` | Uses an alternative CSV file. |
| `-h`, `--help` | Help. |
| `-v`, `--version` | Version. |

### Examples

```bash
# District reference person
./iniciar.sh buscar "Carlos Izquierdo"

# Employment Agency phone
./iniciar.sh buscar "915 133 085"

# Social services centres
./iniciar.sh buscar "servicios sociales"

# People only
./iniciar.sh listar --tipo=persona

# Full record
./iniciar.sh ver jmd-carabanchel

# Integration
./iniciar.sh buscar "cultura" --json
```

Example JSON output (shortened):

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

## Directory contents

| Type | Records | Examples |
|---|---:|---|
| Person | 3 | District President, District Coordinator, District Secretary |
| Headquarters | 1 | Carabanchel District Board |
| Office | 3 | OAC Carabanchel, OMIC, Employment Agency |
| Service | 21 | Social services, public health, culture, seniors, sports, employment, business incubator |

Data was extracted from the **Madrid City Council Open Data Portal** on **11 December 2026**. Full source details are in [`datos/LEEME.md`](datos/LEEME.md).

## Project layout

```text
paginas-amarillas-carabanchel/
├── datos/
│   ├── directorio_carabanchel.csv   # 28 records
│   └── LEEME.md                     # sources and columns
├── java/                            # Linux version (Java 17+)
├── dotnet/                          # Windows version (.NET 8)
├── pruebas/                         # automated tests
├── docs/                            # translated teaching guides
├── herramientas/                    # mirror verification
├── .github/workflows/mirror.yml     # GitHub → GitLab
├── .gitlab-ci.yml                   # GitLab → GitHub
├── iniciar.sh                       # Linux launcher
├── iniciar.bat                      # Windows launcher
├── README.md                        # Spanish README
├── GUIA_DIDACTICA.md                # Spanish teaching guide
├── LICENSE
└── CHANGELOG.md
```

## Build from source

### Java (Linux)

```bash
cd java
./construir.sh
./ejecutar.sh version
```

The JAR is generated at `java/dist/paginas-amarillas-carabanchel.jar` and embeds the data as a resource.

### .NET (Windows or Linux)

```bash
cd dotnet
dotnet build -c Release
dotnet run -c Release -- version
```

Publish a self-contained Windows x64 executable:

```bash
cd dotnet
./publicar_windows.sh
```

The result is `dotnet/publicar/win-x64/PaginasAmarillasCarabanchel.exe`.

## Tests

```bash
./pruebas/probar_todo.sh
```

The script validates the CSV, builds both versions and runs 15 tests on each: person search, phone search, type filter, accents, full records, JSON, interactive mode and external data loading.

To run only one version:

```bash
./pruebas/probar_java.sh
./pruebas/probar_dotnet.sh
```

## Updating the data

1. Download the official datasets listed in [`datos/LEEME.md`](datos/LEEME.md).
2. Edit `datos/directorio_carabanchel.csv`, keeping the columns and the `;` separator.
3. Update the `actualizado` date.
4. Run `./pruebas/probar_todo.sh`.

The program loads an external CSV if present; otherwise it uses the copy embedded in the JAR or executable. You can also point to another file with `--datos=PATH`.

## Mirror and releases

- **GitHub:** https://github.com/BENDER35/paginas-amarillas-carabanchel
- **GitLab:** https://gitlab.com/BENDER_5000/paginas-amarillas-carabanchel
- **Release:** https://github.com/BENDER35/paginas-amarillas-carabanchel/releases/latest

The repository uses an **automatic bidirectional mirror**:

- `.github/workflows/mirror.yml` mirrors every GitHub push to GitLab.
- `.gitlab-ci.yml` mirrors every GitLab push to GitHub.
- Both workflows compare the remote SHA first to avoid loops.
- Tokens are stored as CI secrets (`GITLAB_TOKEN` on GitHub and `GH_MIRROR_TOKEN` on GitLab). **They are never stored in the repository.**

Verify that both `main` branches match:

```bash
./herramientas/verificar_espejo.sh --esperar
```

## Privacy, ethics and licence

- Names and roles of reference persons come from public Madrid City Council datasets (organisational chart and district boards). They are included for transparency and institutional contact purposes.
- No private personal data, home phone numbers or sensitive information is included.
- If you are an affected person and want a correction or removal, please open an issue.
- **Code:** MIT licence (see [`LICENSE`](LICENSE)).
- **Data:** reused from the Madrid City Council Open Data Portal; check its terms at https://datos.madrid.es.

## Disclaimer

This is an informative, unofficial project. Although the data comes from official sources, it may change. For important procedures, always confirm at [madrid.es](https://www.madrid.es) or call **010** (from outside Madrid: **914 800 010**).

## Credits

- Data: Madrid City Council, Open Data Portal.
- Development and maintenance: BENDER35.
- Program name: “Páginas Amarillas del Ayuntamiento de Carabanchel”.

---

## Legal notice

- **Unofficial nature:** This is a citizen, information-only initiative, with no affiliation to the administration, body or company whose data are collected here. It is not an official service or processing channel.
- **Accuracy and updates:** The data come from public, official sources where stated, but may contain errors or become outdated without prior notice. Always verify the information at the official source before any official or relevant use.
- **Personal data:** Only public contact data are included (public offices, switchboard/service phone numbers and institutional websites). If you are an affected person and wish to request correction, updating or deletion of your data, please open an issue in this repository or contact the project owner. Processing complies with Regulation (EU) 2016/679 (GDPR) and Spanish Organic Law 3/2018 (LOPDGDD).
- **Intellectual property and reuse:** The code is distributed under the licence stated in `LICENSE`, if any. Third-party data and content belong to their respective owners and must be reused in accordance with the terms published by each source (for example, open data terms or the ODbL licence where applicable).
- **Liability:** The author is not liable for how the information is used, for damage arising from decisions based on it, or for the content of linked sites. Using this project implies acceptance of this notice.
- **Emergencies and submitting CVs:** Do not use the phone numbers, email addresses or postal addresses in this directory for emergencies or to send your CV to the human resources department of any body or company listed here. In an emergency call 112 or contact the relevant official service directly, and to submit your CV use only the official employment channels of each body or company. This project is only an information directory and is not an official channel for assistance, processing or staff recruitment.

<!-- email-linkedin-v1.1.0 -->
## Search by email and LinkedIn (v1.1.0, 2026-12-13)

Every database in this series supports searching by email address and by LinkedIn account. Common dependency-free tool:

```bash
python3 buscar_contactos.py --email text
python3 buscar_contactos.py --linkedin company
python3 buscar_contactos.py --con-email
python3 buscar_contactos.py --con-linkedin
```

The `email_verificacion` column shows each email's status (`ok_mx`, `sintaxis_ok_sin_mx`, `sintaxis_invalida`, `sin_correo_publicado`) and the `linkedin` column holds the verified corporate page when one exists. Per-repository detail: `VERIFICACION_EMAIL_LINKEDIN_2026-12-13.md`.
