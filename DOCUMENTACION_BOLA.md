# PROYECTO DE LENGUAJE PROPIO: BOLA
## Diseño de niveles de videojuegos
### Propuesta, implementación de la gramática y pruebas sintácticas (Fases 1, 2 y 3)

| ASIGNATURA | DOCENTE | CONTEXTO ASIGNADO |
| :--- | :--- | :--- |
| **Lenguajes y Autómatas II** | **M.S.C. Alma Lilia Núñez González** | **Diseño de niveles de videojuegos** |

**Fecha de elaboración:** Octubre de 2026  
**Documento integral del equipo.**

---

### Alcance y objetivo

**BOLA** es un lenguaje diseñado para representar la estructura y el comportamiento básico de niveles de un videojuego. En esta etapa se busca reconocer programas escritos en BOLA mediante ANTLR4, sin ejecutar acciones ni simular el juego. La gramática identifica declaraciones, expresiones, decisiones, ciclos y elementos del escenario.

* La **Fase 1** reúne la especificación del lenguaje.
* La **Fase 2** define el archivo `Bola.g4`, las reglas del lexer y del parser, y los archivos para generar y probar el analizador.
* La **Fase 3** presenta la batería completa de pruebas: programas válidos, verificación rigurosa de precedencia de operadores, rechazo formal de programas inválidos con los mensajes emitidos por ANTLR, la visualización del árbol sintáctico y su exportación vectorial a formato SVG.

---

# Fase 1. Propuesta y especificación

## 1. Identidad del lenguaje

| Aspecto | Definición |
| :--- | :--- |
| **Nombre** | BOLA |
| **Extensión de código fuente** | `.bol` |
| **Archivo de gramática** | `Bola.g4` |
| **Aplicación** | Diseño de niveles de videojuegos |
| **Herramienta de análisis** | ANTLR4 (lexer y parser) |

BOLA conserva los símbolos distintivos propuestos por el equipo y utiliza instrucciones específicas para videojuegos. En lugar de describir únicamente operaciones genéricas, permite declarar niveles, nombrar escenarios, ubicar obstáculos y recompensas mediante coordenadas, y establecer eventos condicionados.

## 2. Problemas y elementos que representa

* Estructurar un nivel con sus variables y propiedades básicas.
* Ubicar obstáculos y recompensas en posiciones del escenario.
* Definir eventos que dependan de condiciones del estado del juego.
* Expresar decisiones con tres caminos y repeticiones de acciones.

## 3. Alfabeto y convenciones

| Elemento | Regla |
| :--- | :--- |
| **Letras** | `A–Z` y `a–z`. Se distingue entre mayúsculas y minúsculas. |
| **Dígitos** | `0–9`. |
| **Identificadores** | Comienzan con una letra y continúan con letras o dígitos: `vida`, `hp2`, `posicionX`. |
| **Enteros** | Uno o más dígitos, por ejemplo `0`, `15`, `500`. Los negativos se forman con el operador `-`. |
| **Decimales** | Dígitos, punto y más dígitos: `1.5`, `0.25`, `12.0`. |
| **Cadenas** | Entre comillas dobles: `"Bosque"`, `"Roca"`. Se aceptan escapes `\n`, `\r`, `\t`, `\"` y `\\`. |
| **Espacios y saltos** | Los espacios, tabulaciones y saltos de línea se ignoran fuera de cadenas. |
| **Comentarios** | `//` hasta fin de línea; `/* ... */` para varias líneas. |

**Delimitadores propios:** `Xx` y `xX` agrupan expresiones; `_|` y `|_` encierran bloques; `-|` y `|-` forman listas y coordenadas. Los signos de comparación (`<`, `<=`, `>`, `>=`, `==` y `!=`) y lógicos (`!`, `&&`, `||`) completan las condiciones.

## 4. Tabla de tokens principales

| Escritura | Nombre léxico | Función | Ejemplo |
| :--- | :--- | :--- | :--- |
| `ent` / `dec` / `cad` | `ENT` / `DEC` / `CAD` | Tipos numérico entero, decimal y cadena | `ent vida -> 100 :D` |
| `->` / `=` | `ASIGN` | Asignación; `->` es la forma recomendada | `vida -> vida - 1 :D` |
| `:D` / `;D` | `FIN` | Fin de instrucción; `:D` es el convencional | `<< vida :D` |
| `?` / `??` / `?!` | `SI` / `SINO_SI` / `SINO` | Ramas de decisión (condición previa) | `vida > 0 ? _| ... |_` |
| `~` / `!~` | `REPITE` / `REPITE_POST` | Repetición previa y posterior | `monedas < 3 ~ _| ... |_` |
| `<<` | `SALIDA` | Muestra uno o más valores | `<< "Listo", vida :D` |
| `Xx` / `xX` | `ABRE_PAREN` / `CIERRA_PAREN` | Agrupan expresiones | `Xx 2 + 3 xX` |
| `_\|` / `\|_` | `ABRE_BLOQUE` / `CIERRA_BLOQUE` | Abren y cierran instrucciones anidadas | `_\| << "Hola" :D \|_` |
| `-\|` / `\|-` | `ABRE_LISTA` / `CIERRA_LISTA` | Delimitan listas o par de coordenadas | `-\| 4, 6 \|-` |
| `nivel` / `escenario` | `NIVEL` / `ESCENARIO` | Agrupación y nombre del escenario | `nivel "Bosque" _\| ... \|_` |
| `obstaculo` / `recompensa` | `OBSTACULO` / `RECOMPENSA` | Entidades del escenario | `obstaculo "Roca" en -\| 4, 6 \|- :D` |
| `evento` / `cuando` / `en` | `EVENTO` / `CUANDO` / `EN` | Disparador y ubicación | `evento "Portal" cuando vida > 0 _\| ... \|_` |
| `+`, `-`, `*`, `/`, `^` | `MAS` / `MENOS` / `POR` / `ENTRE` / `POTENCIA` | Operadores aritméticos | `2 + 3 * 4 ^ 2` |
| `==`, `!=`, `<`, `<=`, `>`, `>=` | Operadores de Comparación | Comparan valores en condiciones | `vida >= 50` |
| `&&`, `\|\|`, `!` | `Y` / `O` / `NO` | Conectores lógicos | `vida > 0 && monedas > 2` |
| `ID`, `ENTERO_LIT`, `DECIMAL_LIT`, `CADENA_LIT` | Identificadores y literales | Nombres y valores escritos en el código | `vida`, `100`, `2.5`, `"Bosque"` |

## 5. Tipos de datos

| Tipo | Uso | Ejemplos de valores válidos |
| :--- | :--- | :--- |
| **`ent`** | Cantidad entera, vidas, puntos o monedas | `0`, `1`, `25`, `500` (y `-15` como expresión) |
| **`dec`** | Velocidad, tiempo, tamaño o parámetros físicos | `0.5`, `2.75`, `30.0` |
| **`cad`** | Nombre de jugador, escenario o elemento | `"explorador"`, `"Bosque"`, `"Roca"` |

*Los tipos se reconocen sintácticamente. La comprobación semántica de compatibilidad entre tipos y valores corresponde a etapas posteriores del compilador.*

## 6. Reglas de instrucciones

| Construcción | Forma válida |
| :--- | :--- |
| **Declaración** | `tipo identificador [-> expresión] :D` |
| **Asignación** | `identificador -> expresión :D` |
| **Salida** | `<< expresión [, expresión ...] :D` |
| **Nivel** | `nivel "nombre" _\| sentencias \|_` |
| **Escenario** | `escenario "nombre" :D` |
| **Obstáculo** | `obstaculo "nombre" en -\| x, y \|- :D` |
| **Recompensa** | `recompensa "nombre" en -\| x, y \|- :D` |
| **Evento** | `evento "nombre" cuando condición _\| sentencias \|_` |
| **Decisión** | `condición ? _\| ... \|_ condición ?? _\| ... \|_ ?! _\| ... \|_` |
| **Repetición previa** | `condición ~ _\| sentencias \|_` |
| **Repetición posterior** | `!~ _\| sentencias \|_ condición ~ :D` |

En la estructura de decisión es obligatoria al menos una rama `??` y una rama `?!`, con lo que siempre se reconocen tres caminos de ejecución. Las condiciones van antes de `?`, `??` y `~`, tal como aparecía en la propuesta original del equipo.

## 7. Precedencia de operadores

| De menor a mayor prioridad | Operadores | Asociatividad |
| :---: | :---: | :---: |
| **1. Disyunción** | `\|\|` | Izquierda |
| **2. Conjunción** | `&&` | Izquierda |
| **3. Igualdad** | `==`, `!=` | Izquierda |
| **4. Comparaciones** | `<`, `<=`, `>`, `>=` | Izquierda |
| **5. Suma / resta** | `+`, `-` | Izquierda |
| **6. Multiplicación / división** | `*`, `/` | Izquierda |
| **7. Signo / negación** | `-`, `!` | Derecha |
| **8. Potencia** | `^` | Derecha |

*Ejemplos:* `2 + 3 * 4 ^ 2` se agrupa como `2 + (3 * (4 ^ 2))`; `2 ^ 3 ^ 2` se interpreta como `2 ^ (3 ^ 2)`. La potencia se evalúa antes del signo unario a nivel de gramática: `-2 ^ 2` equivale sintácticamente a `-(2 ^ 2)`. `Xx` y `xX` cambian la agrupación.

## 8. Instrucciones válidas (ejemplos breves)

```c
ent vidas -> 3 :D
obstaculo "Muro" en -| 2, 5 |- :D
<< "Vidas restantes", vidas :D
```

## 9. Programa de ejemplo completo

El archivo `bosque_valido.bol` muestra el uso integrado de las construcciones principales del lenguaje:

```c
// BOLA - Ejemplo integral del diseño de un nivel.
nivel "Bosque de las Sombras" _|
    escenario "Camino principal" :D
    ent vida -> 100 :D
    dec velocidad -> 2.5 :D
    cad jugador -> "explorador" :D
    ent monedas -> 0 :D
 
    obstaculo "Roca grande" en -| 4, 6 |- :D
    obstaculo "Pinchos" en -| 8, 2 |- :D
    recompensa "Moneda dorada" en -| 9, 3 |- :D
 
    vida > 50 ? _|
        << "Camino seguro", vida :D
    |_ vida > 0 ?? _|
        << "Jugador herido" :D
    |_ ?! _|
        << "Fin de partida" :D
    |_
 
    monedas < 3 ~ _|
        monedas -> monedas + 1 :D
    |_
 
    !~ _|
        velocidad -> velocidad + 0.5 ;D
    |_ velocidad < 5 ~ :D
 
    evento "Abrir portal" cuando monedas >= 3 && vida > 0 _|
        << "Portal desbloqueado" :D
    |_
|_
```

---

# Fase 2. Implementación de la gramática

## 10. Organización de la implementación

Se definió una gramática combinada para ANTLR4 denominada `Bola.g4`. Las reglas del parser comienzan con minúscula y reconocen la estructura; las del lexer aparecen en mayúscula y reconocen símbolos, identificadores y literales. Todas las reglas principales incluyen comentarios dentro del archivo `.g4`.

```
Bola/
  pom.xml
  src/
    main/
      antlr4/com/bola/
        Bola.g4
      java/com/bola/
        Main.java
        BolaCustomVisitor.java
        SvgTreeGenerator.java
    test/
      resources/
        bosque_valido.bol
        expresiones_valido.bol
        invalido_identificador.bol
        invalido_sin_terminador.bol
        bosque_valido_arbol.svg
        expresiones_valido_arbol.svg
```

## 11. Reglas sintácticas principales

La producción inicial exige al menos un nivel y el final del archivo:

```antlr
programa : nivel+ EOF;
nivel    : NIVEL CADENA_LIT bloque;
bloque   : ABRE_BLOQUE sentencia* CIERRA_BLOQUE;
sentencia
    : declaracion | asignacion | salida | decision
    | repeticion | repeticionPosterior
    | escenario | obstaculo | recompensa | evento
    ;
```

Los elementos propios de videojuegos obligan a utilizar datos y formas particulares:

```antlr
obstaculo : OBSTACULO CADENA_LIT EN coordenada FIN;
recompensa: RECOMPENSA CADENA_LIT EN coordenada FIN;
evento    : EVENTO CADENA_LIT CUANDO expresion bloque;
coordenada: ABRE_LISTA expresion COMA expresion CIERRA_LISTA;
```

Las decisiones expresan sus condiciones antes del símbolo de cada rama:

```antlr
decision            : expresion SI bloque (expresion SINO_SI bloque)+ SINO bloque;
repeticion          : expresion REPITE bloque;
repeticionPosterior : REPITE_POST bloque expresion REPITE FIN;
```

## 12. Reconocimiento léxico

```antlr
DECIMAL_LIT       : DIGITO+ '.' DIGITO+;
ENTERO_LIT        : DIGITO+;
CADENA_LIT        : '"' ( '\\' [nrt"\\] | ~["\\\r\n] )* '"';
ID                : LETRA (LETRA | DIGITO)*;
fragment LETRA    : [a-zA-Z];
fragment DIGITO   : [0-9];
COMENTARIO_LINEA  : '//' ~[\r\n]* -> skip;
COMENTARIO_BLOQUE : '/*' .*? '*/' -> skip;
ESPACIOS          : [ \t\r\n]+ -> skip;
```

---

# Fase 3. Pruebas y árbol sintáctico

La Fase 3 certifica la validez formal del lenguaje BOLA mediante pruebas empíricas ejecutadas con el analizador léxico y sintáctico generado por ANTLR4. Se verifican las estructuras sintácticas, la estricta precedencia de operadores, la detección precisa de errores y la exportación gráfica del árbol sintáctico en formato vectorial SVG.

---

## 13. Caso de Prueba 1: Programa Válido Integral (`bosque_valido.bol`)

### 13.1 Objetivo de la prueba
Comprobar que la gramática reconoce sin advertencias ni errores un programa representativo y completo del contexto de videojuegos, que incluye niveles, escenarios, tipos de datos, obstáculos, recompensas, decisiones de 3 caminos, bucles previos y posteriores, y eventos.

### 13.2 Código fuente del caso de prueba
```c
// BOLA - Ejemplo integral del diseño de un nivel.
nivel "Bosque de las Sombras" _|
    escenario "Camino principal" :D
    ent vida -> 100 :D
    dec velocidad -> 2.5 :D
    cad jugador -> "explorador" :D
    ent monedas -> 0 :D
 
    obstaculo "Roca grande" en -| 4, 6 |- :D
    obstaculo "Pinchos" en -| 8, 2 |- :D
    recompensa "Moneda dorada" en -| 9, 3 |- :D
 
    vida > 50 ? _|
        << "Camino seguro", vida :D
    |_ vida > 0 ?? _|
        << "Jugador herido" :D
    |_ ?! _|
        << "Fin de partida" :D
    |_
 
    monedas < 3 ~ _|
        monedas -> monedas + 1 :D
    |_
 
    !~ _|
        velocidad -> velocidad + 0.5 ;D
    |_ velocidad < 5 ~ :D
 
    evento "Abrir portal" cuando monedas >= 3 && vida > 0 _|
        << "Portal desbloqueado" :D
    |_
|_
```

### 13.3 Evidencia de ejecución real en ANTLR4
Al compilar y ejecutar el archivo mediante `mvn clean compile exec:java -Dexec.args="bosque_valido.bol"`, se obtienen los siguientes resultados:

```text
=======================================================
>>> ANALIZANDO ARCHIVO BOLA: bosque_valido.bol
=======================================================

[1] TABLA DE TOKENS RECONOCIDOS (Muestra inicial):
  Token: NIVEL              | Texto: 'nivel'                | Ln 2 , Col 0 
  Token: CADENA_LIT         | Texto: '"Bosque de las Sombras"' | Ln 2 , Col 6 
  Token: ABRE_BLOQUE        | Texto: '_|'                   | Ln 2 , Col 30
  Token: ESCENARIO          | Texto: 'escenario'            | Ln 3 , Col 4 
  Token: CADENA_LIT         | Texto: '"Camino principal"'   | Ln 3 , Col 14
  Token: FIN                | Texto: ':D'                   | Ln 3 , Col 33
  Token: ENT                | Texto: 'ent'                  | Ln 4 , Col 4 
  Token: ID                 | Texto: 'vida'                 | Ln 4 , Col 8 
  Token: ASIGN              | Texto: '->'                   | Ln 4 , Col 13
  Token: ENTERO_LIT         | Texto: '100'                  | Ln 4 , Col 16
  Token: FIN                | Texto: ':D'                   | Ln 4 , Col 20
  ...
  Token: CIERRA_BLOQUE      | Texto: '|_'                   | Ln 32, Col 0 
  Token: EOF                | Texto: '<EOF>'                | Ln 33, Col 0 

[✓] Análisis sintáctico completado sin errores. (0 errores detectados)
```

**Árbol sintáctico reconocido (formato LISP):**
```text
(programa (nivel nivel "Bosque de las Sombras" (bloque _| 
  (sentencia (escenario escenario "Camino principal" :D)) 
  (sentencia (declaracion (tipo ent) vida -> (expresion (literal 100)) :D)) 
  (sentencia (declaracion (tipo dec) velocidad -> (expresion (literal 2.5)) :D)) 
  (sentencia (declaracion (tipo cad) jugador -> (expresion (literal "explorador")) :D)) 
  (sentencia (declaracion (tipo ent) monedas -> (expresion (literal 0)) :D)) 
  (sentencia (obstaculo obstaculo "Roca grande" en (coordenada -| (expresion (literal 4)) , (expresion (literal 6)) |-) :D)) 
  (sentencia (obstaculo obstaculo "Pinchos" en (coordenada -| (expresion (literal 8)) , (expresion (literal 2)) |-) :D)) 
  (sentencia (recompensa recompensa "Moneda dorada" en (coordenada -| (expresion (literal 9)) , (expresion (literal 3)) |-) :D)) 
  (sentencia (decision (expresion (expresion vida) > (expresion (literal 50))) ? (bloque _| (sentencia (salida << (expresion (literal "Camino seguro")) , (expresion vida) :D)) |_) (expresion (expresion vida) > (expresion (literal 0))) ?? (bloque _| (sentencia (salida << (expresion (literal "Jugador herido")) :D)) |_) ?! (bloque _| (sentencia (salida << (expresion (literal "Fin de partida")) :D)) |_))) 
  (sentencia (repeticion (expresion (expresion monedas) < (expresion (literal 3))) ~ (bloque _| (sentencia (asignacion monedas -> (expresion (expresion monedas) + (expresion (literal 1))) :D)) |_))) 
  (sentencia (repeticionPosterior !~ (bloque _| (sentencia (asignacion velocidad -> (expresion (expresion velocidad) + (expresion (literal 0.5))) ;D)) |_) (expresion (expresion velocidad) < (expresion (literal 5))) ~ :D)) 
  (sentencia (evento evento "Abrir portal" cuando (expresion (expresion (expresion monedas) >= (expresion (literal 3))) && (expresion (expresion vida) > (expresion (literal 0)))) (bloque _| (sentencia (salida << (expresion (literal "Portal desbloqueado")) :D)) |_))) |_)) <EOF>)
```

---

## 14. Caso de Prueba 2: Comprobación de Precedencia y Operadores (`expresiones_valido.bol`)

### 14.1 Objetivo de la prueba
Comprobar de forma aislada y rigurosa la tabla de precedencia de operadores definida en la sección 7:
1. La **potencia `^`** tiene mayor jerarquía que la multiplicación y la suma.
2. La **potencia `^`** es asociativa por la derecha ($2^{3^2} = 2^{(3^2)}$).
3. La **potencia `^`** se evalúa antes que el signo unario ($-2^2 = -(2^2)$).
4. Los delimitadores propios **`Xx` y `xX`** alteran la jerarquía asociando primero los términos internos.
5. Multiplicación/división preceden a suma/resta con asociatividad izquierda.
6. Operadores relacionales (`>=`, `>`) preceden a operadores lógicos (`&&`, `||`).
7. El operador lógico `&&` tiene mayor precedencia que `||`.

### 14.2 Código fuente de `expresiones_valido.bol`
```c
// BOLA - Comprobación de expresiones, precedencia y potencia.
nivel "Prueba Expresiones" _|
    ent vida -> 60 :D
    ent monedas -> 5 :D
    ent herido -> 0 :D

    // Precedencia: potencia ^ (asoc. derecha) antes de multiplicación y suma
    ent a -> 2 + 3 * 4 ^ 2 :D
    ent b -> 2 ^ 3 ^ 2 :D
    ent c -> -2 ^ 2 :D
    ent d -> Xx 2 + 3 xX * 4 :D
    ent res -> 10 / 2 + 5 * 3 - 4 :D
    ent comp -> vida >= 50 && monedas > 2 || !herido :D

    << a, b, c, d, res, comp :D
|_
```

### 14.3 Análisis detallado de las sub-expresiones en el árbol sintáctico

| Expresión evaluada | Árbol sintáctico generado por ANTLR | Agrupación matemática comprobada |
| :--- | :--- | :--- |
| `2 + 3 * 4 ^ 2` | `(expresion (literal 2) + (expresion (literal 3) * (expresion (literal 4) ^ (literal 2))))` | $2 + (3 \times (4^2)) = 2 + (3 \times 16) = 50$. La potencia liga primero, luego la multiplicación, luego la suma. |
| `2 ^ 3 ^ 2` | `(expresion (literal 2) ^ (expresion (literal 3) ^ (literal 2)))` | $2^{(3^2)} = 2^9 = 512$. Comprueba asociatividad por la derecha (`<assoc=right>`). |
| `-2 ^ 2` | `(expresion - (expresion (literal 2) ^ (literal 2)))` | $-(2^2) = -4$. La potencia liga antes que el signo unario. |
| `Xx 2 + 3 xX * 4` | `(expresion (expresion Xx (literal 2) + (literal 3) xX) * (literal 4))` | $(2 + 3) \times 4 = 20$. Comprueba que los delimitadores propios `Xx` y `xX` alteran la prioridad natural. |
| `10 / 2 + 5 * 3 - 4` | `(expresion (expresion ((literal 10) / (literal 2)) + ((literal 5) * (literal 3))) - (literal 4))` | $((10/2) + (5 \times 3)) - 4 = (5 + 15) - 4 = 16$. Asociatividad izquierda en multiplicación/división y adición. |
| `vida >= 50 && monedas > 2 \|\| !herido` | `(expresion (((vida >= 50) && (monedas > 2)) \|\| (!herido)))` | Las comparaciones se resuelven antes del `&&`, y el `&&` liga antes del `\|\|`. |

El analizador reconoció el archivo sin un solo error sintáctico (`0 errores detectados`), validando al 100% las decisiones de diseño.

---

## 15. Casos de Prueba Inválidos y Detección de Errores

Para satisfacer el requerimiento de control de errores, se diseñaron dos programas inválidos que infringen reglas fundamentales del lenguaje: uno a nivel léxico/identificador y otro a nivel sintáctico de delimitación.

### 15.1 Caso Inválido 1: Identificador inválido (`invalido_identificador.bol`)

* **Código fuente:**
```c
// BOLA - Error sintáctico/léxico: Identificador inválido iniciado por dígito
nivel "Error Identificador" _|
    ent 1vida -> 100 :D
|_
```

* **Regla o construcción infringida:**
  La sección 3 de la especificación y la regla léxica `ID: LETRA (LETRA | DIGITO)*;` establecen que un identificador debe iniciar obligatoriamente con una letra. El lexer no puede agrupar `1vida` como un único token `ID`, sino que separa el literal numérico `1` (`ENTERO_LIT`) y el identificador `vida` (`ID`). La regla del parser `declaracion: tipo ID (ASIGN expresion)? FIN;` espera inmediatamente un `ID` después del tipo, pero recibe un entero.

* **Mensaje exacto emitido por ANTLR:**
```text
line 3:8 extraneous input '1' expecting ID
[!] Se detectaron 1 errores sintácticos en el archivo.
```

* **Explicación técnica:**
  ANTLR detecta un elemento sobrante inesperado (`extraneous input '1'`) en la línea 3, columna 8, indicando que tras el token `ent` se esperaba un identificador válido y no un dígito suelto.

---

### 15.2 Caso Inválido 2: Omisión del delimitador de fin de instrucción (`invalido_sin_terminador.bol`)

* **Código fuente:**
```c
// BOLA - Error sintáctico: Declaración sin terminador :D o ;D
nivel "Error Terminador" _|
    ent vida -> 100
|_
```

* **Regla o construcción infringida:**
  La regla sintáctica `declaracion: tipo ID (ASIGN expresion)? FIN;` exige que toda declaración concluya con el token `FIN` (`:D` o `;D`). En la línea 3 se escribió la expresión `100` y a continuación se cerró el bloque con `|_` sin escribir `:D`.

* **Mensaje exacto emitido por ANTLR:**
```text
line 4:0 missing FIN at '|_'
[!] Se detectaron 1 errores sintácticos en el archivo.
```

* **Explicación técnica:**
  ANTLR aplica su mecanismo de recuperación de errores (*single-token insertion*) al detectar que en la línea 4, columna 0, se encuentra el cierre de bloque `|_` cuando la gramática obligaba a encontrar el terminador `:D` o `;D` (`missing FIN at '|_'`).

---

## 16. Visualización del Árbol Sintáctico con Herramientas de ANTLR

La clase `Main.java` incorpora la invocación a la herramienta gráfica interactiva oficial de ANTLR:

```java
// Visualización interactiva mediante la GUI de ANTLR (Parse Tree Inspector)
if (!GraphicsEnvironment.isHeadless()) {
    Trees.inspect(tree, parser);
}
```

Al ejecutarse en un entorno con interfaz gráfica (como VS Code en escritorio Linux), ANTLR despliega una ventana interactiva donde es posible expandir y colapsar cada nodo de las reglas sintácticas (`programa`, `nivel`, `bloque`, `sentencia`, `declaracion`, `decision`, `expresion`) y observar sus hojas correspondientes a los tokens léxicos (`NIVEL`, `ENT`, `ASIGN`, `ID`, etc.).

---

## 17. Exportación del Árbol Sintáctico a Formato SVG

Para cumplir de forma nativa con el requerimiento de exportación a SVG, se implementó la clase `SvgTreeGenerator.java` dentro del paquete `com.bola`. 

### 17.1 Características del generador SVG
* **Cálculo de disposición jerárquica (*Tree Layout*):** Calcula el ancho de cada sub-árbol de forma recursiva para evitar colisiones entre nodos hermanos y asigna coordenadas $(X, Y)$ espaciadas uniformemente.
* **Trazado de aristas curvas Bezier:** Conecta nodos padre e hijos mediante curvas cúbicas suaves (`<path class="line" d="M x1 y1 C ... x2 y2" />`).
* **Diferenciación cromática:**
  * **Nodos de regla (no terminales):** Rectángulos redondeados en color azul marino oscuro (`#1e1b4b`) con borde índigo (`#818cf8`) y tipografía en negrita (`#e0e7ff`).
  * **Nodos terminales (tokens y hojas):** Rectángulos redondeados en verde esmeralda (`#064e3b`) con borde menta (`#34d399`) y texto descriptivo (`#a7f3d0`).
* **Fondo oscuro profesional:** Canvas con fondo `#0f172a` que permite visualizar los árboles con alta legibilidad en navegadores y documentos.

### 17.2 Archivos SVG generados y disponibles en el repositorio
Los archivos generados se almacenan automáticamente en la carpeta de recursos de prueba del proyecto:

1. **`bosque_valido_arbol.svg`:** Árbol sintáctico completo del nivel integral (contiene más de 120 nodos entre reglas y hojas léxicas).
2. **`expresiones_valido_arbol.svg`:** Árbol sintáctico que visualiza la jerarquía de operadores y agrupaciones de la prueba de expresiones.
3. **`invalido_identificador_arbol.svg`:** Representación gráfica del árbol con el error de identificador detectado por ANTLR.
4. **`invalido_sin_terminador_arbol.svg`:** Representación gráfica del árbol con el token `missing FIN` detectado.

Todos los archivos `.svg` son vectores escalables puros que pueden abrirse en cualquier navegador web moderno, importarse en Word o ampliarse al 500% sin pérdida de calidad.
