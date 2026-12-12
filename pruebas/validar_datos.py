#!/usr/bin/env python3
"""Valida la integridad del CSV del directorio."""
from __future__ import annotations

import csv
import sys
from pathlib import Path

RAIZ = Path(__file__).resolve().parent.parent
CSV = RAIZ / "datos" / "directorio_carabanchel.csv"
CABECERAS = [
    "id", "tipo", "nombre", "persona", "cargo", "unidad", "distrito", "direccion",
    "codigo_postal", "localidad", "telefono", "email", "horario", "web", "fuente",
    "actualizado", "notas",
]
TIPOS = {"sede", "oficina", "servicio", "persona"}


def fallar(mensaje: str) -> None:
    print(f"FALLO: {mensaje}", file=sys.stderr)
    raise SystemExit(1)


def main() -> int:
    if not CSV.is_file():
        fallar(f"no existe {CSV}")

    with CSV.open(encoding="utf-8", newline="") as f:
        lector = csv.DictReader(f, delimiter=";")
        if lector.fieldnames != CABECERAS:
            fallar(f"cabeceras inesperadas: {lector.fieldnames}")
        filas = list(lector)

    if len(filas) < 20:
        fallar(f"se esperaban al menos 20 fichas y hay {len(filas)}")

    ids: set[str] = set()
    for numero, fila in enumerate(filas, start=2):
        ident = fila["id"].strip()
        if not ident:
            fallar(f"fila {numero}: id vacío")
        if ident in ids:
            fallar(f"fila {numero}: id duplicado {ident}")
        ids.add(ident)
        if fila["tipo"] not in TIPOS:
            fallar(f"fila {numero}: tipo no válido {fila['tipo']!r}")
        if not fila["nombre"].strip():
            fallar(f"fila {numero}: nombre vacío")
        if fila["distrito"] != "Carabanchel":
            fallar(f"fila {numero}: distrito inesperado {fila['distrito']!r}")
        if not (fila["telefono"].strip() or fila["email"].strip()):
            fallar(f"fila {numero}: sin teléfono ni email")
        if not fila["fuente"].strip():
            fallar(f"fila {numero}: sin fuente")
        if fila["actualizado"] != "2026-12-11":
            fallar(f"fila {numero}: fecha inesperada {fila['actualizado']!r}")
        if fila["tipo"] == "persona" and not (fila["persona"].strip() and fila["cargo"].strip()):
            fallar(f"fila {numero}: persona sin nombre o cargo")

    print(f"Datos válidos: {len(filas)} fichas, {len(ids)} IDs únicos.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
