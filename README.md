# BOLA — Plataforma de Aprendizaje y Ejecución en Línea

**Asignatura:** Lenguajes y Autómatas II  
**Docente:** M.S.C. Alma Lilia Núñez González  
**Lenguaje:** BOLA (Diseño de niveles de videojuegos, extensión `.bol`)  
**Repositorio:** https://github.com/TWY9/BOLA

### Integrantes del equipo

| Nombre | No. de control |
|---|---|
| Marco Antonio Vázquez Ponce | 23120524 |
| José Antonio Hernández Hernández | 23120514 |
| Natalia Guadalupe Corona Camarena | 23120532 |

---

## 1. Arquitectura de la solución

La plataforma integra el frontend web interactivo con el intérprete real de **BOLA** desarrollado en Java + ANTLR4 mediante un servidor HTTP local integrado:

```
Frontend Web (HTML + CSS + JS)
   ├── Módulo 1: Landing Page (Presentación e identidad de BOLA)
   ├── Módulo 2: Tutorial Interactivo (7 lecciones con botón "Probar código")
   └── Módulo 3: Editor con resaltado, Consola, Tabla de Símbolos, Import/Export .bol
          │
          │  HTTP POST /api/ejecutar  (JSON: { "codigo": "..." })
          ▼
API REST Java (BolaServer.java — com.sun.net.httpserver.HttpServer)
          │
          ▼
Adaptador Seguro (BolaInterpreter.java)
          │  • Límite de tamaño (64 KB) y timeout de ejecución (5s)
          │  • Captura de errores léxicos/sintácticos de ANTLR4
          ▼
Intérprete Original (BolaLexer + BolaParser + BolaCustomVisitor)
```

**Formato de la API.** Petición `POST /api/ejecutar` con cuerpo `{"codigo": "<programa BOLA>"}`. Respuesta JSON:

| Campo | Contenido |
|---|---|
| `exito` | `true` si no hubo errores léxicos, sintácticos ni semánticos |
| `salida` | Lista de líneas impresas por la instrucción `<<` |
| `errores` | Lista de mensajes de error con su línea (y columna en léxicos/sintácticos) |
| `simbolos` | Tabla de símbolos: `nombre`, `tipo`, `valor` final y `linea` de declaración |
| `erroresSintacticos` | Número de errores sintácticos reportados por ANTLR4 |
| `tiempoMs` | Tiempo de ejecución en milisegundos |

---

## 2. Tecnologías utilizadas

- **Frontend:** HTML5, CSS3 responsivo, JavaScript Vanilla (sin dependencias externas para funcionar 100% local sin conexión a Internet).
- **Backend y API REST:** Java 17 con `com.sun.net.httpserver.HttpServer` (incluido en el JDK estándar).
- **Motor de Análisis y Ejecución:** ANTLR 4.9.2 (`Bola.g4`, `BolaLexer`, `BolaParser`, `BolaCustomVisitor`).
- **Compilación y Gestión:** Apache Maven (`pom.xml`).

---

## 3. Modificaciones técnicas realizadas y justificación

Respetando la restricción de **no alterar la gramática (`Bola.g4`), tipos de datos, precedencia ni lógica del lenguaje**, se realizaron únicamente adaptaciones técnicas indispensables:

1. **`BolaCustomVisitor.java` (Adaptación de salida y control seguro de ciclos):**
   - Se agregó la lista `salidaPrograma` para recolectar limpiamente cada resultado impreso por la instrucción `<<` sin mezclar trazas de depuración.
   - Se incorporó un corte seguro en `visitRepeticion` (`~`) y `visitRepeticionPosterior` (`!~ ... ~`) cuando se detecta un error semántico dentro del ciclo o al superar 10,000 iteraciones, evitando bloqueos en el servidor web.
   - Ambos ciclos revisan además `Thread.currentThread().isInterrupted()` en cada iteración. Cuando el adaptador cancela una ejecución por exceder el timeout de 5 s, el ciclo se detiene de inmediato. Sin esta revisión, un programa pesado (por ejemplo, dos ciclos anidados de 9,000 iteraciones) seguía ejecutándose en segundo plano después del timeout y bloqueaba todas las ejecuciones siguientes del servidor. No cambia el resultado de ningún programa que termine dentro del tiempo límite.
2. **`BolaInterpreter.java` (Adaptador API y captura de errores):**
   - Configura listeners personalizados en `BolaLexer` y `BolaParser` para capturar errores léxicos y sintácticos con línea y columna exacta.
   - Ejecuta el programa con timeout de 5 segundos y límite de 64 KB, devolviendo un objeto JSON estructurado con `exito`, `salida`, `errores` y `simbolos`.
3. **`BolaServer.java` (Servidor HTTP + API REST):**
   - Expone `POST /api/ejecutar` y `GET /api/salud`, y sirve los archivos estáticos de `src/main/resources/web/` en `http://localhost:8080`.
4. **`pom.xml` (configuración de ejecución):**
   - La clase principal de `exec-maven-plugin` se definió como la propiedad `exec.mainClass` (por defecto `com.bola.BolaServer`), en lugar de fijarla dentro de la configuración del plugin. Antes, `-Dexec.mainClass=...` era ignorado y siempre se ejecutaba `Main`. Ahora `mvn compile exec:java` inicia la plataforma web, y `-Dexec.mainClass=com.bola.Main` sigue ejecutando el modo de terminal.
5. **`Main.java` (Ejecución limpia en terminal):**
   - Se actualizó para imprimir directamente la salida real del programa ejecutado (y los errores si existen) en lugar del recorrido detallado nodo por nodo.

---

## 4. Instrucciones de instalación y ejecución local

### Requisitos
- Java JDK 17 o superior
- Apache Maven 3.x (o ejecutar desde VS Code con la configuración incluida)

> La primera vez se necesita conexión a Internet para que Maven descargue ANTLR4; después funciona sin conexión.

### Forma rápida: scripts para iniciar y detener

| Sistema | Iniciar | Detener |
|---|---|---|
| Linux / macOS | `./iniciar.sh` | `./detener.sh` |
| Windows | doble clic en `iniciar.bat` | doble clic en `detener.bat` |

`iniciar` compila el proyecto, levanta el servidor en segundo plano y abre **http://localhost:8080** en el navegador. Si el servidor ya estaba encendido, solo abre el navegador. `detener` apaga el servidor. Para usar otro puerto: `./iniciar.sh 9090` y `./detener.sh` (o `iniciar.bat 9090` y `detener.bat 9090`). Lo que imprime el servidor se guarda en `bola-servidor.log`.

### Opción A: Iniciar la Plataforma Web con Maven
```bash
cd Bola
mvn compile exec:java
```
Luego abre tu navegador en: **http://localhost:8080**. Se detiene con `Ctrl + C`.

### Opción B: Desde VS Code
1. Abre la pestaña **Ejecutar y depurar** (`Ctrl + Shift + D`).
2. Selecciona **`Bola: Plataforma Web (Servidor + API)`** y presiona **`F5`**.
3. Abre **http://localhost:8080** en el navegador.

### Opción C: Ejecutar un archivo `.bol` en terminal (CLI)
```bash
mvn compile exec:java -Dexec.mainClass="com.bola.Main" -Dexec.args="bosque_valido.bol"
```


---

## 5. Documentación y evidencias

- [EVIDENCIAS_PRUEBAS.md](EVIDENCIAS_PRUEBAS.md): casos de prueba con capturas (ejecución correcta, errores léxicos, sintácticos y semánticos, importación, exportación, comunicación HTTP con el backend y ejecución segura). Las capturas están en [`evidencias/`](evidencias/).
- [DOCUMENTACION_BOLA.md](DOCUMENTACION_BOLA.md): documentación del lenguaje BOLA de las fases 1 a 3 (propuesta y especificación, implementación de la gramática y pruebas con árbol sintáctico).
