#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
Genera la presentación de Estadística de AetherNet a partir de los CSV que
produce `analisis_descriptivo.R`.

Uso (desde la raíz del repositorio):

    python3 estadistica/presentacion/generar_presentacion.py

Salida:
    estadistica/presentacion_estadistica_v8.pptx

Los números NO se escriben a mano: se leen de
    estadistica/resultados/resumen_estadistico.csv
    estadistica/resultados/percentiles_cuantiles.csv
y de la captura stats/data/ema-real-531.csv (solo para el gráfico de portada).
"""

from __future__ import annotations

import csv
import re
from decimal import Decimal, ROUND_HALF_UP
from pathlib import Path

from lxml import etree
from pptx import Presentation
from pptx.dml.color import RGBColor
from pptx.enum.shapes import MSO_SHAPE
from pptx.enum.text import MSO_ANCHOR, MSO_AUTO_SIZE, PP_ALIGN
from pptx.oxml.ns import qn
from pptx.util import Emu, Inches, Pt

# --------------------------------------------------------------------------
# Rutas
# --------------------------------------------------------------------------
HERE = Path(__file__).resolve()
ROOT = HERE.parents[2]
RESULTADOS = ROOT / "estadistica" / "resultados"
SALIDA = ROOT / "estadistica" / "presentacion_estadistica_v8.pptx"

# --------------------------------------------------------------------------
# Sistema de diseño
# --------------------------------------------------------------------------
INK = RGBColor(0x12, 0x21, 0x1D)       # verde casi negro
INK_SOFT = RGBColor(0x1D, 0x2E, 0x28)
INK_MUTE = RGBColor(0xA6, 0xB4, 0xAC)  # texto sobre fondo oscuro
PAPER = RGBColor(0xF7, 0xF3, 0xEA)     # fondo cálido
CARD = RGBColor(0xFF, 0xFD, 0xF8)      # tarjetas
SAND = RGBColor(0xE9, 0xE0, 0xCD)
LINE = RGBColor(0xD8, 0xCE, 0xB9)
MUTED = RGBColor(0x6B, 0x77, 0x6E)
SAGE = RGBColor(0x7C, 0xA1, 0x8D)
SAGE_DARK = RGBColor(0x46, 0x63, 0x53)
TERRA = RGBColor(0xC2, 0x66, 0x3A)
TERRA_SOFT = RGBColor(0xE9, 0xC9, 0xB3)

SANS = "DejaVu Sans"
SERIF = "DejaVu Serif"
MONO = "DejaVu Sans Mono"

SW, SH = 13.3333, 7.5
ML, MR = 0.85, 0.85
CW = SW - ML - MR

# --------------------------------------------------------------------------
# Datos
# --------------------------------------------------------------------------


def read_csv(name: str) -> list[dict[str, str]]:
    with open(RESULTADOS / name, encoding="utf-8-sig", newline="") as fh:
        return list(csv.DictReader(fh))


SUMMARY = read_csv("resumen_estadistico.csv")
PERCENTILES = read_csv("percentiles_cuantiles.csv")


def _normalizar_rangos(filas):
    """Garantiza `rango` (punto medio) y `amplitud` aunque el CSV sea antiguo.

    En el esquema anterior `rango` guardaba máx − mín. Para no confundir las dos
    definiciones, cuando falta `amplitud` se recalculan ambas desde mínimo/máximo.
    """
    for fila in filas:
        minimo, maximo = float(fila["minimo"]), float(fila["maximo"])
        if not fila.get("amplitud"):
            fila["rango"] = repr((minimo + maximo) / 2)
            fila["amplitud"] = repr(maximo - minimo)
    return filas


_normalizar_rangos(SUMMARY)


def row(dataset: str, variable: str) -> dict[str, float]:
    for r in SUMMARY:
        if r["dataset"] == dataset and r["variable"] == variable:
            return r
    raise KeyError(f"{dataset}/{variable}")


def fnum(value: float, decimals: int = 2) -> str:
    """Formato español: 1.163,38 (redondeo half-up, como se espera en una tabla)."""
    quant = Decimal(1).scaleb(-decimals)
    number = Decimal(repr(float(value))).quantize(quant, rounding=ROUND_HALF_UP)
    text = f"{number:,.{decimals}f}"
    return text.replace(",", "\x00").replace(".", ",").replace("\x00", ".")


def pct(value: float, decimals: int = 2) -> str:
    return fnum(value, decimals) + " %"


EMA_RAW = row("ema-real-531", "raw")
EMA_EMA = row("ema-real-531", "ema")
US = {k: row(f"water-level_turbidity-{k}", "us_value") for k in ("high", "medium", "low")}
GESTURE = row("gesture_dataset", "distancia_cm")

OBSERVACIONES = 10500 * 3 + 4959 + 531  # 36.990 lecturas válidas
VARIABLES = len(SUMMARY)

# --------------------------------------------------------------------------
# Guion del expositor: se lee de estadistica/guion_telepronter.md para que
# las notas del .pptx y el telepronter no se desincronicen nunca.
# --------------------------------------------------------------------------

GUION_PATH = ROOT / "estadistica" / "guion_telepronter.md"
_RANGO = re.compile(r"\d{1,2}:\d{2}\s*[–-]\s*\d{1,2}:\d{2}")
_SECCION = re.compile(r"^##\s+(\d{2})\s+·\s+(.+?)\s*$", re.MULTILINE)


def cargar_guion(path=GUION_PATH):
    """Convierte el guion de telepronter en notas por diapositiva."""
    texto = path.read_text(encoding="utf-8")
    cabeceras = list(_SECCION.finditer(texto))
    guion = {}
    for i, cabecera in enumerate(cabeceras):
        numero = int(cabecera.group(1))
        titulo = cabecera.group(2)
        siguiente = cabeceras[i + 1].start() if i + 1 < len(cabeceras) else len(texto)
        lineas = [l.strip() for l in texto[cabecera.end():siguiente].splitlines()]
        if "---" in lineas:                      # corta antes de los anexos
            lineas = lineas[:lineas.index("---")]

        cue, hablado = "", []
        for linea in lineas:
            if not linea:
                if hablado and hablado[-1] != "":
                    hablado.append("")
                continue
            if linea.startswith("**Cue:**"):
                cue = linea[len("**Cue:**"):].strip()
            elif linea.startswith("**Cifras:**"):
                continue
            else:
                hablado.append(linea)
        while hablado and hablado[-1] == "":
            hablado.pop()

        rango = _RANGO.search(titulo)
        etiqueta = rango.group(0).replace(" – ", "–") if rango else ""
        if "OPCIONAL" in titulo.upper():
            etiqueta = f"{etiqueta} · OPCIONAL"
        prefijo = f"{etiqueta} · Cue: {cue}" if cue else etiqueta
        guion[numero] = prefijo + "\n\n" + "\n".join(hablado)

    faltantes = [n for n in range(1, 16) if n not in guion]
    if faltantes:
        raise ValueError(
            f"El guion no cubre las diapositivas {faltantes}. "
            f"Revisa los encabezados '## NN · …' de {path.name}."
        )
    return guion


GUION = cargar_guion()

# --------------------------------------------------------------------------
# Utilidades de dibujo
# --------------------------------------------------------------------------


def blank(prs: Presentation):
    return prs.slides.add_slide(prs.slide_layouts[6])


def strip_style(shape):
    """Quita p:style para que LibreOffice/PowerPoint no apliquen sombra ni relleno del tema."""
    element = shape._element
    style = element.find(qn("p:style"))
    if style is not None:
        element.remove(style)


def rect(slide, x, y, w, h, fill=None, line=None, line_w=0.75, shape=MSO_SHAPE.RECTANGLE, radius=None):
    shp = slide.shapes.add_shape(shape, Inches(x), Inches(y), Inches(w), Inches(h))
    strip_style(shp)
    shp.shadow.inherit = False
    if fill is None:
        shp.fill.background()
    else:
        shp.fill.solid()
        shp.fill.fore_color.rgb = fill
    if line is None:
        shp.line.fill.background()
    else:
        shp.line.color.rgb = line
        shp.line.width = Pt(line_w)
    if radius is not None and shape == MSO_SHAPE.ROUNDED_RECTANGLE:
        shp.adjustments[0] = radius
    tf = shp.text_frame
    tf.text = ""
    return shp


def rule(slide, x, y, w, color=LINE, thickness=0.012):
    return rect(slide, x, y, w, thickness, fill=color)


def circle(slide, cx, cy, diameter, fill):
    return rect(slide, cx - diameter / 2, cy - diameter / 2, diameter, diameter,
                fill=fill, shape=MSO_SHAPE.OVAL)


def txt(slide, text, x, y, w, h, size=12, color=INK, bold=False, italic=False,
        font=SANS, align=PP_ALIGN.LEFT, anchor=MSO_ANCHOR.TOP, line=None,
        spacing=None, space_after=0):
    box = slide.shapes.add_textbox(Inches(x), Inches(y), Inches(w), Inches(h))
    strip_style(box)
    tf = box.text_frame
    tf.word_wrap = True
    tf.auto_size = MSO_AUTO_SIZE.NONE
    tf.margin_left = tf.margin_right = tf.margin_top = tf.margin_bottom = 0
    tf.vertical_anchor = anchor
    lines = str(text).split("\n")
    for index, content in enumerate(lines):
        p = tf.paragraphs[0] if index == 0 else tf.add_paragraph()
        p.alignment = align
        if line is not None:
            p.line_spacing = line
        p.space_after = Pt(space_after)
        p.space_before = Pt(0)
        run = p.add_run()
        run.text = content
        f = run.font
        f.name = font
        f.size = Pt(size)
        f.bold = bold
        f.italic = italic
        f.color.rgb = color
        if spacing is not None:
            run.font._rPr.set("spc", str(int(spacing * 100)))
    return box


def notes(slide, text):
    slide.notes_slide.notes_text_frame.text = text


def bg(slide, color):
    fill = slide.background.fill
    fill.solid()
    fill.fore_color.rgb = color


# --------------------------------------------------------------------------
# Piezas recurrentes
# --------------------------------------------------------------------------


def eyebrow(slide, text, y=0.50, color=TERRA, x=ML):
    txt(slide, text.upper(), x, y, CW, 0.24, size=9, bold=True, color=color, spacing=1.6)


def page_chrome(slide, number, total=15, section="ESTADÍSTICA APLICADA"):
    rule(slide, ML, 6.62, CW, LINE, 0.01)
    txt(slide, f"AETHERNET IoT   ·   {section}", ML, 6.72, 8.0, 0.24, size=8, color=MUTED, spacing=1.0)
    txt(slide, f"{number:02d} / {total}", SW - MR - 1.6, 6.72, 1.6, 0.24, size=8,
        color=MUTED, align=PP_ALIGN.RIGHT, spacing=1.0)


def content_slide(prs, section, title, number, subtitle=None, total=15):
    slide = blank(prs)
    bg(slide, PAPER)
    eyebrow(slide, section)
    txt(slide, title, ML, 0.80, CW, 0.66, size=29, bold=True, font=SERIF, color=INK, line=1.0)
    if subtitle:
        txt(slide, subtitle, ML, 1.46, CW, 0.28, size=11, color=MUTED)
    rule(slide, ML, 1.82 if subtitle else 1.60, 0.95, TERRA, 0.035)
    page_chrome(slide, number, total)
    return slide


def divider(prs, number, kicker, title, description, active, page, note, total=15):
    slide = blank(prs)
    bg(slide, INK)
    txt(slide, f"{number}", 8.55, 2.05, 4.2, 2.4, size=150, bold=True, font=SERIF,
        color=RGBColor(0x22, 0x35, 0x2D), align=PP_ALIGN.RIGHT)
    eyebrow(slide, f"Sección {number}", y=2.22, color=TERRA)
    txt(slide, title, ML, 2.60, 7.4, 1.0, size=46, bold=True, font=SERIF, color=PAPER, line=1.0)
    rule(slide, ML, 3.86, 0.95, TERRA, 0.04)
    txt(slide, description, ML, 4.16, 7.55, 0.9, size=13.5, color=INK_MUTE, line=1.45)
    for i in range(4):
        circle(slide, ML + 0.035 + i * 0.20, 6.34, 0.07,
               TERRA if i == active else RGBColor(0x33, 0x47, 0x3D))
    txt(slide, kicker, ML, 6.62, 8.0, 0.24, size=8, color=INK_MUTE, spacing=1.4)
    txt(slide, f"{page:02d} / {total:02d}", SW - MR - 0.9, 6.58, 0.9, 0.3, size=10,
        color=INK_MUTE, align=PP_ALIGN.RIGHT)
    notes(slide, note)
    return slide


# --------------------------------------------------------------------------
# Tablas
# --------------------------------------------------------------------------


def _line_el(tag, color, pts):
    ln = etree.Element(qn(tag))
    ln.set("w", str(int(pts * 12700)))
    ln.set("cap", "flat")
    ln.set("cmpd", "sng")
    ln.set("algn", "ctr")
    if color is None:
        etree.SubElement(ln, qn("a:noFill"))
    else:
        fill = etree.SubElement(ln, qn("a:solidFill"))
        clr = etree.SubElement(fill, qn("a:srgbClr"))
        clr.set("val", "%02X%02X%02X" % (color[0], color[1], color[2]))
    dash = etree.SubElement(ln, qn("a:prstDash"))
    dash.set("val", "solid")
    return ln


def cell_borders(cell, top=None, bottom=None, left=None, right=None, pts=0.75):
    tcPr = cell._tc.get_or_add_tcPr()
    for tag in ("a:lnL", "a:lnR", "a:lnT", "a:lnB"):
        for el in tcPr.findall(qn(tag)):
            tcPr.remove(el)
    specs = [
        ("a:lnL", left),
        ("a:lnR", right),
        ("a:lnT", top),
        ("a:lnB", bottom),
    ]
    for index, (tag, color) in enumerate(specs):
        tcPr.insert(index, _line_el(tag, color, pts if color else 0.5))


def table(slide, x, y, w, data, col_w, row_h=0.44, aligns=None,
          size=11.5, header_size=9, first_col_bold=False, highlight_col=None):
    rows, cols = len(data), len(data[0])
    frame = slide.shapes.add_table(rows, cols, Inches(x), Inches(y), Inches(w), Inches(row_h * rows))
    tbl = frame.table
    # sin estilo de tema: controlamos todo desde aquí
    for attr in ("firstRow", "bandRow", "firstCol", "lastRow", "lastCol"):
        tbl._tbl.tblPr.set(attr, "0")
    for el in tbl._tbl.tblPr.findall(qn("a:tableStyleId")):
        tbl._tbl.tblPr.remove(el)

    for i, width in enumerate(col_w):
        tbl.columns[i].width = Inches(width)
    for i in range(rows):
        tbl.rows[i].height = Inches(row_h)

    if aligns is None:
        aligns = [PP_ALIGN.LEFT] + [PP_ALIGN.RIGHT] * (cols - 1)

    for r, values in enumerate(data):
        for c, value in enumerate(values):
            cell = tbl.cell(r, c)
            cell.margin_left = Inches(0.14)
            cell.margin_right = Inches(0.14)
            cell.margin_top = Inches(0.01)
            cell.margin_bottom = Inches(0.01)
            cell.vertical_anchor = MSO_ANCHOR.MIDDLE
            cell.fill.solid()
            if r == 0:
                cell.fill.fore_color.rgb = INK
                color, bold, fsize, fname = PAPER, True, header_size, SANS
            else:
                cell.fill.fore_color.rgb = CARD if r % 2 == 1 else RGBColor(0xF2, 0xEC, 0xDE)
                color = INK
                bold = first_col_bold and c == 0
                fsize = size
                fname = SANS
            tf = cell.text_frame
            tf.word_wrap = False
            p = tf.paragraphs[0]
            p.alignment = aligns[c]
            run = p.add_run()
            run.text = str(value)
            f = run.font
            f.name = fname
            f.size = Pt(fsize)
            f.bold = bold
            f.color.rgb = color
            if r == 0:
                run.font._rPr.set("spc", "80")
            cell_borders(cell, bottom=None if r == 0 else LINE,
                         top=None if r > 0 else None, pts=0.6)
    # quitar cualquier relleno de cabecera sobrante en bordes
    return frame


# --------------------------------------------------------------------------
# Diapositivas
# --------------------------------------------------------------------------


def slide_cover(prs):
    s = blank(prs)
    bg(s, INK)

    eyebrow(s, "Proyecto integrador · UTP · Sprint 4", y=0.62, color=TERRA)

    txt(s, "AetherNet IoT", ML, 1.42, 8.4, 0.90, size=48, bold=True, font=SERIF, color=PAPER, line=1.0)
    txt(s, "y Rover Autónomo", ML, 2.04, 8.4, 0.90, size=48, bold=True, font=SERIF, color=PAPER, line=1.0)

    rule(s, ML, 3.14, 1.35, TERRA, 0.05)

    txt(s, "Estadística aplicada: del dato del sensor\na la decisión",
        ML, 3.42, 6.9, 1.05, size=19, color=INK_MUTE, line=1.40)

    # métricas de pie
    metrics = [("5", "datasets"), (fnum(OBSERVACIONES, 0), "observaciones"), (f"{VARIABLES}", "variables")]
    x = ML
    for value, label in metrics:
        txt(s, value, x, 5.72, 1.9, 0.46, size=24, bold=True, font=SERIF, color=PAPER, line=1.0)
        txt(s, label, x, 6.18, 1.9, 0.24, size=8.5, color=INK_MUTE, spacing=1.2)
        x += 2.15
    rule(s, ML, 6.78, 6.35, RGBColor(0x33, 0x47, 0x3D), 0.012)
    txt(s, "RStudio  ·  R 4.3.3  ·  R base", ML, 6.90, 6.35, 0.26, size=8.5, color=INK_MUTE, spacing=0.8)

    # "skyline" de telemetría real (531 lecturas del HC-SR04)
    values = []
    with open(ROOT / "stats" / "data" / "ema-real-531.csv", encoding="utf-8-sig") as fh:
        for r in csv.DictReader(fh):
            values.append(float(r["raw"]))
    step = max(1, len(values) // 46)
    sample = values[::step][:46]

    base_y, max_h = 6.06, 2.55
    left, right = 7.62, 12.48
    pitch = (right - left) / len(sample)
    vmin, vmax = min(sample), max(sample)
    p90 = sorted(sample)[int(len(sample) * 0.90)]
    for i, v in enumerate(sample):
        h = 0.18 + (v - vmin) / (vmax - vmin) * max_h
        color = TERRA if v >= p90 else (SAGE_DARK if v >= 11 else RGBColor(0x30, 0x48, 0x3C))
        rect(s, left + i * pitch, base_y - h, pitch * 0.52, h, fill=color)

    rule(s, left, base_y, right - left, RGBColor(0x4A, 0x60, 0x54), 0.012)
    txt(s, "ema-real-531.csv  ·  531 lecturas del HC-SR04",
        left, 6.18, right - left, 0.24, size=8, color=INK_MUTE, align=PP_ALIGN.LEFT, spacing=0.6)
    txt(s, "cada barra es una lectura cruda", left, 6.40, right - left, 0.24,
        size=8, color=RGBColor(0x6E, 0x82, 0x76), italic=True)

    notes(s, GUION[1])


def slide_agenda(prs):
    s = content_slide(prs, "Ruta de la presentación", "Cuatro pasos, un solo hilo", 2,
                      subtitle="Del archivo CSV a una lectura crítica de los números.")
    items = [
        ("01", "Los datos", "Cinco archivos y tres contextos: turbidez, gestos y una captura real del sensor."),
        ("02", "El cálculo", "Tendencia central, rango y dispersión: la fórmula y lo que mide cada una."),
        ("03", "Los resultados", "Qué dicen los números de cada dataset y dónde están los valores atípicos."),
        ("04", "La lectura", "Cómo interpretar la variación y qué falta para llevarla al prototipo."),
    ]
    y = 2.02
    for num, title, desc in items:
        txt(s, num, ML, y + 0.06, 0.7, 0.38, size=13, bold=True, font=SERIF, color=TERRA)
        txt(s, title, ML + 0.72, y, 3.4, 0.36, size=16.5, bold=True, font=SERIF, color=INK)
        txt(s, desc, ML + 4.30, y + 0.04, 4.55, 0.62, size=11, color=MUTED, line=1.35)
        y += 1.06
        if num != "04":
            rule(s, ML, y - 0.16, 8.85, LINE, 0.01)

    # panel de trazabilidad
    panel_x, panel_w = 9.85, 2.63
    rect(s, panel_x, 2.02, panel_w, 3.82, fill=CARD, line=LINE, line_w=0.75,
         shape=MSO_SHAPE.ROUNDED_RECTANGLE, radius=0.04)
    txt(s, "TRAZABILIDAD", panel_x + 0.30, 2.28, panel_w - 0.6, 0.24, size=8, bold=True,
        color=TERRA, spacing=1.4)
    txt(s, "EST-06\nRNF-2.2\nHU-03", panel_x + 0.30, 2.62, panel_w - 0.6, 0.95,
        size=12, bold=True, font=SERIF, color=INK, line=1.55)
    rule(s, panel_x + 0.30, 3.78, 0.7, TERRA, 0.03)
    txt(s, "Análisis descriptivo reproducible con R base, sin paquetes externos.",
        panel_x + 0.30, 3.98, panel_w - 0.6, 1.0, size=10, color=MUTED, line=1.4)
    txt(s, "47 variables\n9 percentiles", panel_x + 0.30, 5.16, panel_w - 0.6, 0.62,
        size=9.5, color=MUTED, line=1.5)

    notes(s, GUION[2])


def slide_data(prs):
    s = content_slide(prs, "01 · Los datos", "Lo que entra al análisis", 4,
                      subtitle="Cinco archivos, tres contextos y un criterio común: solo mediciones.")
    cards = [
        ("3", "Archivos de turbidez",
         ["water-level_turbidity-high", "water-level_turbidity-medium", "water-level_turbidity-low"],
         "10.500 filas cada uno\n31.500 mediciones en total"),
        ("1", "Archivo de gestos",
         ["gesture_dataset"],
         "5.000 filas\n4.959 válidas (valido = 1)"),
        ("1", "Captura del sensor",
         ["ema-real-531"],
         "531 lecturas del HC-SR04\nseries raw y ema"),
    ]
    x = ML
    card_w = 3.72
    for value, title, files, detail in cards:
        rect(s, x, 2.00, card_w, 2.62, fill=CARD, line=LINE, line_w=0.75,
             shape=MSO_SHAPE.ROUNDED_RECTANGLE, radius=0.04)
        txt(s, value, x + 0.30, 2.18, 1.0, 0.72, size=40, bold=True, font=SERIF, color=TERRA, line=1.0)
        txt(s, title, x + 0.30, 2.92, card_w - 0.6, 0.30, size=12, bold=True, color=INK)
        yy = 3.28
        for f in files:
            txt(s, f, x + 0.30, yy, card_w - 0.55, 0.22, size=8, font=MONO, color=SAGE_DARK)
            yy += 0.20
        txt(s, detail, x + 0.30, 4.02, card_w - 0.55, 0.52, size=9.5, color=MUTED, line=1.35)
        x += card_w + 0.24

    # franja de totales
    rule(s, ML, 4.92, CW, LINE, 0.012)
    totals = [(fnum(OBSERVACIONES, 0), "observaciones válidas"),
              (str(VARIABLES), "variables resumidas"),
              ("9", "percentiles por variable")]
    x = ML
    for value, label in totals:
        txt(s, value, x, 5.10, 3.4, 0.50, size=26, bold=True, font=SERIF, color=INK, line=1.0)
        txt(s, label, x, 5.62, 3.4, 0.24, size=9, color=MUTED, spacing=0.6)
        x += 3.9

    txt(s, "Quedan fuera identificadores y marcas de tiempo: no son mediciones. "
           "En gestos solo se consideran las filas marcadas como válidas.",
        ML, 6.10, CW, 0.30, size=10, color=MUTED, italic=True)
    notes(s, GUION[4])


def slide_formulas_center(prs):
    s = content_slide(prs, "02 · El cálculo", "Tres formas de decir «centro»", 6,
                      subtitle="Tendencia central: media, moda y mediana responden preguntas distintas.")
    cards = [
        ("MEDIA", "x̄ = Σxᵢ ÷ n",
         "Punto de equilibrio de los datos.\nUsa todos los valores, por eso un dato extremo la mueve."),
        ("MODA", "Mo = valor de mayor frecuencia",
         "El valor que más se repite.\nEn sensores continuos depende del redondeo y del fondo de escala."),
        ("MEDIANA", "Me = percentil 50",
         "Divide la muestra en dos mitades.\nNo se deja arrastrar por valores extremos."),
    ]
    x = ML
    card_w = 3.72
    for label, formula, desc in cards:
        rect(s, x, 2.00, card_w, 2.55, fill=CARD, line=LINE, line_w=0.75,
             shape=MSO_SHAPE.ROUNDED_RECTANGLE, radius=0.04)
        rule(s, x + 0.30, 2.30, 0.62, TERRA, 0.035)
        txt(s, label, x + 0.30, 2.44, card_w - 0.6, 0.24, size=8.5, bold=True, color=TERRA, spacing=1.6)
        txt(s, formula, x + 0.30, 2.76, card_w - 0.55, 0.62, size=18, font=SERIF, color=INK, line=1.15)
        txt(s, desc, x + 0.30, 3.52, card_w - 0.55, 0.90, size=9.8, color=MUTED, line=1.45)
        x += card_w + 0.24

    # ejemplo con la captura real
    rule(s, ML, 4.90, CW, LINE, 0.012)
    txt(s, "En la captura EMA (531 lecturas)", ML, 5.06, 4.0, 0.24, size=8.5, bold=True,
        color=MUTED, spacing=1.2)
    chips = [("Media", fnum(float(EMA_RAW["media"]), 4)),
             ("Mediana", fnum(float(EMA_RAW["mediana"]), 0)),
             ("Moda", EMA_RAW["moda"])]
    x = ML
    for label, value in chips:
        txt(s, value, x, 5.34, 2.0, 0.50, size=26, bold=True, font=SERIF, color=INK, line=1.0)
        txt(s, label, x, 5.86, 2.0, 0.22, size=9, color=MUTED)
        x += 2.55
    txt(s, "La media y la mediana están a 1,86 unidades; la moda cae en 9 porque el sensor "
           "repite ese valor. Ninguna medida manda sola.",
        ML + 7.35, 5.32, CW - 7.35, 0.85, size=10, color=MUTED, line=1.45, italic=True)

    notes(s, GUION[6])


def slide_formulas_dispersion(prs):
    s = content_slide(prs, "02 · El cálculo", "Dónde está el centro y cuánto se separan", 7,
                      subtitle="Rango para el punto medio; varianza, desviación y CV para la dispersión.")
    cards = [
        ("RANGO", "R = (x mín + x máx) ÷ 2",
         "Punto medio de los dos extremos.\nSolo mira el mínimo y el máximo."),
        ("VARIANZA", "s² = Σ(xᵢ − x̄)² ÷ (n−1)",
         "Dispersión promedio al cuadrado.\nQueda en unidades cuadradas."),
        ("DESV. ESTÁNDAR", "s = √s²",
         "Vuelve a las unidades originales.\nEs la referencia habitual."),
        ("COEF. VARIACIÓN", "CV = s ÷ |x̄| × 100",
         "Dispersión relativa en %.\nPermite comparar escalas distintas."),
    ]
    x = ML
    card_w = 2.83
    examples = [fnum(float(US["high"]["rango"]), 2), fnum(float(US["high"]["varianza_muestral"])),
                fnum(float(US["high"]["desviacion_estandar_muestral"])),
                pct(float(US["high"]["coeficiente_variacion_pct"]))]
    for (label, formula, desc), example in zip(cards, examples):
        rect(s, x, 2.00, card_w, 2.72, fill=CARD, line=LINE, line_w=0.75,
             shape=MSO_SHAPE.ROUNDED_RECTANGLE, radius=0.04)
        rule(s, x + 0.26, 2.28, 0.55, TERRA, 0.03)
        txt(s, label, x + 0.26, 2.42, card_w - 0.5, 0.22, size=7.5, bold=True, color=TERRA, spacing=1.3)
        txt(s, formula, x + 0.26, 2.72, card_w - 0.48, 0.70, size=13.5, font=SERIF, color=INK, line=1.3)
        txt(s, desc, x + 0.26, 3.44, card_w - 0.48, 0.72, size=9.3, color=MUTED, line=1.42)
        rule(s, x + 0.26, 4.20, card_w - 0.52, LINE, 0.008)
        txt(s, "us_value · turbidez alta", x + 0.26, 4.28, card_w - 0.48, 0.20, size=6.8,
            color=MUTED, spacing=0.6)
        txt(s, example, x + 0.26, 4.44, card_w - 0.48, 0.24, size=10.5, bold=True, font=SERIF, color=INK)
        x += card_w + 0.18

    txt(s, "n − 1 es la corrección de Bessel: trabajamos con muestras, no con la población "
           "completa. El CV no está definido cuando la media es cero. La amplitud total "
           "(x máx − x mín) se reporta aparte, en la diapositiva 10.",
        ML, 5.08, 9.2, 0.80, size=9.5, color=MUTED, line=1.45, italic=True)

    # referencia rápida del CV
    rect(s, 10.42, 4.96, 2.06, 1.30, fill=RGBColor(0xEC, 0xE5, 0xD4), line=None,
         shape=MSO_SHAPE.ROUNDED_RECTANGLE, radius=0.06)
    txt(s, "CV COMO REFERENCIA", 10.62, 5.08, 1.7, 0.20, size=7, bold=True, color=TERRA, spacing=1.2)
    for i, (value, label) in enumerate([("< 15 %", "baja"), ("15–30 %", "moderada"), ("> 30 %", "alta")]):
        yy = 5.34 + i * 0.28
        txt(s, value, 10.62, yy, 0.85, 0.22, size=8.5, color=INK)
        txt(s, label, 11.50, yy, 0.82, 0.22, size=8.5, color=MUTED)
    notes(s, GUION[7])


def slide_ema(prs):
    s = content_slide(prs, "03 · Los resultados", "La captura del sensor, medida a medida", 8,
                      subtitle="531 lecturas del HC-SR04 · serie cruda y serie filtrada con EMA.")
    data = [
        ["Medida", "raw", "ema"],
        ["Cantidad de lecturas", fnum(float(EMA_RAW["n"]), 0), fnum(float(EMA_EMA["n"]), 0)],
        ["Media", fnum(float(EMA_RAW["media"]), 4), fnum(float(EMA_EMA["media"]), 4)],
        ["Moda", EMA_RAW["moda"], EMA_EMA["moda"]],
        ["Mediana", fnum(float(EMA_RAW["mediana"]), 0), fnum(float(EMA_EMA["mediana"]), 0)],
        ["Mínimo – máximo",
         f"{fnum(float(EMA_RAW['minimo']), 0)} – {fnum(float(EMA_RAW['maximo']), 0)}",
         f"{fnum(float(EMA_EMA['minimo']), 0)} – {fnum(float(EMA_EMA['maximo']), 1)}"],
        ["Rango", fnum(float(EMA_RAW["rango"]), 2), fnum(float(EMA_EMA["rango"]), 2)],
        ["Amplitud", fnum(float(EMA_RAW["amplitud"]), 2), fnum(float(EMA_EMA["amplitud"]), 2)],
        ["Varianza muestral", fnum(float(EMA_RAW["varianza_muestral"]), 2),
         fnum(float(EMA_EMA["varianza_muestral"]), 2)],
        ["Desviación estándar", fnum(float(EMA_RAW["desviacion_estandar_muestral"]), 4),
         fnum(float(EMA_EMA["desviacion_estandar_muestral"]), 4)],
        ["Coeficiente de variación", pct(float(EMA_RAW["coeficiente_variacion_pct"])),
         pct(float(EMA_EMA["coeficiente_variacion_pct"]))],
    ]
    table(s, ML, 1.98, 6.35, data, [2.55, 1.90, 1.90], row_h=0.375, size=10.5, header_size=8.5)

    # tarjetas laterales
    cx, cw = 7.52, 4.95
    for i, (label, value) in enumerate([("raw", EMA_RAW), ("ema", EMA_EMA)]):
        x = cx + i * (2.42 + 0.11)
        rect(s, x, 1.98, 2.42, 1.62, fill=CARD, line=LINE, line_w=0.75,
             shape=MSO_SHAPE.ROUNDED_RECTANGLE, radius=0.05)
        txt(s, "DESVIACIÓN ESTÁNDAR", x + 0.22, 2.14, 2.0, 0.20, size=6.8, bold=True,
            color=TERRA, spacing=1.0)
        txt(s, label.upper(), x + 0.22, 2.36, 2.0, 0.20, size=8, color=MUTED, spacing=1.2)
        txt(s, fnum(float(value["desviacion_estandar_muestral"]), 4), x + 0.22, 2.58, 2.0, 0.52,
            size=23, bold=True, font=SERIF, color=INK, line=1.0)
        txt(s, f"s² = {fnum(float(value['varianza_muestral']), 2)}", x + 0.22, 3.16, 2.0, 0.22,
            size=8.5, color=MUTED)

    rect(s, cx, 3.76, 4.95, 1.05, fill=RGBColor(0xEC, 0xE5, 0xD4), line=None,
         shape=MSO_SHAPE.ROUNDED_RECTANGLE, radius=0.06)
    txt(s, "COEFICIENTE DE VARIACIÓN", cx + 0.24, 3.90, 2.4, 0.20, size=6.8, bold=True,
        color=TERRA, spacing=1.0)
    txt(s, f"{pct(float(EMA_RAW['coeficiente_variacion_pct']))}   →   "
           f"{pct(float(EMA_EMA['coeficiente_variacion_pct']))}",
        cx + 0.24, 4.12, 4.45, 0.30, size=15, bold=True, font=SERIF, color=INK)
    txt(s, "raw  →  ema", cx + 0.24, 4.46, 2.0, 0.18, size=7.5, color=MUTED, spacing=0.8)

    delta = 100 * (float(EMA_EMA["desviacion_estandar_muestral"]) /
                   float(EMA_RAW["desviacion_estandar_muestral"]) - 1)
    txt(s, f"El filtro reduce la desviación apenas {abs(delta):.2f} %: la serie mezcla ruido con "
           "cambios reales de distancia, así que la EMA no puede eliminar toda la variación.",
        cx, 5.02, cw, 0.95, size=10, color=MUTED, line=1.5, italic=True)
    txt(s, "Fuente: resumen_estadistico.csv", cx, 6.06, cw, 0.22, size=8, color=MUTED)

    notes(s, GUION[8])


def slide_center_results(prs):
    s = content_slide(prs, "03 · Los resultados", "Tendencia central, rango y amplitud", 9,
                      subtitle="Mismas medidas, tres niveles de turbidez y un dataset de gestos.")
    data = [
        ["Dataset y variable", "Media", "Moda", "Mediana", "Rango", "Amplitud"],
        ["Turbidez alta · us_value", fnum(float(US["high"]["media"])), fnum(float(US["high"]["moda"])),
         fnum(float(US["high"]["mediana"])), fnum(float(US["high"]["rango"])),
         fnum(float(US["high"]["amplitud"]))],
        ["Turbidez media · us_value", fnum(float(US["medium"]["media"])), fnum(float(US["medium"]["moda"])),
         fnum(float(US["medium"]["mediana"])), fnum(float(US["medium"]["rango"])),
         fnum(float(US["medium"]["amplitud"]))],
        ["Turbidez baja · us_value", fnum(float(US["low"]["media"])), fnum(float(US["low"]["moda"])),
         fnum(float(US["low"]["mediana"])), fnum(float(US["low"]["rango"])),
         fnum(float(US["low"]["amplitud"]))],
        ["Gestos · distancia_cm", fnum(float(GESTURE["media"])), fnum(float(GESTURE["moda"])),
         fnum(float(GESTURE["mediana"])), fnum(float(GESTURE["rango"])),
         fnum(float(GESTURE["amplitud"]))],
    ]
    table(s, ML, 2.00, CW, data, [3.80, 1.50, 1.42, 1.51, 1.45, 1.95], row_h=0.52,
          size=11.5, header_size=8.5)

    # nota destacada
    rect(s, ML, 4.80, CW, 1.30, fill=CARD, line=LINE, line_w=0.75,
         shape=MSO_SHAPE.ROUNDED_RECTANGLE, radius=0.05)
    rule(s, ML, 4.80, 0.05, TERRA, 1.30)
    txt(s, "Lo que muestran los números", ML + 0.30, 4.94, 3.6, 0.24, size=7.5, bold=True,
        color=TERRA, spacing=1.2)
    txt(s, "En us_value la media y la mediana se mantienen cerca (≤ 8 %), pero la moda cae en el "
           "fondo de escala (~50): es un valor que el sensor repite, no el centro de la distribución. "
           "En gestos la media (105,63 cm) supera en un tercio a la mediana (79,29 cm): la "
           "distribución se estira hacia distancias largas.",
        ML + 0.30, 5.18, CW - 0.6, 0.82, size=10.5, color=INK, line=1.5)

    txt(s, "Rango = (x mín + x máx) ÷ 2  ·  Amplitud = x máx − x mín  ·  "
           "La unidad de us_value no aparece especificada en el dataset.",
        ML, 6.20, CW, 0.24, size=8.5, color=MUTED, italic=True)

    notes(s, GUION[9])


def slide_range_plot(prs):
    s = content_slide(prs, "03 · Los resultados", "La amplitud no cuenta toda la historia", 10,
                      subtitle="Cada barra va del mínimo al máximo; el punto es la mediana y la muesca, la media.")
    rows = [
        ("Turbidez alta", "us_value", US["high"], 2.30),
        ("Turbidez media", "us_value", US["medium"], 3.18),
        ("Turbidez baja", "us_value", US["low"], 4.06),
        ("Gestos", "distancia_cm", GESTURE, 4.94),
    ]
    track_x, track_w = 3.45, 8.28
    for label, var, r, y in rows:
        txt(s, label, ML, y - 0.10, 2.35, 0.28, size=11.5, bold=True, color=INK)
        txt(s, var, ML, y + 0.18, 2.35, 0.22, size=8.5, font=MONO, color=MUTED)

        vmin, vmax = float(r["minimo"]), float(r["maximo"])
        med, avg = float(r["mediana"]), float(r["media"])

        def pos(v):
            return track_x + (v - vmin) / (vmax - vmin) * track_w

        rule(s, track_x, y + 0.06, track_w, SAND, 0.10)
        # marcas de los extremos
        rule(s, track_x, y - 0.02, 0.02, SAGE_DARK, 0.22)
        rule(s, track_x + track_w - 0.02, y - 0.02, 0.02, SAGE_DARK, 0.22)

        # media: muesca
        rect(s, pos(avg) - 0.015, y - 0.08, 0.03, 0.30, fill=INK)
        # mediana: punto
        circle(s, pos(med), y + 0.06, 0.17, TERRA)

        txt(s, fnum(vmin, 1), track_x - 0.60, y + 0.22, 1.2, 0.22, size=8, color=MUTED, align=PP_ALIGN.CENTER)
        txt(s, fnum(vmax, 1), track_x + track_w - 0.60, y + 0.22, 1.2, 0.22, size=8,
            color=MUTED, align=PP_ALIGN.CENTER)

        label_x = min(max(pos(med) - 0.55, track_x), track_x + track_w - 1.1)
        txt(s, fnum(med, 2), label_x, y - 0.34, 1.1, 0.24, size=9.5, bold=True, color=TERRA,
            align=PP_ALIGN.CENTER)

    txt(s, "La amplitud es parecida en las tres turbideces (~1.160), pero la mediana de la "
           "turbidez media cae 21 unidades por debajo de las otras dos. En gestos, la mediana "
           "está muy cerca del mínimo: la mayoría de las lecturas se concentra en distancias "
           "cortas. El rango de clase, el punto medio, es el centro exacto de cada barra.",
        ML, 5.86, CW, 0.66, size=9.5, color=MUTED, line=1.45, italic=True)

    notes(s, GUION[10])


def slide_dispersion_results(prs):
    s = content_slide(prs, "03 · Los resultados", "Dispersión: varianza, desviación y CV", 11,
                      subtitle="La varianza cambia de escala con la variable; el CV permite compararlas.")
    data = [
        ["Grupo", "n", "Varianza", "Desv. est.", "CV"],
        ["Turbidez alta", fnum(float(US["high"]["n"]), 0), fnum(float(US["high"]["varianza_muestral"])),
         fnum(float(US["high"]["desviacion_estandar_muestral"])), pct(float(US["high"]["coeficiente_variacion_pct"]))],
        ["Turbidez media", fnum(float(US["medium"]["n"]), 0), fnum(float(US["medium"]["varianza_muestral"])),
         fnum(float(US["medium"]["desviacion_estandar_muestral"])), pct(float(US["medium"]["coeficiente_variacion_pct"]))],
        ["Turbidez baja", fnum(float(US["low"]["n"]), 0), fnum(float(US["low"]["varianza_muestral"])),
         fnum(float(US["low"]["desviacion_estandar_muestral"])), pct(float(US["low"]["coeficiente_variacion_pct"]))],
        ["Gestos", fnum(float(GESTURE["n"]), 0), fnum(float(GESTURE["varianza_muestral"])),
         fnum(float(GESTURE["desviacion_estandar_muestral"])), pct(float(GESTURE["coeficiente_variacion_pct"]))],
    ]
    table(s, ML, 2.00, 6.55, data, [1.55, 0.95, 1.45, 1.28, 1.32], row_h=0.52, size=10.5, header_size=8)
    txt(s, "n = lecturas válidas  ·  varianza y desviación en unidades²  ·  CV en %",
        ML, 4.86, 6.55, 0.24, size=8.5, color=MUTED, italic=True)

    # barras de CV
    bx, track_w = 9.15, 2.55
    txt(s, "COEFICIENTE DE VARIACIÓN", 7.90, 2.02, 4.55, 0.22, size=7.5, bold=True, color=TERRA, spacing=1.2)
    bars = [("Turbidez alta", float(US["high"]["coeficiente_variacion_pct"])),
            ("Turbidez media", float(US["medium"]["coeficiente_variacion_pct"])),
            ("Turbidez baja", float(US["low"]["coeficiente_variacion_pct"])),
            ("Gestos", float(GESTURE["coeficiente_variacion_pct"]))]
    y = 2.42
    for label, value in bars:
        txt(s, label, 7.90, y + 0.02, 1.15, 0.22, size=8.5, color=MUTED)
        rect(s, bx, y, track_w, 0.20, fill=RGBColor(0xEA, 0xE3, 0xD3), line=None,
             shape=MSO_SHAPE.ROUNDED_RECTANGLE, radius=0.45)
        width = track_w * value / 80
        rect(s, bx, y, width, 0.20, fill=TERRA if label == "Gestos" else SAGE_DARK, line=None,
             shape=MSO_SHAPE.ROUNDED_RECTANGLE, radius=0.45)
        txt(s, pct(value), bx + track_w + 0.12, y - 0.01, 0.95, 0.22, size=8, bold=True, color=INK)
        y += 0.62

    rule(s, bx, 4.92, track_w, LINE, 0.012)
    for tick in (0, 40, 80):
        tx = bx + track_w * tick / 80
        rule(s, tx, 4.92, 0.008, SAGE_DARK, 0.06)
        txt(s, str(tick), tx - 0.2, 4.98, 0.4, 0.20, size=7, color=MUTED, align=PP_ALIGN.CENTER)
    txt(s, "%", bx + track_w + 0.12, 4.96, 0.3, 0.20, size=7, color=MUTED)

    rect(s, 7.90, 5.42, 4.57, 0.90, fill=RGBColor(0xEC, 0xE5, 0xD4), line=None,
         shape=MSO_SHAPE.ROUNDED_RECTANGLE, radius=0.07)
    txt(s, "La turbidez media concentra la mayor varianza y el mayor CV de us_value. "
           "Gestos, con otra variable y otra escala, tiene el CV más alto de todos.",
        8.08, 5.56, 4.22, 0.66, size=9, color=INK, line=1.45)

    notes(s, GUION[11])


def slide_findings(prs):
    s = content_slide(prs, "04 · La lectura", "Tres lecturas que importan", 12,
                      subtitle="Lo que las medidas dicen del sensor y de los datos, no solo del cálculo.")
    cards = [
        ("01", "La moda no sirve como centro",
         "En us_value y en distancia_cm la moda cae en valores que el sensor repite (fondo de escala "
         "o saturación), no en el centro de la distribución. Conviene leerla junto a media y mediana.",
         "moda us_value · 49,95 / 50,21 / 49,56"),
        ("02", "Gestos: asimetría marcada",
         "Media de 105,63 cm frente a mediana de 79,29 cm. La mitad de las lecturas válidas está por "
         "debajo de 79 cm y el CV llega a 75,25 %.",
         "n = 4.959 · media 105,63 · mediana 79,29"),
        ("03", "La EMA no elimina la variación",
         "La desviación baja de 6,3678 a 6,3457. La serie mezcla ruido con cambios reales de "
         "distancia: separarlos exige analizar tramos estables.",
         "Δs = −0,0221 · ΔCV = −0,19 pp"),
    ]
    x = ML
    card_w = 3.72
    for num, title, body, stat in cards:
        rect(s, x, 2.00, card_w, 3.02, fill=CARD, line=LINE, line_w=0.75,
             shape=MSO_SHAPE.ROUNDED_RECTANGLE, radius=0.04)
        txt(s, num, x + 0.30, 2.20, 1.0, 0.42, size=15, bold=True, font=SERIF, color=TERRA)
        rule(s, x + 0.30, 2.72, 0.55, LINE, 0.03)
        txt(s, title, x + 0.30, 2.90, card_w - 0.58, 0.62, size=13.5, bold=True, font=SERIF,
            color=INK, line=1.22)
        txt(s, body, x + 0.30, 3.63, card_w - 0.58, 1.02, size=9.6, color=MUTED, line=1.5)
        rule(s, x + 0.30, 4.62, card_w - 0.60, LINE, 0.01)
        txt(s, stat, x + 0.30, 4.72, card_w - 0.58, 0.22, size=7.5, font=MONO, color=SAGE_DARK)
        x += card_w + 0.24

    rule(s, ML, 5.34, CW, LINE, 0.012)
    txt(s, "REGLA PRÁCTICA", ML, 5.50, 2.2, 0.22, size=7.5, bold=True, color=TERRA, spacing=1.2)
    txt(s, "CV < 15 %  →  dispersión baja     ·     15 % – 30 %  →  moderada     ·     "
           "> 30 %  →  alta.     Todos los grupos analizados superan el 50 %.",
        ML, 5.74, CW, 0.30, size=10.5, color=INK)
    txt(s, "La clasificación es orientativa: depende del fenómeno medido y de la precisión del sensor.",
        ML, 6.08, CW, 0.24, size=8.5, color=MUTED, italic=True)

    notes(s, GUION[12])


def slide_percentiles(prs):
    s = content_slide(prs, "Anexo", "Percentiles: dónde se acumulan las lecturas", 13,
                      subtitle="Cada punto es un percentil (P1 a P99); el eje es la distancia en cm.")
    # eje
    axis_x, axis_w = 2.55, 5.55
    x_max = 27.0

    def px(v):
        return axis_x + v / x_max * axis_w

    for tick in (0, 5, 10, 15, 20, 25):
        rule(s, px(tick), 2.10, 0.008, SAGE_DARK, 0.10)
        txt(s, str(tick), px(tick) - 0.25, 2.20, 0.5, 0.22, size=8, color=MUTED, align=PP_ALIGN.CENTER)
    rule(s, axis_x, 2.10, axis_w, LINE, 0.012)

    # guía de la mediana
    rule(s, px(10), 2.62, 0.008, TERRA, 1.72)

    series = [("raw", INK), ("ema", TERRA)]
    for i, (key, color) in enumerate(series):
        y = 3.10 + i * 0.95
        txt(s, key.upper(), ML, y - 0.12, 1.35, 0.26, size=9, bold=True, color=color, spacing=0.8)
        for row_p in PERCENTILES:
            if row_p["dataset"] != "ema-real-531" or row_p["variable"] != key:
                continue
            v = float(row_p["cuantil"])
            circle(s, px(v), y, 0.115, color)

    txt(s, "P50 = 10 cm", px(10) - 0.6, 4.42, 1.2, 0.22, size=7.5, color=TERRA,
        align=PP_ALIGN.CENTER, spacing=0.6)

    txt(s, "Las dos series se superponen: el filtro desplaza los cuantiles 0,5 unidades o menos. "
           "P50 coincide con la mediana y P25/P75 con Q1/Q3.",
        ML, 5.06, 7.75, 0.55, size=9.8, color=MUTED, line=1.45, italic=True)

    txt(s, "531 lecturas · 9 percentiles (P1…P99) · cuantiles type 7 de R",
        ML, 5.92, 7.75, 0.24, size=8.5, color=MUTED, spacing=0.6)

    # tabla lateral
    txt(s, "us_value · cuartiles", 8.85, 2.02, 3.6, 0.24, size=8, bold=True, color=TERRA, spacing=1.2)
    data = [["Turbidez", "Q1", "Q2", "Q3"]]
    for key, label in (("high", "Alta"), ("medium", "Media"), ("low", "Baja")):
        d = {float(p["percentil"]): float(p["cuantil"]) for p in PERCENTILES
             if p["dataset"] == f"water-level_turbidity-{key}" and p["variable"] == "us_value"}
        data.append([label, fnum(d[25.0], 2), fnum(d[50.0], 2), fnum(d[75.0], 2)])
    table(s, 8.85, 2.36, 3.62, data, [1.10, 0.84, 0.84, 0.84], row_h=0.42, size=9.5, header_size=7.5)

    txt(s, "El 50 % central de us_value en turbidez media va de 101,23 a 297,80; en alta y baja, "
           "de ~99 a ~299. El nivel medio no solo baja la mediana: también aplana el centro.",
        8.85, 4.62, 3.62, 1.20, size=9, color=MUTED, line=1.45)

    notes(s, GUION[13])


def slide_rstudio(prs):
    s = content_slide(prs, "Cómo se reproduce", "El análisis vive en RStudio", 14,
                      subtitle="Un script, R base y dos CSV de salida. Sin paquetes externos.")
    steps = [
        ("1", "Abrir el proyecto", "estadistica/estadistica.Rproj"),
        ("2", "Ejecutar el script", "Source sobre analisis_descriptivo.R"),
        ("3", "Leer las salidas", "resultados/resumen_estadistico.csv\ny percentiles_cuantiles.csv"),
    ]
    y = 2.00
    for num, title, detail in steps:
        circle(s, ML + 0.22, y + 0.30, 0.44, TERRA)
        txt(s, num, ML, y + 0.15, 0.44, 0.30, size=12, bold=True, color=PAPER, align=PP_ALIGN.CENTER)
        txt(s, title, ML + 0.72, y + 0.06, 4.2, 0.30, size=13, bold=True, font=SERIF, color=INK)
        txt(s, detail, ML + 0.72, y + 0.38, 4.3, 0.46, size=9, font=MONO, color=MUTED, line=1.35)
        y += 1.12

    # bloque de código
    cx, cy, cw, ch = 6.05, 1.98, 6.43, 2.62
    rect(s, cx, cy, cw, ch, fill=INK, line=None, shape=MSO_SHAPE.ROUNDED_RECTANGLE, radius=0.035)
    for i, color in enumerate((TERRA, SAGE, RGBColor(0x8A, 0x94, 0x6B))):
        circle(s, cx + 0.26 + i * 0.20, cy + 0.24, 0.075, color)
    txt(s, "CONSOLA R", cx + cw - 1.35, cy + 0.17, 1.1, 0.20, size=7, color=RGBColor(0x7B, 0x8C, 0x82),
        align=PP_ALIGN.RIGHT, spacing=1.2)
    code = [
        ("# desde la raíz del repositorio", RGBColor(0x8F, 0xA0, 0x96)),
        ('source("estadistica/analisis_descriptivo.R")', PAPER),
        ("", PAPER),
        ("# resultados/", RGBColor(0x8F, 0xA0, 0x96)),
        ("#   resumen_estadistico.csv", SAGE),
        ("#   percentiles_cuantiles.csv", SAGE),
    ]
    yy = cy + 0.58
    for line_text, color in code:
        txt(s, line_text, cx + 0.32, yy, cw - 0.55, 0.26, size=11, font=MONO, color=color)
        yy += 0.30

    chips = ["R base · sin paquetes", f"{VARIABLES} variables", "2 CSV de salida"]
    x = 6.05
    for chip in chips:
        w = 0.16 * len(chip) * 0.62 + 0.44
        rect(s, x, 4.74, w, 0.40, fill=RGBColor(0xEC, 0xE5, 0xD4), line=None,
             shape=MSO_SHAPE.ROUNDED_RECTANGLE, radius=0.4)
        txt(s, chip, x, 4.82, w, 0.24, size=8, color=INK, align=PP_ALIGN.CENTER)
        x += w + 0.18

    txt(s, "El script se puede volver a ejecutar cada vez que lleguen datos nuevos: las tablas y "
           "esta presentación se regeneran desde los mismos CSV.",
        ML, 5.36, CW, 0.52, size=10, color=MUTED, line=1.45, italic=True)

    notes(s, GUION[14])


def slide_closing(prs):
    s = blank(prs)
    bg(s, INK)

    eyebrow(s, "Cierre", y=1.10, color=TERRA)
    txt(s, "El análisis descriptivo\nya está.", ML, 1.52, 9.6, 1.90, size=46, bold=True,
        font=SERIF, color=PAPER, line=1.08)
    txt(s, "Los cinco datasets quedan resumidos con las mismas medidas y el mismo script. "
           "El siguiente paso es repetir el cálculo con mediciones propias del prototipo y "
           "contrastar los valores crudos con los filtrados.",
        ML, 3.72, 7.4, 1.10, size=13, color=INK_MUTE, line=1.55)

    nexts = [("01", "Medir en el prototipo"), ("02", "Repetir el script"), ("03", "Contrastar raw vs EMA")]
    x = ML
    for num, label in nexts:
        txt(s, num, x, 5.34, 0.6, 0.24, size=8.5, bold=True, color=TERRA, spacing=1.0)
        txt(s, label, x, 5.58, 3.2, 0.30, size=12, color=PAPER)
        x += 3.55

    rule(s, ML, 6.30, 7.85, RGBColor(0x33, 0x47, 0x3D), 0.012)
    txt(s, "Gracias", ML, 6.46, 3.0, 0.40, size=17, bold=True, font=SERIF, color=PAPER)
    txt(s, "AetherNet IoT · Estadística · Sprint 4", SW - MR - 5.0, 6.54, 5.0, 0.26, size=8.5,
        color=INK_MUTE, align=PP_ALIGN.RIGHT, spacing=0.8)

    # skyline de cierre
    values = []
    with open(ROOT / "stats" / "data" / "ema-real-531.csv", encoding="utf-8-sig") as fh:
        for r in csv.DictReader(fh):
            values.append(float(r["raw"]))
    sample = values[::12][:40]
    base_y = 4.55
    left, right = 8.70, 12.48
    pitch = (right - left) / len(sample)
    vmin, vmax = min(sample), max(sample)
    for i, v in enumerate(sample):
        h = 0.12 + (v - vmin) / (vmax - vmin) * 1.45
        rect(s, left + i * pitch, base_y - h, pitch * 0.55, h, fill=RGBColor(0x2C, 0x44, 0x38))
    rule(s, left, base_y, right - left, RGBColor(0x38, 0x4E, 0x42), 0.012)

    notes(s, GUION[15])


# --------------------------------------------------------------------------
# Composición
# --------------------------------------------------------------------------


def build():
    prs = Presentation()
    prs.slide_width = Inches(SW)
    prs.slide_height = Inches(SH)

    slide_cover(prs)                      # 1
    slide_agenda(prs)                     # 2
    divider(prs, "01", "AETHERNET · ESTADÍSTICA", "Los datos",
            "Qué se midió, cuánto se midió y qué columnas entran realmente al análisis.", 0, 3,
            GUION[3])  # 3
    slide_data(prs)                       # 4
    divider(prs, "02", "AETHERNET · ESTADÍSTICA", "El cálculo",
            "Cada medida responde una pregunta distinta sobre el mismo conjunto de datos.", 1, 5,
            GUION[5])  # 5
    slide_formulas_center(prs)            # 6
    slide_formulas_dispersion(prs)        # 7
    slide_ema(prs)                        # 8
    slide_center_results(prs)             # 9
    slide_range_plot(prs)                 # 10
    slide_dispersion_results(prs)         # 11
    slide_findings(prs)                   # 12
    slide_percentiles(prs)                # 13
    slide_rstudio(prs)                    # 14
    slide_closing(prs)                    # 15

    SALIDA.parent.mkdir(parents=True, exist_ok=True)
    prs.save(SALIDA)
    print(f"Presentación generada: {SALIDA}")
    print(f"Diapositivas: {len(prs.slides)}")


if __name__ == "__main__":
    build()
