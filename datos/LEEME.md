# Datos del directorio

El archivo `directorio_carabanchel.csv` contiene **28 fichas** extraídas del Portal de Datos Abiertos del Ayuntamiento de Madrid el **11 de diciembre de 2026**.

## Fuentes oficiales

| Conjunto de datos | ID | URL |
|---|---:|---|
| Juntas Municipales de Distrito | 206688 | https://datos.madrid.es/dataset/206688-0-juntas-distrito |
| Organigrama del Ayuntamiento de Madrid | 795391 | https://datos.madrid.es/dataset/795391-0-organigrama-del-ayuntamiento-de-madrid-y-sus-organismos-autonomos |
| Oficinas de Línea Madrid | 200149 | https://datos.madrid.es/dataset/200149-0-oficinas-linea-madrid |
| Oficinas de registro | 202139 | https://datos.madrid.es/dataset/202139-0-oficinas-registro |
| Oficinas OMIC | 202923 | https://datos.madrid.es/dataset/202923-0-oficinas-omic |
| Oficinas de la Agencia Municipal de Empleo | 212086 | https://datos.madrid.es/dataset/212086-0-oficinas-empleo |
| Centros de servicios sociales municipales | 209094 | https://datos.madrid.es/dataset/209094-0-centros-servicios-sociales |
| Madrid Salud. Centros municipales | 201544 | https://datos.madrid.es/dataset/201544-0-centros-salud |
| Centros culturales municipales | 200304 | https://datos.madrid.es/dataset/200304-0-centros-culturales |
| Centros municipales de mayores | 200337 | https://datos.madrid.es/dataset/200337-0-centros-mayores |
| Polideportivos municipales | 200186 | https://datos.madrid.es/dataset/200186-0-polideportivos |
| Infraestructuras para el emprendimiento | 200507 | https://datos.madrid.es/dataset/200507-0-infraestructuras-emprendedores |
| Oficinas y trámites | 300663 | https://datos.madrid.es/dataset/300663-0-oficinas-tramites |

## Columnas del CSV

| Columna | Contenido |
|---|---|
| `id` | Identificador estable de la ficha. |
| `tipo` | `sede`, `oficina`, `servicio` o `persona`. |
| `nombre` | Nombre de la sede, oficina, servicio o persona. |
| `persona` | Persona de referencia, si se conoce. |
| `cargo` | Cargo de la persona de referencia. |
| `unidad` | Unidad u organismo responsable. |
| `distrito` | Distrito municipal. Todas las filas son de Carabanchel. |
| `direccion`, `codigo_postal`, `localidad` | Dirección postal. |
| `telefono`, `email` | Datos de contacto. |
| `horario` | Horario de atención resumido. |
| `web` | Página oficial de referencia. |
| `fuente` | Conjunto de datos de origen. |
| `actualizado` | Fecha de extracción de los datos. |
| `notas` | Observaciones, ámbito territorial o aclaraciones. |

## Advertencias

- Los datos proceden de fuentes públicas oficiales, pero pueden quedar desactualizados. Antes de un trámite importante, confirma en [madrid.es](https://www.madrid.es) o llamando al **010** (desde fuera de Madrid: **914 800 010**).
- La Junta Municipal de Distrito de Carabanchel no publica un teléfono directo en el conjunto de datos de juntas de distrito; por eso se indica el teléfono general de atención municipal.
- Los nombres y cargos de las personas de referencia provienen del organigrama y de la descripción del conjunto de datos oficial. Se incluyen únicamente con finalidad de transparencia y contacto institucional.
- Carabanchel es un **distrito del Ayuntamiento de Madrid**. No es un municipio independiente ni existe un "ayuntamiento de Carabanchel" separado. El nombre del programa se conserva tal como lo solicitó el usuario.

## Licencia de los datos

Los datos se reutilizan del Portal de Datos Abiertos del Ayuntamiento de Madrid. Consulta las condiciones de reutilización publicadas en https://datos.madrid.es. El código del programa se distribuye bajo licencia MIT (ver `LICENSE`).
