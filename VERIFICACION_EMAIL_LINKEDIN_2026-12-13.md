# Verificación email + LinkedIn — paginas_amarillas_aytocarabanchel (v1.1.0, 2026-12-13)

Actualización masiva de la serie `paginas_amarillas_*`: búsqueda por correo y LinkedIn, verificación de correos e importación desde `sc_env_can (open)/enviados.json`.

- LinkedIn corporativo asignado: `https://www.linkedin.com/company/ayuntamiento-de-madrid`
- Filas con LinkedIn tras la actualización: 97
- Correos con MX correcto en esta pasada: 22
- Correos importados desde enviados.json: 70

## Importados desde enviados.json

- `ag.politicasvivienda@madrid.es`
- `ag.umam@madrid.es`
- `ana@madrid.es`
- `bertacaceres3@madrid.es`
- `cdturismo@madrid.es`
- `cmsusera@madrid.es`
- `comunicacion@madrid.es`
- `dg.ambibliotecas@madrid.es`
- `dg.contraser@madrid.es`
- `dg.economia@madrid.es`
- `dg.regjururbanistico@madrid.es`
- `dgaciudadania@madrid.es`
- `dgactivculturales@madrid.es`
- `dgalcaldia@madrid.es`
- `dgarquitectura@madrid.es`
- `dgazv@madrid.es`
- `dgcirculacion@madrid.es`
- `dgcocg@madrid.es`
- `dgcomercio@madrid.es`
- `dgconservacionvias@madrid.es`
- `dgcostesgestpersonal@madrid.es`
- `dgdelespaciopublico@madrid.es`
- `dgdeporte@madrid.es`
- `dgedificacion@madrid.es`
- `dgejv@madrid.es`
- `dgemprendimiento@madrid.es`
- `dgfuncionpublica@madrid.es`
- `dggurbanistica@madrid.es`
- `dgie@madrid.es`
- `dgigualdad@madrid.es`
- `dginclusionsocial@madrid.es`
- `dgmayores@madrid.es`
- `dgorgregjuridico@madrid.es`
- `dgpartciudadana@madrid.es`
- `dgpatrimonio@madrid.es`
- `dgplaneamiento@madrid.es`
- `dgplanestrategico@madrid.es`
- `dgplanificacion@madrid.es`
- `dgplaniymovi@madrid.es`
- `dgpoliticafinanciera@madrid.es`
- `dgpresupuestos@madrid.es`
- `dgseguridad@madrid.es`
- `dgslimpiezayresiduos@madrid.es`
- `dgsostenibilidadyca@madrid.es`
- `dgssservcoordjcoadva@madrid.es`
- `dgtransparenciayc@madrid.es`
- `dgvivienda@madrid.es`
- `dulcechacon6@madrid.es`
- `elenaarnedo3@madrid.es`
- `elenaarnedo6@madrid.es`
- `gabinetealcaldia@madrid.es`
- `geoportal@madrid.es`
- `idmsanfermin@madrid.es`
- `javier@madrid.es`
- `jose@madrid.es`
- `luciassaornil1@madrid.es`
- `lucreciaperez1@madrid.es`
- `mariatelo1@madrid.es`
- `ntestimonios@madrid.es`
- `oficinadigital@madrid.es`
- `oficinaverde@madrid.es`
- `oficprotecciondatos@madrid.es`
- `paisajeypatrimonio@madrid.es`
- `paula@madrid.es`
- `proambiental@madrid.es`
- `rehabilitacion@madrid.es`
- `saltaempleo@madrid.es`
- `samur@madrid.es`
- `sganalisisurbano@madrid.es`
- `sgtransfurbana@madrid.es`

## Ficheros de datos

- CSV `datos/directorio_carabanchel.csv`: 98 filas, 97 con LinkedIn

## Idiomas de documentación

- es: `README.md`
- en: `README.en.md`
- eu: `README.eu.md`
- ast: `README.ast.md`

## Búsqueda por correo / LinkedIn

```bash
python3 buscar_contactos.py --email texto
python3 buscar_contactos.py --linkedin empresa
python3 buscar_contactos.py --con-email
python3 buscar_contactos.py --con-linkedin
```


Nota: `email_verificacion` = `ok_mx` (sintaxis + MX), `sintaxis_ok_sin_mx`, `sintaxis_invalida` o `sin_correo_publicado`. La titularidad de los correos importados desde enviados.json se infiere del localpart/dominio y debe confirmarse en la fuente oficial. No se han añadido perfiles personales de LinkedIn sin verificación concluyente.
