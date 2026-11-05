# Guion de telepronter — Estadística · Sprint 4

**Duración:** 12:35 a ritmo pausado.
**Versión corta (≈11:30):** omite las diapositivas **3, 5 y 13**.

**Cómo leerlo**
- Cada línea es una respiración: haz una pausa breve al final.
- Lo que va entre corchetes es indicación de escena, no se lee.
- Las cifras se leen tal cual: `11,86` → «once coma ochenta y seis»; `36.990` → «treinta y seis mil novecientos noventa».

---

## 01 · Portada · 0:00 – 0:40

**Cue:** pantalla en la portada; espera silencio.

Buenos días.

Somos el equipo de AetherNet IoT
y Rover Autónomo.

Hoy presentamos el área de Estadística,
del Sprint 4.

[señala el gráfico de la derecha]
Esas barras no son decoración.

Son las 531 lecturas reales
del sensor ultrasónico.

Cada barra es una lectura;
las naranjas son el 10 % más alto.

Todo sale de cinco datasets
y de un solo script de R.

**Cifras:** 5 datasets · 36.990 observaciones · 47 variables.

---

## 02 · Ruta · 0:40 – 1:25

**Cue:** avanza; señala cada número con la mano.

El recorrido tiene cuatro pasos.

Primero, los datos:
qué medimos y cuánto.

Segundo, el cálculo:
las fórmulas de tendencia central
y de dispersión.

Tercero, los resultados
sobre los cinco archivos.

Y cuarto, la lectura:
qué significan esos números
y qué falta para llevarlos al prototipo.

Todo responde al EST-06,
al RNF 2.2 y a la HU-03.

---

## 03 · Separador: Los datos · 1:25 – 1:33

**Cue:** transición rápida, sin detenerte.

Empecemos por los datos.

---

## 04 · Lo que entra al análisis · 1:33 – 2:35

**Cue:** señala las tres tarjetas; luego, la franja inferior.

Cinco archivos, tres contextos.

Tres de turbidez, con 10.500 filas cada uno:
alta, media y baja.
En total, 31.500 mediciones.

Uno de gestos, con 5.000 filas,
de las cuales 4.959 son válidas.

Y una captura real del sensor:
531 lecturas, crudas y filtradas.

Sumando: 36.990 observaciones
y 47 variables.

Un criterio común:
dejo fuera identificadores y tiempos,
porque no son mediciones.

---

## 05 · Separador: El cálculo · 2:35 – 2:43

**Cue:** pausa corta; cambia el tono, ahora toca método.

Con los datos claros, pasemos al cálculo.

---

## 06 · Tendencia central · 2:43 – 3:50

**Cue:** recorre las tres tarjetas de izquierda a derecha.

Primero, el centro.
Tres medidas, tres preguntas distintas.

La media es el punto de equilibrio:
sumo todo y divido entre la cantidad.

La moda es el valor que más se repite.

La mediana es el percentil 50:
parte la muestra en dos mitades.

[señala la franja de abajo]
En la captura, la media es 11,86;
la mediana es 10 y la moda es 9.

Media y mediana están a menos de 2 unidades.

La moda se queda en 9
porque el sensor repite ese valor.

Ninguna de las tres manda sola.

---

## 07 · Dispersión · 3:50 – 5:05

**Cue:** la diapositiva más técnica; baja el ritmo.

Cuatro medidas, y una aclaración.

El rango, con la fórmula de clase,
es el punto medio de los extremos:
mínimo más máximo, dividido entre dos.
Solo usa dos valores.

La amplitud total es otra cosa:
máximo menos mínimo.
La reporto aparte,
porque el rango de clase no la mide.

La varianza muestral promedia
las distancias al cuadrado
y divide entre n menos uno.

Ese menos uno es la corrección de Bessel:
trabajamos con muestras,
no con la población completa.

La desviación estándar es su raíz
y vuelve a las unidades originales.

El coeficiente de variación
es la desviación sobre la media,
en porcentaje.

Ese es el que me deja comparar
variables con escalas distintas.

Si la media es cero,
el coeficiente no está definido;
por eso a veces queda vacío.

---

## 08 · Captura del sensor · 5:05 – 6:25

**Cue:** diapositiva clave; habla despacio y señala las dos columnas.

Esta es la tabla central del análisis.

Las mismas diez medidas,
sobre la serie cruda y la filtrada.

Miren las dos columnas.

La media pasa de 11,8625 a 11,8623.

La mediana y la moda no se mueven: 10 y 9.

El rango pasa de 14,50 a 14,35.

La amplitud baja de 23 a 22,7.

La desviación pasa de 6,3678 a 6,3457.

Una reducción de apenas 0,35 %.

[pausa]

Eso no significa que el filtro falle.

La serie incluye cambios reales de distancia,
no solo ruido.

La EMA suaviza la variación de alta frecuencia,
pero no puede eliminar la señal.

---

## 09 · Tendencia central, rango y amplitud · 6:25 – 7:25

**Cue:** señala la fila de gestos cuando llegues.

Ahora, los resultados de tendencia central.

En las tres turbideces,
media y mediana se mantienen cerca:
la diferencia nunca pasa del 8 %.

Pero la moda cae alrededor de 50,
que es el fondo de escala del sensor.

Es un valor que el sensor repite,
no el centro de la distribución.

El rango, el punto medio,
ronda 624 en las tres turbideces,
y la amplitud, 1.160.

En gestos pasa lo contrario:
media de 105,63 cm,
mediana de 79,29 cm.

La media supera a la mediana en un tercio:
la distribución se estira
hacia distancias largas.

---

## 10 · Amplitud · 7:25 – 8:20

**Cue:** apoya el dedo en cada barra, de arriba abajo.

Este gráfico muestra
lo que la amplitud esconde.

Cada barra va del mínimo al máximo,
en la escala propia de la variable.

El punto naranja es la mediana;
la muesca oscura, la media.

Y el rango de clase, el punto medio,
es el centro exacto de cada barra.

En las tres turbideces
la amplitud es parecida: alrededor de 1.160.

Pero la mediana de la turbidez media
cae 21 unidades por debajo
de las otras dos.

Y en gestos, la mediana
está muy cerca del mínimo.

La mayoría de las lecturas
se concentra en distancias cortas,
con una cola larga hacia valores altos.

---

## 11 · Dispersión: resultados · 8:20 – 9:15

**Cue:** compara la tabla con las barras.

Aquí hay un detalle importante.

Varianza y desviación no se pueden comparar
entre variables: dependen de la escala.

El coeficiente de variación sí.

Entre los tres grupos de us_value,
la turbidez media tiene
la mayor varianza y el mayor coeficiente: 61,94 %.

Gestos, que se mide en centímetros,
llega a 75,25.

Es el grupo más heterogéneo.

---

## 12 · Tres lecturas · 9:15 – 10:25

**Cue:** tres ideas, tres pausas; no leas las tarjetas completas.

Tres lecturas que me parecen importantes.

Primera: la moda no sirve como centro.
En us_value y en distancia,
cae en valores que el sensor repite
por saturación o por resolución.

Segunda: en gestos hay asimetría marcada.
La mitad de las lecturas válidas
está por debajo de 79 cm,
y el coeficiente llega a 75 %.

Tercera: la EMA no elimina la variación.
La desviación baja apenas 0,02.
Para separar ruido de movimiento real
habría que analizar tramos estables.

[señala la regla práctica]
Como referencia: bajo 15 %, dispersión baja;
entre 15 y 30, moderada;
sobre 30, alta.

Todos nuestros grupos superan el 50 %.

---

## 13 · Anexo: percentiles · 10:25 – 11:10 · OPCIONAL

**Cue:** si vas corto de tiempo, salta esta diapositiva sin decir nada.

Como anexo, los percentiles.

Cada punto es un percentil, del 1 al 99,
sobre la distancia en centímetros.

Arriba la serie cruda; abajo, la filtrada.

Las dos se superponen:
el filtro mueve los cuantiles
medio centímetro o menos.

El percentil 50 coincide con la mediana;
25 y 75 son Q1 y Q3.

En us_value, el 50 % central
de la turbidez media va de 101 a 298.

No solo baja el centro: también lo aplana.

---

## 14 · RStudio · 11:10 – 11:55

**Cue:** habla de reproducibilidad, no de código.

Todo esto se reproduce en RStudio.

Se abre el proyecto,
se ejecuta el script con Source
y se leen los dos CSV de salida.

No hay paquetes externos: es R base.

Y si mañana llegan datos nuevos,
se vuelve a correr
y se regeneran las tablas
y esta misma presentación.

---

## 15 · Cierre · 11:55 – 12:35

**Cue:** cierra el portátil o pasa a negro después del agradecimiento.

Para cerrar.

El análisis descriptivo ya está:
cinco datasets resumidos
con las mismas medidas y el mismo script.

Lo que sigue no es más cálculo,
sino datos propios del prototipo.

Medir, repetir el script
y contrastar lo crudo contra lo filtrado.

Muchas gracias.

[pausa · preguntas]

---

## Anexo A · Preguntas probables

**¿Por qué el rango no es máximo menos mínimo?**
Porque en el curso el rango se define como el punto medio de los extremos: (mín + máx) ÷ 2. El recorrido máximo menos mínimo se reporta aparte, como amplitud, para no perderlo.

**¿Por qué n − 1 y no n?**
Porque los datos son una muestra, no la población completa. El divisor n − 1 corrige el sesgo de estimar la media con los mismos datos.

**¿Por qué la moda vale 50 si la media es 190?**
Porque el sensor satura en el fondo de escala y repite ese valor muchísimo. La moda mide frecuencia, no centro.

**¿La EMA no debería bajar más la desviación?**
Solo si la variación fuera ruido. Aquí la serie incluye cambios reales de distancia; el filtro no puede distinguirlos sin analizar tramos estables.

**¿Por qué el CV de gestos es tan alto?**
Porque la distribución es muy asimétrica: muchas lecturas cortas y una cola de distancias largas. La media queda lejos del caso típico.

**¿Qué falta para cerrar el EST-06?**
Repetir el análisis con mediciones propias del prototipo y comparar contra esta línea base.

**¿De dónde salen los números?**
De `resultados/resumen_estadistico.csv` y `resultados/percentiles_cuantiles.csv`, generados por `analisis_descriptivo.R`. No hay cifras escritas a mano.

---

## Anexo B · Cifras para responder sin mirar

| Dato | Valor |
|---|---|
| Observaciones válidas | 36.990 |
| Variables resumidas | 47 |
| EMA · media raw / ema | 11,8625 / 11,8623 |
| EMA · mediana / moda | 10 / 9 |
| EMA · desviación raw / ema | 6,3678 / 6,3457 |
| EMA · CV raw / ema | 53,68 % / 53,49 % |
| EMA · rango raw / ema | 14,50 / 14,35 |
| EMA · amplitud raw / ema | 23,00 / 22,70 |
| us_value · media (alta/media/baja) | 189,77 / 191,17 / 192,84 |
| us_value · mediana (alta/media/baja) | 198,55 / 177,31 / 198,92 |
| us_value · rango (alta/media/baja) | 624,20 / 627,70 / 617,01 |
| us_value · amplitud (alta/media/baja) | 1.163,38 / 1.155,80 / 1.178,96 |
| us_value · CV (alta/media/baja) | 54,80 % / 61,94 % / 53,89 % |
| Gestos · media / mediana | 105,63 / 79,29 |
| Gestos · rango / amplitud | 111,27 / 214,75 |
| Gestos · CV | 75,25 % |
| Gestos · n válido | 4.959 |
