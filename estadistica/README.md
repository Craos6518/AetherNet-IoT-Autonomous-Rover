# Análisis estadístico en R — Sprint 4

Este proyecto cubre el análisis descriptivo de **EST-06** (RNF-2.2, HU-03) con los cuatro CSV de `stats/Dataset/` y la captura real del filtro EMA `stats/data/ema-real-531.csv`. No requiere paquetes adicionales: usa R base y se puede ejecutar desde RStudio.

## Abrir y ejecutar en RStudio

1. Abre `estadistica/analisis_descriptivo.R` desde RStudio.
2. Pulsa **Source** o ejecuta `source("estadistica/analisis_descriptivo.R")` desde la raíz del repositorio.
3. Revisa los archivos creados en `estadistica/resultados/`.

También se puede ejecutar desde una terminal en la raíz:

```bash
Rscript estadistica/analisis_descriptivo.R
```

## Medidas calculadas

- **Tendencia:** media, moda, mediana y rango. Por convención de clase, el rango es el punto medio de los dos extremos: `(mínimo + máximo) / 2`. El recorrido máximo − mínimo se reporta en su propia columna, `amplitud`, porque el rango no lo mide.
- **Dispersión:** varianza y desviación estándar muestrales (`n - 1`), además del coeficiente de variación como porcentaje (`desviación estándar / |media| × 100`). Si la media es cero, el coeficiente queda vacío porque no está definido.
- **Posición:** percentiles 1, 5, 10, 25, 50, 75, 90, 95 y 99, junto con su cuantil correspondiente. Se usa el método tipo 7 de R (`quantile`, valor predeterminado).

La moda es el valor o los valores con mayor frecuencia observada. Los empates se reportan separados por punto y coma; si todos los valores son únicos, queda vacía porque no existe una moda empírica. Los identificadores y marcas de tiempo no se resumen como mediciones. En `gesture_dataset.csv` solo se consideran filas con `valido = 1`. Para `ema-real-531.csv` se analizan las columnas `raw` y `ema`; `time_s` se conserva como referencia temporal, pero no se incluye como medición.

## Archivos de salida

- `resultados/resumen_estadistico.csv`: una fila por dataset y variable numérica, con las medidas de tendencia, dispersión, rango y amplitud.
- `resultados/percentiles_cuantiles.csv`: una fila por dataset, variable y percentil.

Los archivos de salida se generan al ejecutar el script y no se incluyen como datos de entrada. La fuente de datos y sus licencias están descritas en [`stats/Dataset/README.md`](../stats/Dataset/README.md).

## Presentación de resultados

`presentacion_estadistica_v8.pptx` (y su versión `presentacion_estadistica_v8.pdf`) resume el análisis en 15 diapositivas: datos, fórmulas de tendencia central y dispersión, resultados por dataset, lectura crítica y cómo reproducirlo en RStudio. Incluye notas del expositor en cada diapositiva.

El guion para telepronter está en `estadistica/guion_telepronter.md`: texto hablado línea por línea, tiempos por diapositiva (12:35 en total), versión corta de 11:30, preguntas probables y tabla de cifras para responder sin mirar la pantalla. Las notas del `.pptx` contienen ese mismo guion en formato compacto (cifras en dígitos), con el tiempo y la indicación de escena al inicio de cada diapositiva.

Todos los números de la presentación se leen de `resultados/resumen_estadistico.csv` y `resultados/percentiles_cuantiles.csv`; no están escritos a mano. Para regenerarla, usa el lanzador (crea un entorno virtual propio, así no choca con el bloqueo `externally-managed-environment` de PEP 668):

```bash
./estadistica/presentacion/generar.sh
```

La primera vez crea `estadistica/presentacion/.venv/` e instala `python-pptx`; después solo regenera el `.pptx`. El script resuelve las rutas por sí mismo, así que funciona desde cualquier directorio. Si prefieres hacerlo a mano:

```bash
python3 -m venv .venv
.venv/bin/pip install -r estadistica/presentacion/requirements.txt
.venv/bin/python estadistica/presentacion/generar_presentacion.py
```

El código del generador está en `estadistica/presentacion/generar_presentacion.py` y conserva la paleta y la tipografía del proyecto. Si solo vas a exponer, no hace falta regenerar nada: abre `presentacion_estadistica_v8.pdf`.
