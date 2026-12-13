# Carabancheleko Udalaren Orrialde Horikoak

**Carabanchel barrutiko (Madril)** kontaktu-gida eta erreferentziazko pertsonen bilatzailea. Programak udal egoitzak, bulegoak, zerbitzuak eta arduradun publikoak bilatzen ditu izenaren, karguaren, helbidearen, telefonoaren, posta elektronikoaren edo gako-hitzen bidez.

Bi bertsio, portaera berarekin:

| Plataforma | Teknologia | Baldintzak |
|---|---|---|
| **Linux** | Java | Java 17 edo berriagoa |
| **Windows** | .NET | Windows 10/11. ZIPak `.exe` autokontenitua dakar (ez da .NET instalatu behar) |

**Hizkuntzak:** [Español](README.md) · [English](README.en.md) · [Euskara](README.eu.md) · [Bable / Asturianu](README.ast.md)

> **Ohar garrantzitsua:** Carabanchel **Madrilgo barruti bat** da, ez udalerri independentea. Ez dago “Carabancheleko udala” bereizirik; organo eskuduna **Carabanchel Barrutiko Udal Batzordea** da (*Junta Municipal de Distrito de Carabanchel*). Programaren izena eskatutako moduan mantendu da.

---

## Zer egiten du

- **28 fitxa** bilatzen ditu: egoitzak, bulegoak, zerbitzuak eta erreferentziazko pertsonak.
- Maiuskulak eta azentuak ez ditu bereizten: `maria teresa` bilaketak `María Teresa` aurkitzen du.
- Telefonoa, posta elektronikoa, kargua, unitatea, helbidea, ordutegia eta oharrak bilatzen ditu.
- Motaren arabera iragazten du: `persona`, `sede`, `oficina` edo `servicio`.
- Fitxa osoak erakusten ditu, iturriarekin eta eguneratze-datearekin.
- **JSON** irteera eskaintzen du beste programekin integratzeko.
- Argumenturik gabe exekutatuta, menu interaktiboa irekitzen du.
- Konexiorik gabe funtzionatzen du: datuak programaren barruan daude.

## Hasteko

### Linux

```bash
cd paginas-amarillas-carabanchel
./iniciar.sh
```

Bilaketa zuzenak:

```bash
./iniciar.sh buscar "Carlos Izquierdo"
./iniciar.sh buscar "servicios sociales"
./iniciar.sh listar --tipo=persona
./iniciar.sh ver jmd-carabanchel
```

Java bertsioa zuzenean ere exekuta dezakezu:

```bash
java -jar java/dist/paginas-amarillas-carabanchel.jar buscar "OMIC"
```

### Windows

Deskonprimitu ZIPa eta exekutatu aukera hauetako bat:

```bat
iniciar.bat
```

edo exekutagarri autokontenitua:

```bat
dotnet\publicar\win-x64\PaginasAmarillasCarabanchel.exe
```

Adibideak:

```bat
iniciar.bat buscar "servicios sociales"
iniciar.bat listar --tipo=persona
iniciar.bat ver css-zaida
```

Iturburutik konpilatu nahi baduzu, **.NET 8 SDK edo berriagoa** behar duzu:

```bat
cd dotnet
dotnet build -c Release
dotnet run -c Release -- buscar "cultura"
```

## Komandoak

Programaren komandoak eta eremu-izenak gaztelaniaz daude, erabiltzaileak eskatutako izenarekin bat etorriz.

| Komandoa | Deskribapena |
|---|---|
| `buscar <testua>` | Eremu guztietan bilatzen du. Hitz bat baino gehiago onartzen ditu. |
| `listar` | Fitxa guztiak erakusten ditu. |
| `ver <ID>` | Fitxa osoa erakusten du. |
| `tipos` | Motaren arabera zenbat fitxa dauden erakusten du. |
| `donde` | Zein data-fitxategi erabiltzen ari den adierazten du. |
| `ayuda` | Laguntza erakusten du. |
| `version` | Bertsioa eta datu-iturria erakusten ditu. |
| `interactivo` | Menu interaktiboa irekitzen du. |

### Aukerak

| Aukera | Deskribapena |
|---|---|
| `--tipo=persona\|sede\|oficina\|servicio` | Motaren arabera iragazten du. |
| `--limite=N` | Gehienezko emaitza-kopurua (lehenespenez 20; `0` = mugarik gabe). |
| `--json` | JSON irteera. |
| `--datos=BIDEA` | Beste CSV fitxategi bat erabiltzen du. |
| `-h`, `--help` | Laguntza. |
| `-v`, `--version` | Bertsioa. |

### Adibideak

```bash
# Barrutiko erreferentziazko pertsona
./iniciar.sh buscar "Carlos Izquierdo"

# Enplegu Agentziaren telefonoa
./iniciar.sh buscar "915 133 085"

# Gizarte zerbitzuen zentroak
./iniciar.sh buscar "servicios sociales"

# Pertsonak soilik
./iniciar.sh listar --tipo=persona

# Fitxa osoa
./iniciar.sh ver jmd-carabanchel

# Integrazioa
./iniciar.sh buscar "cultura" --json
```

JSON irteeraren adibidea (laburtuta):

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

## Gidaren edukia

| Mota | Fitxak | Adibideak |
|---|---:|---|
| Pertsona | 3 | Barrutiko zinegotzi-presidentea, barrutiko koordinatzailea, barrutiko idazkaria |
| Egoitza | 1 | Carabanchel Barrutiko Udal Batzordea |
| Bulegoa | 3 | OAC Carabanchel, OMIC, Carabanchelgo Hurbiltasun Agentzia |
| Zerbitzua | 21 | Gizarte zerbitzuak, Madrid Salud, kultura, adinekoak, kirola, enplegua, enpresa-haztegia |

Datuak **Madrilgo Udalaren Datu Irekien Atarian** atera ziren **2026ko abenduaren 11n**. Iturrien xehetasunak [`datos/LEEME.md`](datos/LEEME.md) fitxategian daude.

## Proiektuaren egitura

```text
paginas-amarillas-carabanchel/
├── datos/
│   ├── directorio_carabanchel.csv   # 28 fitxa
│   └── LEEME.md                     # iturriak eta zutabeak
├── java/                            # Linux bertsioa (Java 17+)
├── dotnet/                          # Windows bertsioa (.NET 8)
├── pruebas/                         # proba automatikoak
├── docs/                            # itzulitako gida didaktikoak
├── herramientas/                    # ispiluaren egiaztapena
├── .github/workflows/mirror.yml     # GitHub → GitLab
├── .gitlab-ci.yml                   # GitLab → GitHub
├── iniciar.sh                       # Linux abiarazlea
├── iniciar.bat                      # Windows abiarazlea
├── README.md                        # README gaztelaniaz
├── GUIA_DIDACTICA.md                # gida didaktikoa gaztelaniaz
├── LICENSE
└── CHANGELOG.md
```

## Iturburutik konpilatu

### Java (Linux)

```bash
cd java
./construir.sh
./ejecutar.sh version
```

JAR fitxategia `java/dist/paginas-amarillas-carabanchel.jar` bidean sortzen da, eta datuak baliabide gisa barruan daramatza.

### .NET (Windows edo Linux)

```bash
cd dotnet
dotnet build -c Release
dotnet run -c Release -- version
```

Windows x64rako exekutagarri autokontenitua argitaratzeko:

```bash
cd dotnet
./publicar_windows.sh
```

Emaitza `dotnet/publicar/win-x64/PaginasAmarillasCarabanchel.exe` da.

## Probak

```bash
./pruebas/probar_todo.sh
```

Scriptak CSVa egiaztatzen du, bi bertsioak konpilatzen ditu eta bertsio bakoitzean 15 proba exekutatzen ditu: pertsona-bilaketa, telefonoa, mota-iragazkia, azentuak, fitxa osoak, JSONa, menu interaktiboa eta kanpoko datuak kargatzea.

Bertsio bakarra probatzeko:

```bash
./pruebas/probar_java.sh
./pruebas/probar_dotnet.sh
```

## Datuak eguneratu

1. Deskargatu [`datos/LEEME.md`](datos/LEEME.md) fitxategian adierazitako datu-multzo ofizialak.
2. Editatu `datos/directorio_carabanchel.csv`, zutabeak eta `;` bereizlea mantenduta.
3. Eguneratu `actualizado` data.
4. Exekutatu `./pruebas/probar_todo.sh`.

Programak kanpoko CSVa aurkitzen badu, hura erabiltzen du; bestela, JAR edo exekutagarrian sartutako kopia erabiltzen du. Beste fitxategi bat ere adieraz dezakezu `--datos=BIDEA` aukerarekin.

## Ispilua eta argitalpenak

- **GitHub:** https://github.com/BENDER35/paginas-amarillas-carabanchel
- **GitLab:** https://gitlab.com/BENDER_5000/paginas-amarillas-carabanchel
- **Argitalpena:** https://github.com/BENDER35/paginas-amarillas-carabanchel/releases/latest

Gordailuak **norabide biko ispilu automatikoa** du:

- `.github/workflows/mirror.yml` fitxategiak GitHubeko push bakoitza GitLabera islatzen du.
- `.gitlab-ci.yml` fitxategiak GitLabeko push bakoitza GitHubera islatzen du.
- Bi fluxuek urruneko SHA alderatzen dute lehenengo, begiztak saihesteko.
- Tokenak CI sekretu gisa gordetzen dira (`GITLAB_TOKEN` GitHuben eta `GH_MIRROR_TOKEN` GitLaben). **Inoiz ez dira gordailuan gordetzen.**

Bi `main` adarrak bat datozela egiaztatzeko:

```bash
./herramientas/verificar_espejo.sh --esperar
```

## Pribatutasuna, etika eta lizentzia

- Erreferentziazko pertsonen izenak eta karguak Madrilgo Udalaren datu publikoetatik datoz (organigrama eta barrutiko batzordeak). Gardentasun eta kontaktu instituzionalerako sartu dira.
- Ez dago datu pertsonal pribaturik, etxeko telefono-zenbakirik edo informazio sentikorrik.
- Kaltetutako pertsona bazara eta zuzenketa edo ezabaketa eskatu nahi baduzu, ireki arazo bat.
- **Kodea:** MIT lizentzia (ikusi [`LICENSE`](LICENSE)).
- **Datuak:** Madrilgo Udalaren Datu Irekien Ataritik berrerabiliak; kontsultatu baldintzak https://datos.madrid.es helbidean.

## Oharra

Proiektu hau informatiboa da eta ez da ofiziala. Datuak iturri ofizialetatik badatoz ere, aldatu egin daitezke. Izapide garrantzitsuetarako, egiaztatu beti [madrid.es](https://www.madrid.es) helbidean edo deitu **010** zenbakira (Madriltik kanpotik: **914 800 010**).

## Kredituak

- Datuak: Madrilgo Udala, Datu Irekien Ataria.
- Garapena eta mantenua: BENDER35.
- Programaren izena: “Páginas Amarillas del Ayuntamiento de Carabanchel”.

---

## Lege-oharra

- **Izaki ez-ofiziala:** Proiektu hau herritarren ekimen informatiboa da, eta ez du loturarik datuak biltzen diren administrazio, erakunde edo enpresarekin. Ez da arreta edo tramiteetarako bide ofizial bat.
- **Egiazintasuna eta eguneratzea:** Datuak iturri publiko eta ofizialetatik datoz, hala adierazita dagoenean, baina akatsak izan ditzakete edo eguneratu gabe gelditu daitezke aurretiko abisurik gabe. Egiaztatu informazioa beti iturri ofizialean, erabilera ofizial edo garrantzitsuren aurretik.
- **Datu pertsonalak:** Harremanetarako datu publikoak bakarrik sartzen dira (kargu publikoak, zentralitako eta zerbitzuetako telefonoak, eta erakunde-webguneak). Kaltetutako pertsona bazara eta zure datuen zuzenketa, eguneratzea edo ezabatzea eskatu nahi baduzu, ireki *issue* bat biltegi honetan edo jarri harremanetan proiektuaren titularrarekin. Tratamendua (EB) 2016/679 Erregelamenduaren (DBEO/GDPR) eta 3/2018 Lege Organikoaren (LOPDGDD) arabera egiten da.
- **Jabetza intelektuala eta berrerabilpena:** Kodea `LICENSE` fitxategian adierazitako lizentziaren babesean banatzen da, halakorik badago. Hirugarrenen datuak eta edukiak dagozkien titularrenak dira, eta iturri bakoitzak argitaratutako baldintzak errespetatuz berrerabili behar dira (adibidez, open data baldintzak edo ODbL lizentzia, hala dagokionean).
- **Erantzukizuna:** Egilea ez da informazioaren erabileraz, horretan oinarritutako erabakietatik sortutako kalteez, ezta estekatutako guneetako edukiez ere erantzule egiten. Proiektu hau erabiltzeak lege-oharra onartzea dakar.
- **Larrialdiak eta curriculumak bidaltzea:** Ez erabili direktorio honetako telefonoak, helbide elektronikoak ezta helbideak ere larrialdietarako edo erakunderen edo enpresaren giza baliabideen sailera zure curriculuma bidaltzeko. Larrialdi-kasu batean deitu 112 zenbakira edo jarri harremanetan zuzenean dagokion zerbitzu ofizialarekin, eta zure curriculuma bidaltzeko erabili erakunde edo enpresa bakoitzaren lan-kanal ofizialak bakarrik. Proiektu hau informazio-direktorio bat baino ez da, eta ez da arreta, izapide edo langileen hautaketarako bide ofizial bat.

<!-- email-linkedin-v1.1.0 -->
## Posta elektronikoaren eta LinkedInen bidezko bilaketa (v1.1.0, 2026-12-13)

Serie honetako datu-base guztiek posta elektronikoaren eta LinkedIn kontuaren bidezko bilaketa onartzen dute. Mendekotasunik gabeko tresna komun:

```bash
python3 buscar_contactos.py --email testua
python3 buscar_contactos.py --linkedin enpresa
python3 buscar_contactos.py --con-email
python3 buscar_contactos.py --con-linkedin
```

`email_verificacion` zutabeak posta bakoitzaren egoera erakusten du (`ok_mx`, `sintaxis_ok_sin_mx`, `sintaxis_invalida`, `sin_correo_publicado`) eta `linkedin` zutabeak egiaztatutako enpresa orria dauka existitzen bada. Xehetasunak: `VERIFICACION_EMAIL_LINKEDIN_2026-12-13.md`.
