# Guía didáctica — Páginas Amarillas del Ayuntamiento de Carabanchel

**Idiomas:** [Español](GUIA_DIDACTICA.md) · [English](docs/guia_didactica_en.md) · [Euskara](docs/guia_didactica_eu.md) · [Bable / Asturianu](docs/guia_didactica_ast.md)

Esta guía está pensada para personas que quieren aprender a usar el programa, entender cómo está construido y practicar con búsquedas reales. No requiere conocimientos avanzados de programación, aunque la última parte está orientada a quien quiera modificar el código.

---

## 1. Para quién es esta guía

- Personas que necesitan localizar un teléfono, una dirección o una persona de referencia del distrito de Carabanchel.
- Estudiantes que quieren ver un ejemplo completo de aplicación de consola en Java y .NET.
- Docentes que buscan un caso práctico de datos abiertos, búsqueda de texto y documentación multilingüe.
- Personas que quieren aprender a publicar un proyecto en GitHub y GitLab con espejo automático.

## 2. Objetivos de aprendizaje

Al terminar esta guía sabrás:

1. Qué es la Junta Municipal de Distrito de Carabanchel y por qué el nombre del programa puede inducir a error.
2. Cómo instalar y ejecutar la versión Linux (Java) y la versión Windows (.NET).
3. Cómo buscar por nombre, teléfono, cargo, dirección o palabra clave.
4. Cómo interpretar una ficha y su salida JSON.
5. Cómo se organizan los datos y cómo actualizarlos.
6. Cómo compilar y ejecutar las pruebas automáticas.
7. Cómo funciona el espejo bidireccional entre GitHub y GitLab.

## 3. Contexto: Carabanchel y su Junta Municipal

Carabanchel es uno de los 21 distritos del municipio de Madrid. No tiene un ayuntamiento propio. El órgano que presta los servicios municipales en el distrito es la **Junta Municipal de Distrito de Carabanchel**, situada en la Plaza de Carabanchel, 1 (28025 Madrid).

El programa se llama “Páginas Amarillas del Ayuntamiento de Carabanchel” porque así se solicitó, pero internamente busca en la **Junta Municipal de Distrito** y en los servicios municipales que atienden al distrito: Oficina de Atención a la Ciudadanía, OMIC, servicios sociales, Madrid Salud, centros culturales, centros de mayores, polideportivos, agencia de empleo y vivero de empresas.

> **Idea clave:** los datos son oficiales, pero el programa no es una web oficial del Ayuntamiento. Para trámites importantes, confirma siempre en madrid.es o llamando al 010.

## 4. Instalación y primera ejecución

### 4.1. Linux (versión Java)

Requisitos:

- Un sistema Linux con Java 17 o superior.
- Comprobar la versión:

```bash
java -version
```

Si no tienes Java, instálalo con el gestor de paquetes de tu distribución. Por ejemplo, en Ubuntu/Debian:

```bash
sudo apt update
sudo apt install openjdk-17-jre
```

Descomprime el ZIP y entra en la carpeta:

```bash
cd paginas-amarillas-carabanchel
./iniciar.sh
```

La primera vez puede que el lanzador compile el JAR automáticamente. Verás un menú como este:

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

Escribe `1`, pulsa Enter y prueba con `Carlos`. Escribe `0` para salir.

### 4.2. Windows (versión .NET)

Requisitos:

- Windows 10 u 11.
- El ZIP incluye un ejecutable autocontenido, así que **no necesitas instalar .NET** para usarlo.

Descomprime el ZIP y haz doble clic en `iniciar.bat`, o abre una consola en la carpeta y ejecuta:

```bat
iniciar.bat
```

También puedes ejecutar directamente:

```bat
dotnet\publicar\win-x64\PaginasAmarillasCarabanchel.exe
```

Si quieres compilar desde el código fuente, instala el **SDK de .NET 8** y ejecuta:

```bat
cd dotnet
dotnet build -c Release
dotnet run -c Release -- version
```

### 4.3. macOS u otros sistemas

La versión Java es multiplataforma. Si tienes Java 17 o superior, puedes ejecutar el JAR:

```bash
java -jar java/dist/paginas-amarillas-carabanchel.jar
```

## 5. Cómo buscar

### 5.1. Búsqueda libre

El programa busca en todos los campos a la vez:

```bash
./iniciar.sh buscar "Carlos Izquierdo"
./iniciar.sh buscar "servicios sociales"
./iniciar.sh buscar "915 133 085"
./iniciar.sh buscar "cultura"
./iniciar.sh buscar "Vista Alegre"
```

La búsqueda:

- No distingue mayúsculas de minúsculas.
- Ignora los acentos: `maria` encuentra `María`.
- Exige que aparezcan **todas** las palabras, en cualquier orden.
- Ordena por relevancia: primero las coincidencias en el nombre y en la persona.

### 5.2. Filtrar por tipo

```bash
./iniciar.sh listar --tipo=persona
./iniciar.sh listar --tipo=sede
./iniciar.sh listar --tipo=oficina
./iniciar.sh listar --tipo=servicio
```

También puedes combinar búsqueda y filtro:

```bash
./iniciar.sh buscar "sociales" --tipo=servicio
```

### 5.3. Ver una ficha completa

Cada resultado tiene un **ID**. Úsalo con el comando `ver`:

```bash
./iniciar.sh ver jmd-carabanchel
./iniciar.sh ver persona-carlos-izquierdo
./iniciar.sh ver css-zaida
```

La ficha muestra:

- Nombre y tipo.
- Persona de referencia y cargo, si existen.
- Unidad u organismo.
- Dirección completa.
- Teléfono y correo electrónico.
- Horario.
- Web oficial.
- Notas.
- Fuente y fecha de actualización.

### 5.4. Limitar resultados

```bash
./iniciar.sh buscar "carabanchel" --limite=5
```

El valor `0` significa “sin límite”:

```bash
./iniciar.sh listar --limite=0
```

### 5.5. Salida JSON

La opción `--json` devuelve un array de objetos. Es útil para GUIs, scripts o integraciones:

```bash
./iniciar.sh buscar "cultura" --json
```

Puedes procesarlo con `jq` o con Python:

```bash
./iniciar.sh buscar "cultura" --json | jq '.[].nombre'
./iniciar.sh buscar "cultura" --json | python3 -c "import json,sys; print(len(json.load(sys.stdin)))"
```

## 6. Ejercicios guiados

### Ejercicio 1: localizar la sede principal

1. Ejecuta `./iniciar.sh buscar "Junta Municipal"`.
2. Localiza la ficha `jmd-carabanchel`.
3. Ejecuta `./iniciar.sh ver jmd-carabanchel`.
4. Anota la dirección, el correo y la persona de referencia.

**Pregunta:** ¿por qué el teléfono que aparece es el 010 y no un número directo?

**Respuesta:** porque el conjunto de datos oficial de juntas de distrito no publica un teléfono directo para Carabanchel; el Ayuntamiento centraliza la atención telefónica en el 010 (914 800 010 desde fuera de Madrid).

### Ejercicio 2: encontrar un teléfono

1. Busca `915 133 085`.
2. ¿Qué ficha aparece?
3. ¿A qué organismo pertenece?

**Solución:** es la Agencia de Proximidad de Carabanchel, de la Agencia para el Empleo.

### Ejercicio 3: comparar centros de servicios sociales

1. Busca `servicios sociales`.
2. Abre las tres fichas con `ver`.
3. Haz una tabla con nombre, dirección, teléfono y barrios de actuación.

### Ejercicio 4: búsqueda sin acentos

1. Busca `maria teresa`.
2. Comprueba que aparece `María Teresa Regalado Sonseca`.
3. Repite con `MARIA TERESA` y con `María Teresa`.

**Conclusión:** la normalización elimina acentos y mayúsculas antes de comparar.

### Ejercicio 5: integración con JSON

1. Ejecuta `./iniciar.sh listar --tipo=persona --json`.
2. Cuenta las personas con Python o `jq`.
3. Extrae sus cargos.

```bash
./iniciar.sh listar --tipo=persona --json | jq '.[] | {nombre, cargo}'
```

## 7. Cómo se organizan los datos

El archivo principal es `datos/directorio_carabanchel.csv`. Es un CSV con separador `;`, codificación UTF-8 y una fila por ficha.

Columnas principales:

| Columna | Ejemplo |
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
| `web` | URL oficial |
| `fuente` | conjunto de datos de origen |
| `actualizado` | `2026-12-11` |
| `notas` | observaciones |

### 7.1. Dónde se cargan los datos

El programa busca el CSV en este orden:

1. La ruta indicada con `--datos=RUTA`.
2. La variable de entorno `PAGINAS_AMARILLAS_DATOS`.
3. `datos/directorio_carabanchel.csv` en la carpeta actual.
4. `../datos/directorio_carabanchel.csv`.
5. Los datos incluidos dentro del JAR o del ejecutable .NET.

Esto permite usar el programa sin conexión y, a la vez, actualizar los datos sin recompilar: basta con editar el CSV externo.

### 7.2. Cómo actualizar el directorio

1. Consulta las fuentes en `datos/LEEME.md`.
2. Descarga el CSV oficial actualizado.
3. Copia los datos de Carabanchel en `datos/directorio_carabanchel.csv`.
4. Actualiza la fecha `actualizado`.
5. Ejecuta las pruebas:

```bash
./pruebas/probar_todo.sh
```

### 7.3. Reglas de calidad

- Cada `id` debe ser único.
- Cada fila debe tener `nombre`, `distrito`, `fuente` y al menos un contacto (teléfono o email).
- Los tipos permitidos son `sede`, `oficina`, `servicio` y `persona`.
- Las personas deben tener `persona` y `cargo`.
- No incluyas datos personales privados ni información sensible.

El script `pruebas/validar_datos.py` comprueba estas reglas automáticamente.

## 8. Cómo está construido el programa

### 8.1. Versión Java

```text
java/src/main/java/es/madrid/carabanchel/paginasamarillas/
├── Main.java        # CLI, menú interactivo y opciones
├── Directorio.java  # carga y consulta del CSV
├── Contacto.java    # modelo de una ficha
├── Buscador.java    # búsqueda y relevancia
├── Csv.java         # lector CSV sin dependencias
├── Texto.java       # normalización, recorte y escape JSON
└── Salida.java      # texto, tablas, fichas y JSON
```

La compilación usa `javac --release 17`. El JAR incluye `datos/directorio_carabanchel.csv` como recurso.

### 8.2. Versión .NET

```text
dotnet/
├── Program.cs       # CLI, menú y opciones
├── Directorio.cs    # carga y consulta del CSV
├── Contacto.cs
├── Buscador.cs
├── Csv.cs
├── Texto.cs
├── Salida.cs
└── PaginasAmarillasCarabanchel.csproj
```

El proyecto usa `net8.0` con `RollForward=LatestMajor`, de modo que también funciona con runtimes más nuevos. Los datos se incluyen como recurso embebido.

### 8.3. Flujo de una búsqueda

1. El usuario escribe `buscar "Carlos Izquierdo"`.
2. `Main` separa el comando y las opciones.
3. `Directorio` carga el CSV en memoria.
4. `Buscador` normaliza la consulta y todos los campos.
5. Se exige que aparezcan todos los términos.
6. Se puntúa cada coincidencia.
7. Se ordenan y se recortan los resultados.
8. `Salida` imprime la tabla o el JSON.

## 9. Pruebas automáticas

```bash
./pruebas/probar_todo.sh
```

El script hace lo siguiente:

1. Valida el CSV con `validar_datos.py`.
2. Compila la versión Java.
3. Ejecuta 15 pruebas de Java.
4. Compila la versión .NET.
5. Ejecuta las mismas 15 pruebas en .NET.

Pruebas incluidas:

- Versión y ayuda.
- Búsqueda por persona, teléfono, OMIC y servicios sociales.
- Búsqueda sin acentos.
- Filtro por tipo.
- Ficha completa con email y dirección.
- Mensaje sin resultados.
- Modo interactivo.
- JSON válido.
- Carga de un CSV externo con `--datos`.

Si una prueba falla, el script muestra la salida y devuelve un código de error.

## 10. Compilar y publicar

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

### Ejecutable Windows autocontenido

```bash
cd dotnet
./publicar_windows.sh
```

Se genera `dotnet/publicar/win-x64/PaginasAmarillasCarabanchel.exe`. Ese archivo funciona en Windows x64 sin instalar .NET.

## 11. Espejo GitHub ↔ GitLab

El proyecto se publica en:

- GitHub: https://github.com/BENDER35/paginas-amarillas-carabanchel
- GitLab: https://gitlab.com/BENDER_5000/paginas-amarillas-carabanchel

### 11.1. Dirección GitHub → GitLab

Cada push a `main` o a una etiqueta `v*` en GitHub ejecuta `.github/workflows/mirror.yml`, que:

1. Lee el SHA de GitLab.
2. Si ya coincide, termina sin hacer nada.
3. Si no coincide, hace `git push` a GitLab.

### 11.2. Dirección GitLab → GitHub

Cada push a `main` o a una etiqueta en GitLab ejecuta `.gitlab-ci.yml`, que hace lo mismo en sentido contrario usando la variable `GH_MIRROR_TOKEN`.

### 11.3. Prevención de bucles

Antes de empujar, cada flujo compara el SHA remoto con el SHA del commit actual. Si son iguales, no empuja. Así se evita un bucle infinito entre las dos plataformas.

### 11.4. Verificar el espejo

```bash
./herramientas/verificar_espejo.sh --esperar
```

El script consulta `git ls-remote` en los dos repositorios y compara la rama `main`.

### 11.5. Seguridad de los tokens

- `GITLAB_TOKEN` se guarda como secreto en GitHub Actions.
- `GH_MIRROR_TOKEN` se guarda como variable enmascarada en GitLab CI/CD.
- Los tokens no se escriben en el repositorio ni en los logs.
- Si un token se filtra, revócalo y crea uno nuevo.

## 12. Solución de problemas

### “No se encontró directorio_carabanchel.csv”

Ejecuta el programa desde la carpeta del proyecto o indica la ruta:

```bash
./iniciar.sh --datos=/ruta/al/directorio_carabanchel.csv buscar "OMIC"
```

### “java: command not found”

Instala Java 17 o superior y comprueba:

```bash
java -version
```

### “You must install .NET”

Usa el ejecutable autocontenido de `dotnet/publicar/win-x64/` o instala el runtime de .NET 8.

### Los acentos se ven mal en Windows

Abre `iniciar.bat` (ya ejecuta `chcp 65001`) o usa Windows Terminal. También puedes ejecutar:

```bat
chcp 65001
```

### El espejo no se actualiza

1. Comprueba que los flujos existen en la rama `main`.
2. Revisa que los secretos `GITLAB_TOKEN` y `GH_MIRROR_TOKEN` estén configurados.
3. Consulta la pestaña **Actions** en GitHub y **CI/CD → Pipelines** en GitLab.
4. Ejecuta `./herramientas/verificar_espejo.sh`.

### Una búsqueda no encuentra lo esperado

- Prueba una palabra más general.
- Revisa que todas las palabras existan en la ficha.
- Usa `listar --tipo=...` para ver el tipo completo.
- Comprueba el CSV con `python3 pruebas/validar_datos.py`.

## 13. Glosario

- **CSV:** archivo de texto con valores separados por punto y coma.
- **JSON:** formato de texto para intercambiar datos.
- **JAR:** archivo empaquetado de Java.
- **.NET:** plataforma de desarrollo de Microsoft.
- **Autocontenido:** ejecutable que incluye el runtime necesario.
- **Espejo:** copia automática de un repositorio en otra plataforma.
- **SHA:** identificador único de un commit.
- **Normalización:** proceso de quitar acentos y mayúsculas para comparar texto.
- **JMD:** Junta Municipal de Distrito.

## 14. Ética, privacidad y datos abiertos

Este proyecto utiliza datos públicos del Ayuntamiento de Madrid. Al reutilizarlos:

- Cita la fuente.
- No presentes los datos como una web oficial.
- No los uses para fines de acoso, spam o vigilancia.
- Respeta las condiciones de reutilización de datos.madrid.es.
- Si detectas un error, abre una incidencia o contacta con el organismo competente.

Los nombres de personas de referencia se incluyen porque el organigrama municipal los publica como parte de la estructura organizativa. Su finalidad aquí es facilitar el contacto institucional.

## 15. Siguientes pasos

Puedes ampliar el proyecto con:

- Una interfaz gráfica (Swing, JavaFX, WPF o MAUI).
- Una API REST local.
- Exportación a vCard o CSV filtrado.
- Actualización automática desde la API CKAN de datos.madrid.es.
- Pruebas en Windows reales con GitHub Actions.
- Traducción de la interfaz a euskera, inglés y bable.

---

**Licencia del código:** MIT. **Datos:** Ayuntamiento de Madrid (datos abiertos). **Aviso:** proyecto informativo no oficial.
