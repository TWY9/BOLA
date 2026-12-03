// =========================================================
// EJEMPLOS REALES DEL LENGUAJE BOLA (Compatibles con Bola.g4)
// =========================================================

const EJEMPLOS_PRESET = {
  demo_inicial: `nivel "Bosque de las Sombras" _|
    escenario "Camino principal" :D
    ent vida -> 100 :D
    dec velocidad -> 2.5 :D
    cad jugador -> "Explorador" :D
    ent monedas -> 0 :D

    obstaculo "Roca grande" en -| 4, 6 |- :D
    recompensa "Moneda dorada" en -| 9, 3 |- :D

    vida > 50 ? _|
        << "Camino seguro para " + jugador, vida :D
    |_ vida > 0 ?? _|
        << "Jugador herido" :D
    |_ ?! _|
        << "Fin de partida" :D
    |_

    monedas < 3 ~ _|
        monedas -> monedas + 1 :D
        << "Moneda recolectada:", monedas :D
    |_

    evento "Abrir portal" cuando monedas >= 3 && vida > 0 _|
        << "Portal desbloqueado con exito!" :D
    |_
|_`,

  precedencia: `nivel "Prueba Expresiones" _|
    ent vida -> 60 :D
    ent monedas -> 5 :D
    ent herido -> 0 :D

    ent a -> 2 + 3 * 4 ^ 2 :D
    ent b -> 2 ^ 3 ^ 2 :D
    ent d -> Xx 2 + 3 xX * 4 :D
    ent res -> 10 / 2 + 5 * 3 - 4 :D

    << "2 + 3 * 4 ^ 2 =", a :D
    << "2 ^ 3 ^ 2 =", b :D
    << "Xx 2 + 3 xX * 4 =", d :D
    << "Resultado =", res :D

    vida >= 50 && monedas > 2 || !herido ? _|
        << "Condicion compuesta: VERDADERA" :D
    |_ vida > 0 ?? _|
        << "Condicion secundaria" :D
    |_ ?! _|
        << "Condicion falsa" :D
    |_
|_`,

  ciclos_eventos: `nivel "Ciclos y Anidados" _|
    ent vidas -> 3 :D
    ent puntos -> 150 :D
    dec energia -> 1.5 :D

    puntos -> puntos + 50 * 2 :D

    vidas > 0 ? _|
        puntos >= 200 ? _|
            << "Rango S alcanzado! Puntos:", puntos :D
        |_ puntos >= 100 ?? _|
            << "Rango A alcanzado" :D
        |_ ?! _|
            << "Rango inicial" :D
        |_
    |_ vidas == 0 ?? _|
        << "Ultima oportunidad" :D
    |_ ?! _|
        << "Sin vidas" :D
    |_

    !~ _|
        energia -> energia + 1.0 :D
        << "Recargando energia:", energia :D
    |_ energia < 3.5 ~ :D
|_`,

  error_semantico: `nivel "Demo Errores Semanticos" _|
    ent vida -> 100 :D
    cad nombre -> "Guerrero" :D

    // Variable no declarada
    monedas -> 50 :D

    // Incompatibilidad de tipos (cad a ent)
    ent nivelNumero -> "Nivel Uno" :D

    // Division entre cero
    ent ratio -> 100 / 0 :D

    // Coordenada no numerica
    obstaculo "Trampa" en -| "izquierda", 10 |- :D
|_`,

  error_sintactico: `nivel "Demo Error Sintactico" _|
    // Falta el terminador :D al final de la instruccion
    ent vida -> 100
    << vida :D
|_`
};

// =========================================================
// LECCIONES DEL MÓDULO 2 (TUTORIAL INTERACTIVO)
// =========================================================

const LECCIONES = [
  {
    titulo: "Introducción y Sintaxis Básica",
    subtitulo: "Cómo se estructura un programa en BOLA, delimitadores propios y comentarios.",
    html: `
      <p>Todo programa en <strong>BOLA</strong> define uno o más niveles de videojuego usando la palabra reservada <code>nivel</code>. A diferencia de otros lenguajes, BOLA utiliza delimitadores propios y expresivos:</p>
      <table class="lesson-table">
        <thead><tr><th>Elemento</th><th>Símbolo en BOLA</th><th>Equivalente común</th></tr></thead>
        <tbody>
          <tr><td>Inicio / fin de bloque</td><td><code>_|</code> ... <code>|_</code></td><td>Llaves <code>{ }</code></td></tr>
          <tr><td>Fin de instrucción</td><td><code>:D</code> o <code>;D</code></td><td>Punto y coma <code>;</code></td></tr>
          <tr><td>Agrupación de expresiones</td><td><code>Xx</code> ... <code>xX</code></td><td>Paréntesis <code>( )</code></td></tr>
          <tr><td>Coordenadas</td><td><code>-| x, y |-</code></td><td>Pares ordenados</td></tr>
          <tr><td>Comentarios</td><td><code>// línea</code> y <code>/* bloque */</code></td><td>Comentarios estándar</td></tr>
        </tbody>
      </table>
      <h3>Primer programa en BOLA</h3>
      <p>Observa cómo se abre un nivel, se configura un escenario y se imprime un mensaje con <code>&lt;&lt;</code>:</p>
    `,
    ejemplos: [
      {
        titulo: "Hola Mundo en BOLA",
        codigo: `nivel "Mi Primer Nivel" _|
    // Configuracion inicial del mundo
    escenario "Pradera Inicial" :D
    << "Bienvenido al mundo de BOLA!" :D
|_`
      }
    ]
  },
  {
    titulo: "Tipos de Datos y Variables",
    subtitulo: "Declaración de variables enteras (ent), decimales (dec) y de texto (cad).",
    html: `
      <p>BOLA maneja tres tipos de datos primitivos validados semánticamente por el Visitor:</p>
      <table class="lesson-table">
        <thead><tr><th>Tipo</th><th>Descripción</th><th>Ejemplos válidos</th></tr></thead>
        <tbody>
          <tr><td><code>ent</code></td><td>Números enteros (vidas, monedas, puntos)</td><td><code>100</code>, <code>0</code>, <code>-15</code></td></tr>
          <tr><td><code>dec</code></td><td>Números con punto decimal (velocidad, gravedad)</td><td><code>2.5</code>, <code>9.81</code>, <code>0.75</code></td></tr>
          <tr><td><code>cad</code></td><td>Cadenas de texto entre comillas dobles</td><td><code>"Heroe"</code>, <code>"Bosque"</code></td></tr>
        </tbody>
      </table>
      <p>Los identificadores deben comenzar con una letra y pueden contener letras o dígitos (por ejemplo: <code>vida2</code>, <code>puntosTotales</code>). Además, BOLA permite promoción implícita de <code>ent</code> hacia <code>dec</code>, pero prohíbe mezclar texto con números al asignar.</p>
    `,
    ejemplos: [
      {
        titulo: "Declaración de variables",
        codigo: `nivel "Tipos de Datos" _|
    ent vidas -> 3 :D
    dec gravedad -> 9.8 :D
    cad heroe -> "Caballero" :D
    ent sinInicializar :D

    << "Heroe:", heroe :D
    << "Vidas:", vidas, "Gravedad:", gravedad :D
|_`
      }
    ]
  },
  {
    titulo: "Asignaciones y Operadores",
    subtitulo: "Modificación de variables con -> o = y operaciones aritméticas.",
    html: `
      <p>Para asignar un valor a una variable declarada se usa el operador <code>-&gt;</code> (recomendado) o <code>=</code>.</p>
      <p>Los operadores aritméticos disponibles son suma (<code>+</code>), resta (<code>-</code>), multiplicación (<code>*</code>), división (<code>/</code>) y potencia (<code>^</code>). Para cadenas de texto (<code>cad</code>), el operador <code>+</code> funciona como concatenación.</p>
      <table class="lesson-table">
        <thead><tr><th>Precedencia</th><th>Operadores</th><th>Asociatividad</th></tr></thead>
        <tbody>
          <tr><td>Mayor</td><td><code>^</code> (potencia)</td><td>Derecha</td></tr>
          <tr><td>Alta</td><td><code>-</code> (negativo), <code>!</code> (negación)</td><td>Derecha</td></tr>
          <tr><td>Media</td><td><code>*</code>, <code>/</code></td><td>Izquierda</td></tr>
          <tr><td>Baja</td><td><code>+</code>, <code>-</code></td><td>Izquierda</td></tr>
        </tbody>
      </table>
    `,
    ejemplos: [
      {
        titulo: "Asignaciones, potencia y concatenación",
        codigo: `nivel "Operadores Aritmeticos" _|
    ent puntos -> 100 :D
    dec bono -> 1.5 :D
    cad rango -> "Nivel " + 2 :D

    puntos -> puntos + 2 ^ 3 * 5 :D
    bono = bono * 2.0 :D

    << rango, "| Puntos:", puntos, "| Bono:", bono :D
|_`
      }
    ]
  },
  {
    titulo: "Expresiones Aritméticas y Lógicas",
    subtitulo: "Agrupación Xx ... xX, comparaciones y operadores lógicos &&, || y !.",
    html: `
      <p>Cuando necesitas alterar el orden de evaluación en BOLA, debes usar <code>Xx</code> y <code>xX</code> en lugar de paréntesis tradicionales.</p>
      <p>Para construir condiciones lógicas se utilizan los operadores relacionales (<code>&lt;</code>, <code>&lt;=</code>, <code>&gt;</code>, <code>&gt;=</code>, <code>==</code>, <code>!=</code>) y conectores lógicos (<code>&amp;&amp;</code>, <code>||</code>, <code>!</code>).</p>
    `,
    ejemplos: [
      {
        titulo: "Agrupación Xx xX y condiciones compuestas",
        codigo: `nivel "Expresiones y Logica" _|
    ent a -> Xx 2 + 3 xX * 4 :D
    ent b -> 2 + 3 * 4 :D
    ent energia -> 80 :D
    ent llave -> 1 :D

    << "Con Xx xX:", a, "Sin agrupacion:", b :D

    energia >= 50 && llave == 1 ? _|
        << "Acceso concedido al calabozo" :D
    |_ energia > 0 ?? _|
        << "Necesitas la llave o mas energia" :D
    |_ ?! _|
        << "Energia agotada" :D
    |_
|_`
      }
    ]
  },
  {
    titulo: "Estructuras de Decisión",
    subtitulo: "Condicional de tres caminos en BOLA: si (?), sino_si (??) y sino (?!).",
    html: `
      <p>En BOLA las condiciones se escriben <strong>antes</strong> del símbolo de decisión. La estructura contempla siempre los tres caminos: <code>?</code> (si), al menos un <code>??</code> (sino si) y <code>?!</code> (sino).</p>
      <p>Además, las estructuras de decisión se pueden anidar libremente dentro de cualquier bloque <code>_| ... |_</code>.</p>
    `,
    ejemplos: [
      {
        titulo: "Decisiones simples y anidadas",
        codigo: `nivel "Decisiones en BOLA" _|
    ent vida -> 75 :D
    ent escudo -> 1 :D

    vida > 50 ? _|
        escudo == 1 ? _|
            << "Estado optimo: vida alta y escudo activo" :D
        |_ escudo == 0 ?? _|
            << "Vida alta, pero sin escudo" :D
        |_ ?! _|
            << "Estado de escudo desconocido" :D
        |_
    |_ vida > 0 ?? _|
        << "Advertencia: poca vida" :D
    |_ ?! _|
        << "Derrota" :D
    |_
|_`
      }
    ]
  },
  {
    titulo: "Estructuras de Repetición",
    subtitulo: "Ciclo con condición previa (~) y ciclo con condición posterior (!~ ... ~).",
    html: `
      <p>BOLA ofrece dos ciclos:</p>
      <table class="lesson-table">
        <thead><tr><th>Tipo de ciclo</th><th>Sintaxis</th><th>Comportamiento</th></tr></thead>
        <tbody>
          <tr><td>Repetición previa</td><td><code>condición ~ _| sentencias |_</code></td><td>Evalúa la condición antes de cada iteración (similar a <code>while</code>).</td></tr>
          <tr><td>Repetición posterior</td><td><code>!~ _| sentencias |_ condición ~ :D</code></td><td>Ejecuta el bloque al menos una vez y evalúa al final (similar a <code>do-while</code>).</td></tr>
        </tbody>
      </table>
    `,
    ejemplos: [
      {
        titulo: "Ciclos ~ y !~",
        codigo: `nivel "Repeticiones" _|
    ent monedas -> 0 :D
    ent intentos -> 0 :D

    monedas < 3 ~ _|
        monedas -> monedas + 1 :D
        << "Moneda recolectada:", monedas :D
    |_

    !~ _|
        intentos -> intentos + 1 :D
        << "Intento ejecutado #", intentos :D
    |_ intentos < 2 ~ :D
|_`
      }
    ]
  },
  {
    titulo: "Salida y Entidades de Nivel",
    subtitulo: "Impresión con << y declaración de escenario, obstáculos, recompensas y eventos.",
    html: `
      <p>Para mostrar información al jugador o depurar valores se usa la instrucción de salida <code>&lt;&lt;</code> seguida de una o más expresiones separadas por coma. Cada <code>&lt;&lt;</code> produce una línea en la consola y los valores se separan con un espacio.</p>
      <p><strong>Entrada de datos:</strong> BOLA implementa únicamente la instrucción de salida <code>&lt;&lt;</code>; el lenguaje no cuenta con una instrucción de entrada (lectura de teclado). Los valores del nivel se definen directamente en el código mediante declaraciones y asignaciones.</p>
      <p>Para definir los elementos del nivel, BOLA provee instrucciones declarativas propias de videojuegos: <code>escenario</code>, <code>obstaculo ... en -| x, y |-</code>, <code>recompensa ... en -| x, y |-</code> y <code>evento ... cuando</code>.</p>
    `,
    ejemplos: [
      {
        titulo: "Escenario, coordenadas y evento",
        codigo: `nivel "Templo Perdido" _|
    escenario "Camara del Tesoro" :D
    ent llaves -> 2 :D
    ent trampaX -> 5 :D

    obstaculo "Foso de lava" en -| trampaX, 10 |- :D
    recompensa "Gema azul" en -| 12, 4 |- :D

    << "Nivel cargado correctamente. Llaves:", llaves :D

    evento "Activar Puente" cuando llaves >= 2 _|
        << "El puente secreto ha aparecido!" :D
    |_
|_`
      }
    ]
  }
];

// =========================================================
// ESTADO Y ELEMENTOS DEL DOM
// =========================================================

let leccionActual = 0;

const navLinks = document.querySelectorAll(".nav-link");
const views = document.querySelectorAll(".view");
const navLinksContainer = document.getElementById("navLinks");
const navToggle = document.getElementById("navToggle");

const codeEditor = document.getElementById("codeEditor");
const codeHighlight = document.getElementById("codeHighlight");
const lineNumbers = document.getElementById("lineNumbers");
const cursorPos = document.getElementById("cursorPos");
const currentFileName = document.getElementById("currentFileName");

const btnEjecutar = document.getElementById("btnEjecutar");
const presetSelect = document.getElementById("presetSelect");
const btnImportar = document.getElementById("btnImportar");
const btnExportar = document.getElementById("btnExportar");
const fileInput = document.getElementById("fileInput");
const btnLimpiarEditor = document.getElementById("btnLimpiarEditor");
const btnLimpiarConsola = document.getElementById("btnLimpiarConsola");

const consoleOutput = document.getElementById("consoleOutput");
const symbolsOutput = document.getElementById("symbolsOutput");
const symbolCount = document.getElementById("symbolCount");
const execMeta = document.getElementById("execMeta");

// =========================================================
// RESALTADO DE SINTAXIS PARA BOLA
// =========================================================

function escapeHtml(text) {
  return text
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;");
}

function resaltarBola(codigo) {
  let result = "";
  let i = 0;
  const len = codigo.length;

  const keywords = new Set(["nivel", "escenario", "obstaculo", "recompensa", "evento", "cuando", "en"]);
  const types = new Set(["ent", "dec", "cad"]);

  while (i < len) {
    // Comentario de línea
    if (codigo[i] === "/" && codigo[i + 1] === "/") {
      let end = codigo.indexOf("\n", i);
      if (end === -1) end = len;
      result += `<span class="tok-cmt">${escapeHtml(codigo.slice(i, end))}</span>`;
      i = end;
      continue;
    }

    // Comentario de bloque
    if (codigo[i] === "/" && codigo[i + 1] === "*") {
      let end = codigo.indexOf("*/", i + 2);
      end = end === -1 ? len : end + 2;
      result += `<span class="tok-cmt">${escapeHtml(codigo.slice(i, end))}</span>`;
      i = end;
      continue;
    }

    // Cadena
    if (codigo[i] === '"') {
      let j = i + 1;
      while (j < len && codigo[j] !== '"' && codigo[j] !== "\n") {
        if (codigo[j] === "\\") j++;
        j++;
      }
      if (j < len && codigo[j] === '"') j++;
      result += `<span class="tok-str">${escapeHtml(codigo.slice(i, j))}</span>`;
      i = j;
      continue;
    }

    // Delimitadores de 2 caracteres de BOLA
    const two = codigo.slice(i, i + 2);
    if ([":D", ";D", "_|", "|_", "-|", "|-", "Xx", "xX"].includes(two)) {
      result += `<span class="tok-delim">${escapeHtml(two)}</span>`;
      i += 2;
      continue;
    }

    // Operadores de 2 caracteres
    if (["->", "<<", "??", "?!", "!~", "&&", "||", "<=", ">=", "==", "!="].includes(two)) {
      result += `<span class="tok-op">${escapeHtml(two)}</span>`;
      i += 2;
      continue;
    }

    // Operadores de 1 caracter
    if ("?~+-*/^=<>!".includes(codigo[i])) {
      result += `<span class="tok-op">${escapeHtml(codigo[i])}</span>`;
      i++;
      continue;
    }

    // Números
    if (/[0-9]/.test(codigo[i])) {
      let j = i;
      while (j < len && /[0-9.]/.test(codigo[j])) j++;
      result += `<span class="tok-num">${escapeHtml(codigo.slice(i, j))}</span>`;
      i = j;
      continue;
    }

    // Identificadores y palabras reservadas
    if (/[a-zA-Z]/.test(codigo[i])) {
      let j = i;
      while (j < len && /[a-zA-Z0-9]/.test(codigo[j])) j++;
      const word = codigo.slice(i, j);
      if (keywords.has(word)) {
        result += `<span class="tok-kw">${escapeHtml(word)}</span>`;
      } else if (types.has(word)) {
        result += `<span class="tok-type">${escapeHtml(word)}</span>`;
      } else {
        result += escapeHtml(word);
      }
      i = j;
      continue;
    }

    result += escapeHtml(codigo[i]);
    i++;
  }

  if (codigo.endsWith("\n")) {
    result += " ";
  }
  return result;
}

// =========================================================
// NAVEGACIÓN ENTRE MÓDULOS
// =========================================================

function navegarA(ruta) {
  if (!["inicio", "tutorial", "editor"].includes(ruta)) {
    ruta = "inicio";
  }

  views.forEach((v) => v.classList.remove("active"));
  document.getElementById(`vista-${ruta}`).classList.add("active");

  navLinks.forEach((btn) => {
    btn.classList.toggle("active", btn.dataset.route === ruta);
  });

  navLinksContainer.classList.remove("open");
  window.location.hash = ruta;
  window.scrollTo({ top: 0, behavior: "smooth" });
}

document.querySelectorAll("[data-route]").forEach((el) => {
  el.addEventListener("click", (e) => {
    e.preventDefault();
    navegarA(el.dataset.route);
  });
});

navToggle.addEventListener("click", () => {
  navLinksContainer.classList.toggle("open");
});

window.addEventListener("hashchange", () => {
  const hash = window.location.hash.replace("#", "");
  if (hash) navegarA(hash);
});

// =========================================================
// MÓDULO 1: LANDING PAGE
// =========================================================

const heroSnippet = `nivel "Castillo BOLA" _|
    escenario "Entrada Norte" :D
    ent vida -> 100 :D
    cad heroe -> "Caballero" :D

    obstaculo "Puente roto" en -| 5, 8 |- :D

    vida > 50 ? _|
        << heroe + " avanza con vida:", vida :D
    |_ vida > 0 ?? _|
        << "Cuidado, vida baja" :D
    |_ ?! _|
        << "Fin del nivel" :D
    |_
|_`;

document.getElementById("heroExampleCode").innerHTML = resaltarBola(heroSnippet);
document.getElementById("btnProbarHero").addEventListener("click", () => {
  cargarEnEditor(heroSnippet, "castillo_bola.bol", true);
});

// =========================================================
// MÓDULO 2: TUTORIAL INTERACTIVO
// =========================================================

function renderTutorial() {
  const nav = document.getElementById("lessonNav");
  nav.innerHTML = "";
  LECCIONES.forEach((lec, idx) => {
    const btn = document.createElement("button");
    btn.className = `lesson-item ${idx === leccionActual ? "active" : ""}`;
    btn.innerHTML = `<span class="lesson-num">${idx + 1}</span><span>${lec.titulo}</span>`;
    btn.addEventListener("click", () => {
      leccionActual = idx;
      renderTutorial();
    });
    nav.appendChild(btn);
  });

  const lec = LECCIONES[leccionActual];
  document.getElementById("lessonBadge").textContent = `Lección ${leccionActual + 1} de ${LECCIONES.length}`;
  document.getElementById("lessonTitle").textContent = lec.titulo;
  document.getElementById("lessonSubtitle").textContent = lec.subtitulo;

  const contentDiv = document.getElementById("lessonContent");
  contentDiv.innerHTML = lec.html;

  lec.ejemplos.forEach((ej, i) => {
    const box = document.createElement("div");
    box.className = "tutorial-example";
    box.innerHTML = `
      <div class="tutorial-example-head">
        <span>${ej.titulo}</span>
        <button class="btn-mini" data-ejemplo-idx="${i}">Probar código</button>
      </div>
      <pre>${resaltarBola(ej.codigo)}</pre>
    `;
    box.querySelector("button").addEventListener("click", () => {
      cargarEnEditor(ej.codigo, `leccion_${leccionActual + 1}.bol`, false);
    });
    contentDiv.appendChild(box);
  });

  const prevBtn = document.getElementById("btnPrevLesson");
  const nextBtn = document.getElementById("btnNextLesson");
  prevBtn.disabled = leccionActual === 0;
  prevBtn.style.opacity = leccionActual === 0 ? "0.45" : "1";
  nextBtn.textContent = leccionActual === LECCIONES.length - 1 ? "Ir al Editor" : "Siguiente";
}

document.getElementById("btnPrevLesson").addEventListener("click", () => {
  if (leccionActual > 0) {
    leccionActual--;
    renderTutorial();
  }
});

document.getElementById("btnNextLesson").addEventListener("click", () => {
  if (leccionActual < LECCIONES.length - 1) {
    leccionActual++;
    renderTutorial();
  } else {
    navegarA("editor");
  }
});

// =========================================================
// MÓDULO 3: EDITOR Y CONSOLA
// =========================================================

function actualizarEditorVisual() {
  const val = codeEditor.value;
  codeHighlight.innerHTML = resaltarBola(val);

  const totalLineas = val.split("\n").length;
  let nums = "";
  for (let i = 1; i <= totalLineas; i++) {
    nums += i + (i < totalLineas ? "\n" : "");
  }
  lineNumbers.textContent = nums || "1";
  actualizarCursor();
}

function actualizarCursor() {
  const pos = codeEditor.selectionStart || 0;
  const antes = codeEditor.value.slice(0, pos);
  const lineas = antes.split("\n");
  const ln = lineas.length;
  const col = lineas[lineas.length - 1].length + 1;
  cursorPos.textContent = `Ln ${ln}, Col ${col}`;
}

function sincronizarScroll() {
  codeHighlight.scrollTop = codeEditor.scrollTop;
  codeHighlight.scrollLeft = codeEditor.scrollLeft;
  lineNumbers.scrollTop = codeEditor.scrollTop;
}

codeEditor.addEventListener("input", actualizarEditorVisual);
codeEditor.addEventListener("scroll", sincronizarScroll);
codeEditor.addEventListener("click", actualizarCursor);
codeEditor.addEventListener("keyup", actualizarCursor);

codeEditor.addEventListener("keydown", (e) => {
  if (e.key === "Tab") {
    e.preventDefault();
    const start = codeEditor.selectionStart;
    const end = codeEditor.selectionEnd;
    codeEditor.value = codeEditor.value.substring(0, start) + "    " + codeEditor.value.substring(end);
    codeEditor.selectionStart = codeEditor.selectionEnd = start + 4;
    actualizarEditorVisual();
  } else if ((e.ctrlKey || e.metaKey) && e.key === "Enter") {
    e.preventDefault();
    ejecutarCodigo();
  }
});

function cargarEnEditor(codigo, nombreArchivo = "programa.bol", autoEjecutar = false) {
  codeEditor.value = codigo;
  currentFileName.textContent = nombreArchivo;
  actualizarEditorVisual();
  navegarA("editor");
  if (autoEjecutar) {
    ejecutarCodigo();
  } else {
    consoleOutput.innerHTML = `<div class="console-placeholder">Archivo <code>${escapeHtml(nombreArchivo)}</code> cargado. Presiona <strong>Ejecutar</strong> (o <code>Ctrl + Enter</code>) para analizar y ejecutar.</div>`;
    symbolsOutput.innerHTML = `<div class="console-placeholder">Ejecuta el programa actual para ver su Tabla de Símbolos.</div>`;
    symbolCount.textContent = "0";
    execMeta.textContent = "Listo para ejecutar";
    execMeta.className = "exec-meta";
  }
}

presetSelect.addEventListener("change", () => {
  const key = presetSelect.value;
  if (key && EJEMPLOS_PRESET[key]) {
    cargarEnEditor(EJEMPLOS_PRESET[key], `${key}.bol`, false);
    presetSelect.value = "";
  }
});

// Pestañas de la consola
document.querySelectorAll(".console-tab").forEach((tab) => {
  tab.addEventListener("click", () => {
    document.querySelectorAll(".console-tab").forEach((t) => t.classList.remove("active"));
    document.querySelectorAll(".console-body").forEach((b) => b.classList.remove("active"));
    tab.classList.add("active");
    document.getElementById(`tab-${tab.dataset.ctab}`).classList.add("active");
  });
});

// Importar y Exportar archivos .bol
btnImportar.addEventListener("click", () => fileInput.click());

fileInput.addEventListener("change", (e) => {
  const file = e.target.files[0];
  if (!file) return;
  if (!file.name.toLowerCase().endsWith(".bol")) {
    consoleOutput.innerHTML = `<div class="console-banner err">Solo se permiten archivos con extensión <code>.bol</code> (seleccionaste "${escapeHtml(file.name)}").</div>`;
    fileInput.value = "";
    return;
  }
  const reader = new FileReader();
  reader.onload = (ev) => {
    cargarEnEditor(ev.target.result, file.name, false);
    consoleOutput.innerHTML = `<div class="console-banner ok">Archivo "${escapeHtml(file.name)}" importado correctamente. Presiona <strong>Ejecutar</strong> para correrlo.</div>`;
  };
  reader.readAsText(file, "UTF-8");
  fileInput.value = "";
});

btnExportar.addEventListener("click", () => {
  let nombre = currentFileName.textContent.trim() || "programa.bol";
  if (!nombre.endsWith(".bol")) nombre += ".bol";
  const blob = new Blob([codeEditor.value], { type: "text/plain;charset=utf-8" });
  const url = URL.createObjectURL(blob);
  const a = document.createElement("a");
  a.href = url;
  a.download = nombre;
  document.body.appendChild(a);
  a.click();
  document.body.removeChild(a);
  URL.revokeObjectURL(url);
});

btnLimpiarEditor.addEventListener("click", () => {
  codeEditor.value = "";
  currentFileName.textContent = "nuevo.bol";
  actualizarEditorVisual();
  codeEditor.focus();
});

btnLimpiarConsola.addEventListener("click", () => {
  consoleOutput.innerHTML = `<div class="console-placeholder">Consola limpia. Presiona <strong>Ejecutar</strong> para correr tu programa.</div>`;
  symbolsOutput.innerHTML = `<div class="console-placeholder">Sin símbolos ejecutados.</div>`;
  symbolCount.textContent = "0";
  execMeta.textContent = "Listo para ejecutar";
  execMeta.className = "exec-meta";
});

// =========================================================
// COMUNICACIÓN HTTP CON BACKEND JAVA (/api/ejecutar)
// =========================================================

const ICONO_PLAY_SVG = `<svg class="icon" viewBox="0 0 24 24" fill="currentColor" aria-hidden="true"><polygon points="6 4 20 12 6 20 6 4"/></svg>`;

async function ejecutarCodigo() {
  const codigo = codeEditor.value;
  btnEjecutar.disabled = true;
  btnEjecutar.innerHTML = "<span>Ejecutando...</span>";
  execMeta.textContent = "Interpretando en Java...";
  execMeta.className = "exec-meta";

  try {
    const resp = await fetch("/api/ejecutar", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ codigo })
    });

    if (!resp.ok) {
      throw new Error(`HTTP ${resp.status}`);
    }

    const data = await resp.json();
    renderResultados(data);
  } catch (err) {
    execMeta.textContent = "Error de conexión";
    execMeta.className = "exec-meta err";
    consoleOutput.innerHTML = `
      <div class="console-banner err">
        No se pudo conectar con el servidor Java de BOLA (${escapeHtml(err.message)}).<br/>
        Asegúrate de haber iniciado <code>BolaServer</code> en el puerto 8080.
      </div>
    `;
  } finally {
    btnEjecutar.disabled = false;
    btnEjecutar.innerHTML = `${ICONO_PLAY_SVG}<span>Ejecutar</span>`;
  }
}

function renderResultados(data) {
  const salida = Array.isArray(data.salida) ? data.salida : [];
  const errores = Array.isArray(data.errores) ? data.errores : [];
  const simbolos = Array.isArray(data.simbolos) ? data.simbolos : [];
  const tiempo = data.tiempoMs !== undefined ? `${data.tiempoMs} ms` : "";

  let html = "";

  if (data.exito) {
    execMeta.textContent = `Ejecución exitosa · ${tiempo}`;
    execMeta.className = "exec-meta ok";
    html += `<div class="console-banner ok">Programa ejecutado correctamente sin errores (${tiempo}).</div>`;
  } else {
    execMeta.textContent = `${errores.length} error(es) · ${tiempo}`;
    execMeta.className = "exec-meta err";
    html += `<div class="console-banner err">Se detectaron ${errores.length} error(es) durante el análisis/ejecución:</div>`;
  }

  if (errores.length > 0) {
    errores.forEach((err) => {
      html += `<div class="error-item">${escapeHtml(err)}</div>`;
    });
  }

  if (salida.length > 0) {
    salida.forEach((linea) => {
      html += `<div class="console-line"><span class="prompt">&gt;</span>${escapeHtml(linea)}</div>`;
    });
  } else if (data.exito) {
    html += `<div class="console-placeholder">(El programa terminó correctamente sin instrucciones de salida &lt;&lt;)</div>`;
  }

  consoleOutput.innerHTML = html;

  // Renderizar Tabla de Símbolos
  symbolCount.textContent = simbolos.length;
  if (simbolos.length === 0) {
    symbolsOutput.innerHTML = `<div class="console-placeholder">No hay variables registradas en la Tabla de Símbolos.</div>`;
  } else {
    let tabla = `
      <table class="symbols-table">
        <thead>
          <tr><th>Identificador</th><th>Tipo</th><th>Valor final</th><th>Línea</th></tr>
        </thead>
        <tbody>
    `;
    simbolos.forEach((s) => {
      tabla += `
        <tr>
          <td>${escapeHtml(s.nombre)}</td>
          <td><span class="type-tag">${escapeHtml(s.tipo)}</span></td>
          <td>${escapeHtml(s.valor)}</td>
          <td>${s.linea}</td>
        </tr>
      `;
    });
    tabla += `</tbody></table>`;
    symbolsOutput.innerHTML = tabla;
  }
}

btnEjecutar.addEventListener("click", ejecutarCodigo);

async function verificarBackend() {
  const statusEl = document.getElementById("apiStatus");
  const dot = statusEl.querySelector(".status-dot");
  const label = statusEl.querySelector(".status-label");
  try {
    const res = await fetch("/api/salud");
    if (res.ok) {
      dot.className = "status-dot online";
      label.textContent = "Backend Java activo";
      return;
    }
  } catch (e) {
    // offline
  }
  dot.className = "status-dot offline";
  label.textContent = "Backend desconectado";
}

// =========================================================
// INICIALIZACIÓN
// =========================================================

// Leer la sección solicitada ANTES de cargar el ejemplo inicial, porque
// cargarEnEditor() navega al editor y cambia el hash de la URL.
const initialHash = window.location.hash.replace("#", "");

renderTutorial();
cargarEnEditor(EJEMPLOS_PRESET.demo_inicial, "bosque_valido.bol", false);
navegarA(initialHash || "inicio");
verificarBackend();

