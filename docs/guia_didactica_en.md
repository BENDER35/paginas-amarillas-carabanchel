# Teaching guide — Carabanchel Town Hall Yellow Pages

**Languages:** [Español](../GUIA_DIDACTICA.md) · [English](guia_didactica_en.md) · [Euskara](guia_didactica_eu.md) · [Bable / Asturianu](guia_didactica_ast.md)

This guide is for people who want to use the program, understand how it is built and practise with real searches. No advanced programming knowledge is required, although the last sections are aimed at those who want to modify the code.

---

## 1. Who this guide is for

- People who need a phone number, address or reference person in the district of Carabanchel.
- Students looking for a complete console application example in Java and .NET.
- Teachers looking for a practical case study on open data, text search and multilingual documentation.
- People who want to learn how to publish a project on GitHub and GitLab with an automatic mirror.

## 2. Learning objectives

By the end of this guide you will know how to:

1. Explain what the Carabanchel District Board is.
2. Install and run the Linux (Java) and Windows (.NET) versions.
3. Search by name, phone, role, address or keyword.
4. Read a full record and its JSON output.
5. Understand how the data is organised and how to update it.
6. Build the project and run the automated tests.
7. Understand the bidirectional mirror between GitHub and GitLab.

## 3. Context: Carabanchel and its District Board

Carabanchel is one of the 21 districts of the city of Madrid. It does not have its own town hall. The body that delivers municipal services in the district is the **Junta Municipal de Distrito de Carabanchel**, located at Plaza de Carabanchel, 1 (28025 Madrid).

The program is called “Carabanchel Town Hall Yellow Pages” because that was the requested name, but internally it searches the **District Board** and the municipal services that serve the district: Citizen Service Office, consumer information office, social services, public health, cultural centres, senior centres, sports centres, employment agency and business incubator.

> **Key idea:** the data is official, but the program is not an official City Council website. For important procedures, always confirm at madrid.es or by calling 010.

## 4. Installation and first run

### 4.1. Linux (Java version)

Requirements:

- Linux with Java 17 or later.
- Check your version:

```bash
java -version
```

If Java is missing, install it with your package manager. For Ubuntu/Debian:

```bash
sudo apt update
sudo apt install openjdk-17-jre
```

Unzip the release and enter the folder:

```bash
cd paginas-amarillas-carabanchel
./iniciar.sh
```

The launcher may build the JAR automatically the first time. You will see a menu like this:

```text
==============================================================
  Páginas Amarillas del Ayuntamiento de Carabanchel
  Directorio de contacto y personas de referencia
==============================================================

MENÚ PRINCIPAL
  1. Buscar por texto
  2. Ver todas las fichas
  3. Buscar por tipo
  4. Ver ficha por ID
  5. Ver tipos disponibles
  6. Ayuda
  7. Origen de los datos
  0. Salir
Elige una opción:
```

Type `1`, press Enter and try `Carlos`. Type `0` to exit.

### 4.2. Windows (.NET version)

Requirements:

- Windows 10 or 11.
- The ZIP includes a self-contained executable, so **you do not need to install .NET** to use it.

Unzip the release and double-click `iniciar.bat`, or open a terminal in the folder and run:

```bat
iniciar.bat
```

You can also run the executable directly:

```bat
dotnet\publicar\win-x64\PaginasAmarillasCarabanchel.exe
```

To build from source, install the **.NET 8 SDK** and run:

```bat
cd dotnet
dotnet build -c Release
dotnet run -c Release -- version
```

### 4.3. macOS and other systems

The Java version is cross-platform. With Java 17 or later you can run the JAR:

```bash
java -jar java/dist/paginas-amarillas-carabanchel.jar
```

## 5. How to search

### 5.1. Free search

The program searches every field at once:

```bash
./iniciar.sh buscar "Carlos Izquierdo"
./iniciar.sh buscar "servicios sociales"
./iniciar.sh buscar "915 133 085"
./iniciar.sh buscar "cultura"
./iniciar.sh buscar "Vista Alegre"
```

Search behaviour:

- Case-insensitive.
- Accent-insensitive: `maria` finds `María`.
- All words must appear, in any order.
- Results are ranked by relevance: name and person matches come first.

### 5.2. Filter by type

```bash
./iniciar.sh listar --tipo=persona
./iniciar.sh listar --tipo=sede
./iniciar.sh listar --tipo=oficina
./iniciar.sh listar --tipo=servicio
```

You can combine search and filter:

```bash
./iniciar.sh buscar "sociales" --tipo=servicio
```

### 5.3. View a full record

Each result has an **ID**. Use it with `ver`:

```bash
./iniciar.sh ver jmd-carabanchel
./iniciar.sh ver persona-carlos-izquierdo
./iniciar.sh ver css-zaida
```

A full record shows:

- Name and type.
- Reference person and role, when available.
- Unit or organisation.
- Full address.
- Phone and email.
- Opening hours.
- Official website.
- Notes.
- Source and update date.

### 5.4. Limit results

```bash
./iniciar.sh buscar "carabanchel" --limite=5
```

`0` means “no limit”:

```bash
./iniciar.sh listar --limite=0
```

### 5.5. JSON output

The `--json` option returns an array of objects. It is useful for GUIs, scripts or integrations:

```bash
./iniciar.sh buscar "cultura" --json
```

Process it with `jq` or Python:

```bash
./iniciar.sh buscar "cultura" --json | jq '.[].nombre'
./iniciar.sh buscar "cultura" --json | python3 -c "import json,sys; print(len(json.load(sys.stdin)))"
```

## 6. Guided exercises

### Exercise 1: find the main office

1. Run `./iniciar.sh buscar "Junta Municipal"`.
2. Find the `jmd-carabanchel` record.
3. Run `./iniciar.sh ver jmd-carabanchel`.
4. Note the address, email and reference person.

**Question:** why is the phone number 010 instead of a direct number?

**Answer:** the official district board dataset does not publish a direct phone number for Carabanchel; the City Council centralises telephone attention on 010 (914 800 010 from outside Madrid).

### Exercise 2: find a phone number

1. Search for `915 133 085`.
2. Which record appears?
3. Which organisation does it belong to?

**Answer:** the Carabanchel Employment Agency, part of the Employment Agency.

### Exercise 3: compare social services centres

1. Search `servicios sociales`.
2. Open all three records with `ver`.
3. Build a table with name, address, phone and coverage areas.

### Exercise 4: accent-insensitive search

1. Search `maria teresa`.
2. Check that `María Teresa Regalado Sonseca` appears.
3. Repeat with `MARIA TERESA` and `María Teresa`.

**Conclusion:** normalisation removes accents and case before comparing.

### Exercise 5: JSON integration

1. Run `./iniciar.sh listar --tipo=persona --json`.
2. Count the people with Python or `jq`.
3. Extract their roles.

```bash
./iniciar.sh listar --tipo=persona --json | jq '.[] | {nombre, cargo}'
```

## 7. How the data is organised

The main file is `datos/directorio_carabanchel.csv`. It is a UTF-8 CSV with `;` as separator and one row per record.

Main columns:

| Column | Example |
|---|---|
| `id` | `jmd-carabanchel` |
| `tipo` | `sede` |
| `nombre` | `Junta Municipal del Distrito de Carabanchel` |
| `persona` | `Carlos Izquierdo Torres` |
| `cargo` | `Concejal Presidente` |
| `unidad` | `Junta Municipal de Distrito de Carabanchel` |
| `distrito` | `Carabanchel` |
| `direccion` | `Plaza de Carabanchel, 1` |
| `codigo_postal` | `28025` |
| `localidad` | `Madrid` |
| `telefono` | `010 / 914 800 010` |
| `email` | `jmcarabanchel@madrid.es` |
| `horario` | `Lunes a viernes, de 9:00 a 14:00` |
| `web` | official URL |
| `fuente` | source dataset |
| `actualizado` | `2026-12-11` |
| `notas` | remarks |

### 7.1. Where the data is loaded from

The program looks for the CSV in this order:

1. The path given with `--datos=PATH`.
2. The `PAGINAS_AMARILLAS_DATOS` environment variable.
3. `datos/directorio_carabanchel.csv` in the current folder.
4. `../datos/directorio_carabanchel.csv`.
5. The data embedded inside the JAR or .NET executable.

This allows offline use and lets you update the data without recompiling: just edit the external CSV.

### 7.2. How to update the directory

1. Check the sources in `datos/LEEME.md`.
2. Download the updated official CSV.
3. Copy the Carabanchel rows into `datos/directorio_carabanchel.csv`.
4. Update the `actualizado` date.
5. Run the tests:

```bash
./pruebas/probar_todo.sh
```

### 7.3. Quality rules

- Every `id` must be unique.
- Every row must have `nombre`, `distrito`, `fuente` and at least one contact method (phone or email).
- Allowed types are `sede`, `oficina`, `servicio` and `persona`.
- People must have `persona` and `cargo`.
- Do not include private personal data or sensitive information.

The `pruebas/validar_datos.py` script checks these rules automatically.

## 8. How the program is built

### 8.1. Java version

```text
java/src/main/java/es/madrid/carabanchel/paginasamarillas/
├── Main.java        # CLI, interactive menu and options
├── Directorio.java  # CSV loading and querying
├── Contacto.java    # record model
├── Buscador.java    # search and relevance
├── Csv.java         # dependency-free CSV reader
├── Texto.java       # normalisation, truncation and JSON escaping
└── Salida.java      # text, tables, records and JSON
```

Compilation uses `javac --release 17`. The JAR embeds `datos/directorio_carabanchel.csv` as a resource.

### 8.2. .NET version

```text
dotnet/
├── Program.cs       # CLI, menu and options
├── Directorio.cs    # CSV loading and querying
├── Contacto.cs
├── Buscador.cs
├── Csv.cs
├── Texto.cs
├── Salida.cs
└── PaginasAmarillasCarabanchel.csproj
```

The project targets `net8.0` with `RollForward=LatestMajor`, so it also runs on newer runtimes. The data is embedded as a resource.

### 8.3. Search flow

1. The user types `buscar "Carlos Izquierdo"`.
2. `Main` separates the command and options.
3. `Directorio` loads the CSV into memory.
4. `Buscador` normalises the query and all fields.
5. Every term must appear.
6. Each match is scored.
7. Results are sorted and limited.
8. `Salida` prints the table or JSON.

## 9. Automated tests

```bash
./pruebas/probar_todo.sh
```

The script:

1. Validates the CSV with `validar_datos.py`.
2. Builds the Java version.
3. Runs 15 Java tests.
4. Builds the .NET version.
5. Runs the same 15 tests on .NET.

Tests cover:

- Version and help.
- Person, phone, OMIC and social services searches.
- Accent-insensitive search.
- Type filter.
- Full record with email and address.
- No-results message.
- Interactive mode.
- Valid JSON.
- External CSV loading with `--datos`.

If a test fails, the script prints the output and returns an error code.

## 10. Build and publish

### Java

```bash
cd java
./construir.sh
./ejecutar.sh version
```

### .NET

```bash
cd dotnet
./construir.sh
./ejecutar.sh version
```

### Self-contained Windows executable

```bash
cd dotnet
./publicar_windows.sh
```

This generates `dotnet/publicar/win-x64/PaginasAmarillasCarabanchel.exe`, which runs on Windows x64 without installing .NET.

## 11. GitHub ↔ GitLab mirror

The project is published at:

- GitHub: https://github.com/BENDER35/paginas-amarillas-carabanchel
- GitLab: https://gitlab.com/BENDER_5000/paginas-amarillas-carabanchel

### 11.1. GitHub → GitLab

Every push to `main` or a `v*` tag on GitHub runs `.github/workflows/mirror.yml`, which:

1. Reads the GitLab SHA.
2. Stops if it already matches.
3. Otherwise pushes to GitLab.

### 11.2. GitLab → GitHub

Every push to `main` or a tag on GitLab runs `.gitlab-ci.yml`, which does the same in the opposite direction using the `GH_MIRROR_TOKEN` variable.

### 11.3. Loop prevention

Before pushing, each workflow compares the remote SHA with the current commit SHA. If they are equal, it does not push. This prevents an infinite loop.

### 11.4. Verifying the mirror

```bash
./herramientas/verificar_espejo.sh --esperar
```

The script queries `git ls-remote` in both repositories and compares the `main` branch.

### 11.5. Token security

- `GITLAB_TOKEN` is stored as a GitHub Actions secret.
- `GH_MIRROR_TOKEN` is stored as a masked GitLab CI/CD variable.
- Tokens are never written to the repository or logs.
- If a token leaks, revoke it and create a new one.

## 12. Troubleshooting

### “directorio_carabanchel.csv not found”

Run the program from the project folder or provide the path:

```bash
./iniciar.sh --datos=/path/to/directorio_carabanchel.csv buscar "OMIC"
```

### “java: command not found”

Install Java 17 or later and check:

```bash
java -version
```

### “You must install .NET”

Use the self-contained executable in `dotnet/publicar/win-x64/` or install the .NET 8 runtime.

### Accents look wrong on Windows

Run `iniciar.bat` (it already runs `chcp 65001`) or use Windows Terminal. You can also run:

```bat
chcp 65001
```

### The mirror does not update

1. Check that the workflows exist on the `main` branch.
2. Check that `GITLAB_TOKEN` and `GH_MIRROR_TOKEN` secrets are configured.
3. Check the **Actions** tab on GitHub and **CI/CD → Pipelines** on GitLab.
4. Run `./herramientas/verificar_espejo.sh`.

### A search does not find what you expect

- Try a more general word.
- Check that every word exists in the record.
- Use `listar --tipo=...` to see the full type.
- Validate the CSV with `python3 pruebas/validar_datos.py`.

## 13. Glossary

- **CSV:** text file with semicolon-separated values.
- **JSON:** text format for exchanging data.
- **JAR:** Java archive.
- **.NET:** Microsoft development platform.
- **Self-contained:** executable that includes the required runtime.
- **Mirror:** automatic copy of a repository to another platform.
- **SHA:** unique identifier of a commit.
- **Normalisation:** removing accents and case before comparing text.
- **JMD:** Junta Municipal de Distrito (District Board).

## 14. Ethics, privacy and open data

This project uses public Madrid City Council data. When reusing it:

- Cite the source.
- Do not present the data as an official website.
- Do not use it for harassment, spam or surveillance.
- Respect the reuse terms at datos.madrid.es.
- If you find an error, open an issue or contact the competent body.

Reference persons' names are included because the municipal organisational chart publishes them as part of the organisational structure. Their purpose here is to facilitate institutional contact.

## 15. Next steps

You can extend the project with:

- A graphical interface (Swing, JavaFX, WPF or MAUI).
- A local REST API.
- vCard or filtered CSV export.
- Automatic updates from the datos.madrid.es CKAN API.
- Real Windows testing with GitHub Actions.
- Translating the user interface into Basque, English and Asturian.

---

**Code licence:** MIT. **Data:** Madrid City Council (open data). **Disclaimer:** unofficial, informative project.
