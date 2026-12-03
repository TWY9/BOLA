# Evidencias de Pruebas — Plataforma Web BOLA

Casos de prueba requeridos en **7. Entregables (punto 4)**: ejecución correcta, detección de errores, importación, exportación y comunicación con el backend.

Todas las salidas mostradas son respuestas **reales** del intérprete Java (`POST /api/ejecutar`) con `BolaServer` en ejecución local en `http://localhost:8080`. No son resultados predefinidos. Las capturas están en la carpeta [`evidencias/`](evidencias/).

---

## Módulos de la plataforma

### Módulo 1 — Página principal (escritorio y móvil)

![Landing en escritorio](evidencias/modulo1_landing.png)

Versión móvil (390 px de ancho, sin desplazamiento horizontal):

<img src="evidencias/modulo1_landing_movil.png" alt="Landing en móvil" width="300" />

### Módulo 2 — Tutorial interactivo

![Tutorial, lección 1](evidencias/modulo2_tutorial_leccion1.png)

### Módulo 3 — Editor en móvil

<img src="evidencias/modulo3_editor_movil.png" alt="Editor en móvil" width="300" /> <img src="evidencias/modulo2_tutorial_movil.png" alt="Tutorial en móvil" width="300" />

---

## Caso 1: Ejecución correcta (ejemplo inicial)

- **Origen del código:** Editor → menú *Cargar demostración* → `Ejemplo inicial: Bosque de las Sombras`.
- **Acción:** Presionar **Ejecutar**.
- **Resultado obtenido:** `Ejecución exitosa` (`"exito": true`)
  ```
  > Camino seguro para Explorador 100
  > Moneda recolectada: 1
  > Moneda recolectada: 2
  > Moneda recolectada: 3
  > Portal desbloqueado con exito!
  ```
- **Tabla de Símbolos:**

  | Identificador | Tipo | Valor final | Línea |
  |---|---|---|---|
  | vida | ent | 100 | 3 |
  | velocidad | dec | 2.5 | 4 |
  | jugador | cad | Explorador | 5 |
  | monedas | ent | 3 | 6 |

- **Qué demuestra:** declaración de los tres tipos, concatenación, decisión `? ?? ?!`, ciclo `~` y `evento ... cuando` interpretados por el Visitor.

![Caso 1 - ejecución correcta](evidencias/caso1_ejecucion_correcta.png)
![Caso 1 - tabla de símbolos](evidencias/caso1_tabla_simbolos.png)

---

## Caso 2: Detección de errores semánticos

- **Origen del código:** menú *Cargar demostración* → `Prueba de error: Variables y Tipos`.
- **Resultado obtenido:** `4 error(es)` (`"exito": false`)
  ```
  Línea 6: [ERROR SEMÁNTICO] Asignación inválida: La variable 'monedas' no ha sido declarada.
  Línea 9: [ERROR SEMÁNTICO] Incompatibilidad de tipos en declaración: No se puede asignar una expresión de tipo 'cad' a la variable 'nivelNumero' de tipo 'ent'.
  Línea 12: [ERROR SEMÁNTICO] División entre cero detectada en la expresión.
  Línea 15: [ERROR SEMÁNTICO] Las coordenadas deben ser numéricas ('ent' o 'dec'), no se permite tipo 'cad'.
  ```
- **Prueba adicional:** al importar `src/test/resources/test_invalido_variables.bol` se obtienen 7 errores semánticos (variables no declaradas y redeclaraciones de `vida` y `jugador`).

![Caso 2 - error semántico](evidencias/caso2_error_semantico.png)

---

## Caso 3: Detección de errores sintácticos y léxicos

### 3a. Error sintáctico (falta el terminador `:D`)
- **Origen del código:** menú *Cargar demostración* → `Prueba de error: Sintaxis (sin :D)`.
- **Resultado obtenido:**
  ```
  Línea 4:4 - [ERROR SINTÁCTICO] missing FIN at '<<'
  ```
  El programa no se ejecuta: el Visitor solo se invoca si el análisis léxico y el sintáctico terminan sin errores.

![Caso 3a - error sintáctico](evidencias/caso3_error_sintactico.png)

### 3b. Error léxico (carácter no reconocido `@`)
- **Código escrito en el editor:**
  ```
  nivel "Prueba Lexica" _|
      ent vida -> 100 :D
      ent danio -> 5 @ 2 :D
      << vida :D
  |_
  ```
- **Resultado obtenido:**
  ```
  Línea 3:19 - [ERROR LÉXICO] token recognition error at: '@'
  Línea 3:21 - [ERROR SINTÁCTICO] extraneous input '2' expecting FIN
  ```

![Caso 3b - error léxico](evidencias/caso3_error_lexico.png)

---

## Caso 4: Importación y exportación de archivos `.bol`

### 4a. Exportar
1. Con el ejemplo inicial cargado (`demo_inicial.bol`), presionar **Exportar .bol**.
2. **Resultado:** el navegador descargó `demo_inicial.bol` con el contenido exacto del editor. El archivo descargado se conserva en [`evidencias/caso4_archivo_exportado/demo_inicial.bol`](evidencias/caso4_archivo_exportado/demo_inicial.bol).

![Caso 4a - exportar](evidencias/caso4_exportar.png)

### 4b. Importar
1. Presionar **Limpiar Editor** y **Limpiar Consola**.

   ![Caso 4 - limpiar](evidencias/caso4_limpiar.png)

2. Presionar **Importar .bol** y seleccionar `src/test/resources/test_valido_tipos_y_anidados.bol`. El contenido aparece en el editor y la consola indica que el archivo se importó correctamente.

   ![Caso 4b - importar](evidencias/caso4_importar.png)

3. Presionar **Ejecutar**. Resultado obtenido (`"exito": true`):
   ```
   > Bienvenido al juego Caballero listo para luchar 3 250 3.0
   > Heroe con vida
   > Puntuacion alta alcanzada
   > Vida incrementada 5
   > Nivel completado con exito!
   ```

   ![Caso 4b - ejecución del archivo importado](evidencias/caso4_importar_ejecucion.png)

### 4c. Validación de extensión
Al intentar importar `notas.txt`, la consola muestra: `Solo se permiten archivos con extensión .bol (seleccionaste "notas.txt").`

![Caso 4c - extensión inválida](evidencias/caso4_extension_invalida.png)

---

## Caso 5: Tutorial ("Probar código") y comunicación HTTP/JSON con el backend

1. **Tutorial Interactivo** → Lección 5 *Estructuras de Decisión*.

   ![Caso 5 - lección 5](evidencias/caso5_tutorial_leccion5.png)

2. Clic en **Probar código**: el código de la lección se carga en el editor como `leccion_5.bol`.

   ![Caso 5 - probar código](evidencias/caso5_probar_codigo.png)

3. Clic en **Ejecutar**: `Estado optimo: vida alta y escudo activo`.

   ![Caso 5 - ejecución](evidencias/caso5_ejecucion.png)

4. **Tráfico HTTP registrado por el navegador** durante esa ejecución (completo en [`evidencias/caso5_peticion_http.json`](evidencias/caso5_peticion_http.json)):
   ```
   POST http://localhost:8080/api/ejecutar
   Content-Type: application/json

   {"codigo":"nivel \"Decisiones en BOLA\" _|\n    ent vida -> 75 :D\n    ent escudo -> 1 :D\n ..."}
   ```
   Respuesta `HTTP 200`, `Content-Type: application/json; charset=UTF-8`:
   ```json
   {"exito":true,"erroresSintacticos":0,"tiempoMs":1,
    "salida":["Estado optimo: vida alta y escudo activo"],
    "errores":[],
    "simbolos":[{"nombre":"vida","tipo":"ent","valor":"75","linea":2},
                {"nombre":"escudo","tipo":"ent","valor":"1","linea":3}]}
   ```
5. Los 7 ejemplos del tutorial y el ejemplo de la página principal se ejecutaron con `"exito": true`.

---

## Caso 6 (adicional): Control de ejecución segura y backend no disponible

| Prueba | Resultado obtenido | Captura |
|---|---|---|
| Ciclo infinito `x > 0 ~ _| x -> x + 1 :D |_` | `Límite de iteraciones alcanzado en el ciclo '~'.` (≈ 77 ms) | [caso6_ciclo_infinito.png](evidencias/caso6_ciclo_infinito.png) |
| Dos ciclos `~` anidados de 9,000 iteraciones | `Tiempo límite de ejecución excedido (5s). Verifica ciclos infinitos.` | [caso6_timeout.png](evidencias/caso6_timeout.png) |
| Programa simple ejecutado justo después del timeout | Se ejecuta correctamente en ≈ 2 ms: el servidor no queda bloqueado | [caso6_despues_timeout.png](evidencias/caso6_despues_timeout.png) |
| Servidor Java detenido con la página abierta | La consola muestra `No se pudo conectar con el servidor Java de BOLA` y el indicador cambia a `Backend desconectado` | [caso6_backend_desconectado.png](evidencias/caso6_backend_desconectado.png) |

![Caso 6 - backend desconectado](evidencias/caso6_backend_desconectado.png)
