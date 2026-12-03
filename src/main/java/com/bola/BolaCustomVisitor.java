package com.bola;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class BolaCustomVisitor extends BolaBaseVisitor<Object> {

    public static class Simbolo {
        public final String nombre;
        public final String tipo;
        public Object valor;
        public final int linea;

        public Simbolo(String nombre, String tipo, Object valor, int linea) {
            this.nombre = nombre;
            this.tipo = tipo;
            this.valor = valor;
            this.linea = linea;
        }

        @Override
        public String toString() {
            return "[" + tipo + "] " + nombre + " = " + valor + " (Línea " + linea + ")";
        }
    }

    public static class ResultadoSemantico {
        public final String tipo;
        public final Object valor;

        public ResultadoSemantico(String tipo, Object valor) {
            this.tipo = tipo;
            this.valor = valor;
        }

        @Override
        public String toString() {
            return valor != null ? valor.toString() : (tipo != null ? tipo : "null");
        }
    }

    public final Map<String, Simbolo> tablaSimbolos = new LinkedHashMap<>();
    public final List<String> erroresSemanticos = new ArrayList<>();
    public final List<String> salidaPrograma = new ArrayList<>();

    public void reportarError(int linea, String mensaje) {
        String err = "Línea " + linea + ": [ERROR SEMÁNTICO] " + mensaje;
        erroresSemanticos.add(err);
        System.err.println("  -> " + err);
    }

    public boolean tieneErrores() {
        return !erroresSemanticos.isEmpty();
    }

    public int totalErrores() {
        return erroresSemanticos.size();
    }

    @Override
    public Object visitPrograma(BolaParser.ProgramaContext ctx) {
        tablaSimbolos.clear();
        erroresSemanticos.clear();
        salidaPrograma.clear();
        System.out.println("\n[4] RECORRIDO CON VISITOR (Árbol Sintáctico y Semántica):");
        for (BolaParser.NivelContext nivel : ctx.nivel()) {
            visit(nivel);
        }

        System.out.println(">>> RESUMEN DEL ANÁLISIS SEMÁNTICO:");
        System.out.println("Variables registradas en la Tabla de Símbolos (" + tablaSimbolos.size() + "):");
        if (tablaSimbolos.isEmpty()) {
            System.out.println("  (Ninguna variable declarada)");
        } else {
            for (Simbolo s : tablaSimbolos.values()) {
                System.out.println("  * " + s);
            }
        }
        System.out.println("\nEstado semántico del archivo:");
        if (erroresSemanticos.isEmpty()) {
            System.out.println("  [✓] 0 errores semánticos. Todas las acciones, tipos y variables son válidos.");
        } else {
            System.out.println("  [✗] Se detectaron " + erroresSemanticos.size() + " errores semánticos:");
            for (String err : erroresSemanticos) {
                System.out.println("      - " + err);
            }
        }
        return null;
    }

    @Override
    public Object visitNivel(BolaParser.NivelContext ctx) {
        System.out.println("\n>>> Nivel identificado: " + ctx.CADENA_LIT().getText());
        return visit(ctx.bloque());
    }

    @Override
    public Object visitBloque(BolaParser.BloqueContext ctx) {
        for (BolaParser.SentenciaContext sent : ctx.sentencia()) {
            visit(sent);
        }
        return null;
    }

    @Override
    public Object visitSentencia(BolaParser.SentenciaContext ctx) {
        System.out.print("Linea " + ctx.getStart().getLine() + ": ");
        if (ctx.declaracion() != null) {
            System.out.println("Se identificó una declaración");
            return visit(ctx.declaracion());
        } else if (ctx.asignacion() != null) {
            System.out.println("Se identificó una asignación");
            return visit(ctx.asignacion());
        } else if (ctx.salida() != null) {
            System.out.println("Se identificó una salida (<<)");
            return visit(ctx.salida());
        } else if (ctx.decision() != null) {
            System.out.println("Se identificó una estructura de decisión (condicional ? / ?? / ?!)");
            return visit(ctx.decision());
        } else if (ctx.repeticion() != null) {
            System.out.println("Se identificó una repetición previa (~)");
            return visit(ctx.repeticion());
        } else if (ctx.repeticionPosterior() != null) {
            System.out.println("Se identificó una repetición posterior (!~ ... ~)");
            return visit(ctx.repeticionPosterior());
        } else if (ctx.escenario() != null) {
            System.out.println("Se identificó un escenario");
            return visit(ctx.escenario());
        } else if (ctx.obstaculo() != null) {
            System.out.println("Se identificó un obstáculo");
            return visit(ctx.obstaculo());
        } else if (ctx.recompensa() != null) {
            System.out.println("Se identificó una recompensa");
            return visit(ctx.recompensa());
        } else if (ctx.evento() != null) {
            System.out.println("Se identificó un evento");
            return visit(ctx.evento());
        }
        return null;
    }

    @Override
    public Object visitDeclaracion(BolaParser.DeclaracionContext ctx) {
        int linea = ctx.getStart().getLine();
        String tipo = ctx.tipo().getText();
        String id = ctx.ID().getText();

        if (tablaSimbolos.containsKey(id)) {
            Simbolo previo = tablaSimbolos.get(id);
            reportarError(linea, "Redeclaración de variable: '" + id + "' ya fue declarada previamente en la línea "
                    + previo.linea + ".");
        }

        Object valorEvaluado = null;
        if (ctx.expresion() != null) {
            Object resObj = visit(ctx.expresion());
            ResultadoSemantico res = aResultadoSemantico(resObj);
            valorEvaluado = res.valor;

            if (!sonTiposCompatibles(tipo, res.tipo)) {
                reportarError(linea,
                        "Incompatibilidad de tipos en declaración: No se puede asignar una expresión de tipo '"
                                + res.tipo + "' a la variable '" + id + "' de tipo '" + tipo + "'.");
            }
        }

        Simbolo nuevoSimbolo = new Simbolo(id, tipo, valorEvaluado, linea);
        tablaSimbolos.put(id, nuevoSimbolo);
        System.out.println(
                "Variable declarada: [" + tipo + "] " + id + (ctx.expresion() != null ? " = " + valorEvaluado : ""));
        return valorEvaluado;
    }

    @Override
    public Object visitAsignacion(BolaParser.AsignacionContext ctx) {
        int linea = ctx.getStart().getLine();
        String id = ctx.ID().getText();

        if (!tablaSimbolos.containsKey(id)) {
            reportarError(linea, "Asignación inválida: La variable '" + id + "' no ha sido declarada.");
            visit(ctx.expresion());
            return null;
        }

        Simbolo simbolo = tablaSimbolos.get(id);
        Object resObj = visit(ctx.expresion());
        ResultadoSemantico res = aResultadoSemantico(resObj);

        if (!sonTiposCompatibles(simbolo.tipo, res.tipo)) {
            reportarError(linea, "Incompatibilidad de tipos en asignación: No se puede asignar tipo '" + res.tipo
                    + "' a la variable '" + id + "' de tipo '" + simbolo.tipo + "'.");
        } else {
            simbolo.valor = res.valor;
        }

        System.out.println("Asignación: " + id + " = " + res.valor);
        return res.valor;
    }

    @Override
    public Object visitSalida(BolaParser.SalidaContext ctx) {
        System.out.println("Instrucción de salida (<<):");
        StringBuilder lineaSalida = new StringBuilder();
        for (BolaParser.ExpresionContext expr : ctx.expresion()) {
            Object resObj = visit(expr);
            ResultadoSemantico res = aResultadoSemantico(resObj);
            System.out.println("  -> " + res.valor + " (tipo: " + res.tipo + ")");
            if (lineaSalida.length() > 0) lineaSalida.append(" ");
            lineaSalida.append(res.valor != null ? res.valor.toString() : "null");
        }
        salidaPrograma.add(lineaSalida.toString());
        return null;
    }

    @Override
    public Object visitEscenario(BolaParser.EscenarioContext ctx) {
        System.out.println("Escenario configurado: " + ctx.CADENA_LIT().getText());
        return null;
    }

    @Override
    public Object visitObstaculo(BolaParser.ObstaculoContext ctx) {
        System.out.println("Obstáculo configurado: " + ctx.CADENA_LIT().getText());
        visit(ctx.coordenada());
        return null;
    }

    @Override
    public Object visitRecompensa(BolaParser.RecompensaContext ctx) {
        System.out.println("Recompensa configurada: " + ctx.CADENA_LIT().getText());
        visit(ctx.coordenada());
        return null;
    }

    @Override
    public Object visitCoordenada(BolaParser.CoordenadaContext ctx) {
        int linea = ctx.getStart().getLine();
        Object xObj = visit(ctx.expresion(0));
        Object yObj = visit(ctx.expresion(1));
        ResultadoSemantico x = aResultadoSemantico(xObj);
        ResultadoSemantico y = aResultadoSemantico(yObj);

        if ("cad".equals(x.tipo) || "cad".equals(y.tipo)) {
            reportarError(linea, "Las coordenadas deben ser numéricas ('ent' o 'dec'), no se permite tipo 'cad'.");
        }
        System.out.println("Ubicación en coordenadas: -| X=" + x.valor + ", Y=" + y.valor + " |-");
        return null;
    }

    @Override
    public Object visitEvento(BolaParser.EventoContext ctx) {
        int linea = ctx.getStart().getLine();
        System.out.println("Evento configurado: " + ctx.CADENA_LIT().getText());
        System.out.println("Condición del evento:");
        Object condObj = visit(ctx.expresion());
        ResultadoSemantico cond = aResultadoSemantico(condObj);
        if ("cad".equals(cond.tipo)) {
            reportarError(linea, "La condición del evento no puede ser de tipo 'cad'.");
        }
        if (esVerdadero(cond.valor)) {
            System.out.println("Cuerpo del evento:");
            visit(ctx.bloque());
        } else {
            System.out.println("Condición del evento no cumplida, cuerpo no ejecutado.");
        }
        return null;
    }

    @Override
    public Object visitDecision(BolaParser.DecisionContext ctx) {
        int linea = ctx.getStart().getLine();
        System.out.println("Se encontró una estructura if/elseIf/else (? / ?? / ?!)");

        System.out.println("Se encontró un si (?)");
        Object cond1Obj = visit(ctx.expresion(0));
        ResultadoSemantico cond1 = aResultadoSemantico(cond1Obj);
        if ("cad".equals(cond1.tipo)) {
            reportarError(linea, "La condición del 'si (?)' no puede ser de tipo 'cad'.");
        }

        boolean cond1True = esVerdadero(cond1.valor);
        if (cond1True) {
            System.out.println("Se ejecutó el bloque si (?)");
            visit(ctx.bloque(0));
            return null;
        }

        int numSinoSi = ctx.expresion().size() - 1;
        for (int i = 0; i < numSinoSi; i++) {
            System.out.println("Se encontró un sino_si (??)");
            Object condSinoSiObj = visit(ctx.expresion(i + 1));
            ResultadoSemantico condSinoSi = aResultadoSemantico(condSinoSiObj);
            if ("cad".equals(condSinoSi.tipo)) {
                reportarError(linea, "La condición del 'sino_si (??)' no puede ser de tipo 'cad'.");
            }
            if (esVerdadero(condSinoSi.valor)) {
                System.out.println("Se ejecutó el bloque sino_si (??)");
                visit(ctx.bloque(i + 1));
                return null;
            }
        }

        int idxSino = ctx.bloque().size() - 1;
        System.out.println("Se encontró un sino (?!)");
        System.out.println("Se ejecutó el bloque sino (?!)");
        visit(ctx.bloque(idxSino));
        return null;
    }

    @Override
    public Object visitRepeticion(BolaParser.RepeticionContext ctx) {
        int linea = ctx.getStart().getLine();
        System.out.println("Iniciando repetición previa (~)");
        int iteraciones = 0;
        while (iteraciones < 10000) {
            // Control de ejecución segura: detener si el servidor canceló la ejecución por timeout
            if (Thread.currentThread().isInterrupted()) break;
            int erroresAntes = erroresSemanticos.size();
            System.out.println("Condición de la repetición:");
            Object condObj = visit(ctx.expresion());
            ResultadoSemantico cond = aResultadoSemantico(condObj);
            if ("cad".equals(cond.tipo)) {
                reportarError(linea, "La condición del ciclo '~' no puede ser de tipo 'cad'.");
                break;
            }
            if (erroresSemanticos.size() > erroresAntes) break;
            if (!esVerdadero(cond.valor)) break;
            System.out.println("Cuerpo de la repetición:");
            visit(ctx.bloque());
            if (erroresSemanticos.size() > erroresAntes) break;
            iteraciones++;
        }
        if (iteraciones >= 10000) {
            reportarError(linea, "Límite de iteraciones alcanzado en el ciclo '~'.");
        }
        return null;
    }

    @Override
    public Object visitRepeticionPosterior(BolaParser.RepeticionPosteriorContext ctx) {
        int linea = ctx.getStart().getLine();
        System.out.println("Iniciando repetición posterior (!~ ... ~)");
        int iteraciones = 0;
        do {
            // Control de ejecución segura: detener si el servidor canceló la ejecución por timeout
            if (Thread.currentThread().isInterrupted()) break;
            int erroresAntes = erroresSemanticos.size();
            System.out.println("Cuerpo de la repetición posterior:");
            visit(ctx.bloque());
            iteraciones++;
            if (erroresSemanticos.size() > erroresAntes) break;
            System.out.println("Condición de la repetición posterior:");
            Object condObj = visit(ctx.expresion());
            ResultadoSemantico cond = aResultadoSemantico(condObj);
            if ("cad".equals(cond.tipo)) {
                reportarError(linea, "La condición del ciclo posterior '!~' no puede ser de tipo 'cad'.");
                break;
            }
            if (erroresSemanticos.size() > erroresAntes) break;
            if (!esVerdadero(cond.valor)) break;
        } while (iteraciones < 10000);
        if (iteraciones >= 10000) {
            reportarError(linea, "Límite de iteraciones alcanzado en el ciclo posterior '!~'.");
        }
        return null;
    }

    @Override
    public Object visitExprAgrupacion(BolaParser.ExprAgrupacionContext ctx) {
        System.out.println("Se encontró una expresión entre paréntesis (Xx ... xX)");
        return visit(ctx.expresion());
    }

    @Override
    public Object visitExprPotencia(BolaParser.ExprPotenciaContext ctx) {
        int linea = ctx.getStart().getLine();
        ResultadoSemantico izq = aResultadoSemantico(visit(ctx.expresion(0)));
        ResultadoSemantico der = aResultadoSemantico(visit(ctx.expresion(1)));

        if ("cad".equals(izq.tipo) || "cad".equals(der.tipo)) {
            reportarError(linea, "El operador de potencia '^' no es aplicable a operandos de tipo 'cad'.");
            return new ResultadoSemantico("error", 0);
        }

        double a = aNumero(izq.valor);
        double b = aNumero(der.valor);
        double res = Math.pow(a, b);
        return crearResultadoNumerico("dec".equals(izq.tipo) || "dec".equals(der.tipo), res);
    }

    @Override
    public Object visitExprUnaria(BolaParser.ExprUnariaContext ctx) {
        int linea = ctx.getStart().getLine();
        ResultadoSemantico val = aResultadoSemantico(visit(ctx.expresion()));
        if (ctx.op.getType() == BolaParser.MENOS) {
            if ("cad".equals(val.tipo)) {
                reportarError(linea, "Operador unario '-' no aplicable a tipo 'cad'.");
                return new ResultadoSemantico("error", 0);
            }
            return crearResultadoNumerico("dec".equals(val.tipo), -aNumero(val.valor));
        } else if (ctx.op.getType() == BolaParser.NO) {
            if ("cad".equals(val.tipo)) {
                reportarError(linea, "Operador lógico '!' no aplicable a tipo 'cad'.");
            }
            boolean res = !esVerdadero(val.valor);
            System.out.println(res ? "true" : "false");
            return new ResultadoSemantico("bool", res);
        }
        return new ResultadoSemantico("error", 0);
    }

    @Override
    public Object visitExprMulDiv(BolaParser.ExprMulDivContext ctx) {
        int linea = ctx.getStart().getLine();
        ResultadoSemantico izq = aResultadoSemantico(visit(ctx.expresion(0)));
        ResultadoSemantico der = aResultadoSemantico(visit(ctx.expresion(1)));
        String op = ctx.op.getText();

        if ("cad".equals(izq.tipo) || "cad".equals(der.tipo)) {
            reportarError(linea, "El operador aritmético '" + op + "' no es aplicable a operandos de tipo 'cad'.");
            return new ResultadoSemantico("error", 0);
        }

        double a = aNumero(izq.valor);
        double b = aNumero(der.valor);
        boolean esDec = "dec".equals(izq.tipo) || "dec".equals(der.tipo);

        if (ctx.op.getType() == BolaParser.POR) {
            return crearResultadoNumerico(esDec, a * b);
        } else {
            if (b == 0.0) {
                reportarError(linea, "División entre cero detectada en la expresión.");
                return new ResultadoSemantico(esDec ? "dec" : "ent", 0);
            }
            return crearResultadoNumerico(esDec, a / b);
        }
    }

    @Override
    public Object visitExprSumaResta(BolaParser.ExprSumaRestaContext ctx) {
        int linea = ctx.getStart().getLine();
        ResultadoSemantico izq = aResultadoSemantico(visit(ctx.expresion(0)));
        ResultadoSemantico der = aResultadoSemantico(visit(ctx.expresion(1)));

        if (ctx.op.getType() == BolaParser.MAS) {
            if ("cad".equals(izq.tipo) || "cad".equals(der.tipo)) {
                String resStr = String.valueOf(izq.valor) + String.valueOf(der.valor);
                return new ResultadoSemantico("cad", resStr);
            }
            double a = aNumero(izq.valor);
            double b = aNumero(der.valor);
            boolean esDec = "dec".equals(izq.tipo) || "dec".equals(der.tipo);
            return crearResultadoNumerico(esDec, a + b);
        } else {
            if ("cad".equals(izq.tipo) || "cad".equals(der.tipo)) {
                reportarError(linea, "El operador aritmético '-' no es aplicable a operandos de tipo 'cad'.");
                return new ResultadoSemantico("error", 0);
            }
            double a = aNumero(izq.valor);
            double b = aNumero(der.valor);
            boolean esDec = "dec".equals(izq.tipo) || "dec".equals(der.tipo);
            return crearResultadoNumerico(esDec, a - b);
        }
    }

    private ResultadoSemantico crearResultadoNumerico(boolean esDec, double valor) {
        if (esDec) {
            return new ResultadoSemantico("dec", valor);
        }
        return new ResultadoSemantico("ent", (int) valor);
    }

    @Override
    public Object visitExprComparacion(BolaParser.ExprComparacionContext ctx) {
        int linea = ctx.getStart().getLine();
        ResultadoSemantico izq = aResultadoSemantico(visit(ctx.expresion(0)));
        ResultadoSemantico der = aResultadoSemantico(visit(ctx.expresion(1)));

        if ("cad".equals(izq.tipo) || "cad".equals(der.tipo)) {
            reportarError(linea,
                    "Operador relacional '" + ctx.op.getText() + "' no permite comparar operandos de tipo 'cad'.");
            return new ResultadoSemantico("bool", false);
        }

        double a = aNumero(izq.valor);
        double b = aNumero(der.valor);
        boolean res = false;
        switch (ctx.op.getType()) {
            case BolaParser.MENOR:
                res = a < b;
                break;
            case BolaParser.MENOR_IGUAL:
                res = a <= b;
                break;
            case BolaParser.MAYOR:
                res = a > b;
                break;
            case BolaParser.MAYOR_IGUAL:
                res = a >= b;
                break;
        }
        System.out.println(res ? "true" : "false");
        return new ResultadoSemantico("bool", res);
    }

    @Override
    public Object visitExprIgualdad(BolaParser.ExprIgualdadContext ctx) {
        ResultadoSemantico izq = aResultadoSemantico(visit(ctx.expresion(0)));
        ResultadoSemantico der = aResultadoSemantico(visit(ctx.expresion(1)));
        boolean res = false;
        if (izq.valor != null && der.valor != null) {
            if (("ent".equals(izq.tipo) || "dec".equals(izq.tipo))
                    && ("ent".equals(der.tipo) || "dec".equals(der.tipo))) {
                res = aNumero(izq.valor) == aNumero(der.valor);
            } else {
                res = izq.valor.equals(der.valor);
            }
        } else {
            res = (izq.valor == der.valor);
        }
        if (ctx.op.getType() == BolaParser.DIFERENTE) {
            res = !res;
        }
        System.out.println(res ? "true" : "false");
        return new ResultadoSemantico("bool", res);
    }

    @Override
    public Object visitExprConjuncion(BolaParser.ExprConjuncionContext ctx) {
        int linea = ctx.getStart().getLine();
        ResultadoSemantico izq = aResultadoSemantico(visit(ctx.expresion(0)));
        ResultadoSemantico der = aResultadoSemantico(visit(ctx.expresion(1)));
        if ("cad".equals(izq.tipo) || "cad".equals(der.tipo)) {
            reportarError(linea, "El operador lógico '&&' no es aplicable a tipo 'cad'.");
        }
        boolean res = esVerdadero(izq.valor) && esVerdadero(der.valor);
        System.out.println(res ? "true" : "false");
        return new ResultadoSemantico("bool", res);
    }

    @Override
    public Object visitExprDisyuncion(BolaParser.ExprDisyuncionContext ctx) {
        int linea = ctx.getStart().getLine();
        ResultadoSemantico izq = aResultadoSemantico(visit(ctx.expresion(0)));
        ResultadoSemantico der = aResultadoSemantico(visit(ctx.expresion(1)));
        if ("cad".equals(izq.tipo) || "cad".equals(der.tipo)) {
            reportarError(linea, "El operador lógico '||' no es aplicable a tipo 'cad'.");
        }
        boolean res = esVerdadero(izq.valor) || esVerdadero(der.valor);
        System.out.println(res ? "true" : "false");
        return new ResultadoSemantico("bool", res);
    }

    @Override
    public Object visitExprLiteral(BolaParser.ExprLiteralContext ctx) {
        return visit(ctx.literal());
    }

    @Override
    public Object visitExprIdentificador(BolaParser.ExprIdentificadorContext ctx) {
        int linea = ctx.getStart().getLine();
        String id = ctx.ID().getText();
        if (!tablaSimbolos.containsKey(id)) {
            reportarError(linea, "Variable no declarada: '" + id + "'.");
            return new ResultadoSemantico("error", 0);
        }
        Simbolo s = tablaSimbolos.get(id);
        System.out.println("Se encontró un identificador: " + id + " (tipo: " + s.tipo + ")");
        return new ResultadoSemantico(s.tipo, s.valor != null ? s.valor : (s.tipo.equals("cad") ? "" : 0));
    }

    @Override
    public Object visitLiteral(BolaParser.LiteralContext ctx) {
        if (ctx.ENTERO_LIT() != null) {
            int val = Integer.parseInt(ctx.ENTERO_LIT().getText());
            System.out.println("Se encontró un entero: " + val);
            return new ResultadoSemantico("ent", val);
        } else if (ctx.DECIMAL_LIT() != null) {
            double val = Double.parseDouble(ctx.DECIMAL_LIT().getText());
            System.out.println("Se encontró un decimal: " + val);
            return new ResultadoSemantico("dec", val);
        } else if (ctx.CADENA_LIT() != null) {
            String txt = ctx.CADENA_LIT().getText();
            if (txt.startsWith("\"") && txt.endsWith("\"")) {
                txt = txt.substring(1, txt.length() - 1);
            }
            System.out.println("Se encontró una cadena: \"" + txt + "\"");
            return new ResultadoSemantico("cad", txt);
        }
        return new ResultadoSemantico("error", null);
    }

    private ResultadoSemantico aResultadoSemantico(Object obj) {
        if (obj instanceof ResultadoSemantico) {
            return (ResultadoSemantico) obj;
        }
        if (obj instanceof Integer) {
            return new ResultadoSemantico("ent", obj);
        }
        if (obj instanceof Double || obj instanceof Float) {
            return new ResultadoSemantico("dec", obj);
        }
        if (obj instanceof String) {
            return new ResultadoSemantico("cad", obj);
        }
        if (obj instanceof Boolean) {
            return new ResultadoSemantico("bool", obj);
        }
        return new ResultadoSemantico("error", obj);
    }

    private double aNumero(Object val) {
        if (val instanceof Number) {
            return ((Number) val).doubleValue();
        }
        return 0.0;
    }

    private boolean sonTiposCompatibles(String tipoDestino, String tipoOrigen) {
        if (tipoDestino == null || tipoOrigen == null)
            return false;
        if (tipoDestino.equals(tipoOrigen))
            return true;
        if ("dec".equals(tipoDestino) && "ent".equals(tipoOrigen))
            return true;
        return false;
    }

    private boolean esVerdadero(Object obj) {
        if (obj == null)
            return false;
        if (obj instanceof Boolean)
            return (Boolean) obj;
        if (obj instanceof Number)
            return ((Number) obj).doubleValue() != 0;
        return false;
    }
}
