package com.bola;

import org.antlr.v4.runtime.*;
import java.io.*;
import java.util.*;
import java.util.concurrent.*;

public class BolaInterpreter {

    private static final int MAX_CODIGO_CHARS = 65536;
    private static final long TIMEOUT_SEGUNDOS = 5;

    public static class SimboloDto {
        public final String nombre;
        public final String tipo;
        public final String valor;
        public final int linea;

        public SimboloDto(String nombre, String tipo, String valor, int linea) {
            this.nombre = nombre;
            this.tipo = tipo;
            this.valor = valor;
            this.linea = linea;
        }
    }

    public static class Resultado {
        public boolean exito;
        public List<String> salida = new ArrayList<>();
        public List<String> errores = new ArrayList<>();
        public List<SimboloDto> simbolos = new ArrayList<>();
        public int erroresSintacticos;
        public long tiempoMs;

        public String toJson() {
            StringBuilder json = new StringBuilder();
            json.append("{");
            json.append("\"exito\":").append(exito).append(",");
            json.append("\"erroresSintacticos\":").append(erroresSintacticos).append(",");
            json.append("\"tiempoMs\":").append(tiempoMs).append(",");
            json.append("\"salida\":").append(listaAJson(salida)).append(",");
            json.append("\"errores\":").append(listaAJson(errores)).append(",");
            json.append("\"simbolos\":").append(simbolosAJson(simbolos));
            json.append("}");
            return json.toString();
        }

        private String listaAJson(List<String> lista) {
            StringBuilder sb = new StringBuilder("[");
            for (int i = 0; i < lista.size(); i++) {
                if (i > 0) sb.append(",");
                sb.append(escaparJson(lista.get(i)));
            }
            sb.append("]");
            return sb.toString();
        }

        private String simbolosAJson(List<SimboloDto> lista) {
            StringBuilder sb = new StringBuilder("[");
            for (int i = 0; i < lista.size(); i++) {
                if (i > 0) sb.append(",");
                SimboloDto s = lista.get(i);
                sb.append("{")
                  .append("\"nombre\":").append(escaparJson(s.nombre)).append(",")
                  .append("\"tipo\":").append(escaparJson(s.tipo)).append(",")
                  .append("\"valor\":").append(escaparJson(s.valor)).append(",")
                  .append("\"linea\":").append(s.linea)
                  .append("}");
            }
            sb.append("]");
            return sb.toString();
        }

        private String escaparJson(String s) {
            if (s == null) return "null";
            StringBuilder out = new StringBuilder("\"");
            for (int i = 0; i < s.length(); i++) {
                char c = s.charAt(i);
                switch (c) {
                    case '\\': out.append("\\\\"); break;
                    case '"': out.append("\\\""); break;
                    case '\n': out.append("\\n"); break;
                    case '\r': out.append("\\r"); break;
                    case '\t': out.append("\\t"); break;
                    case '\b': out.append("\\b"); break;
                    case '\f': out.append("\\f"); break;
                    default:
                        if (c < 0x20) {
                            out.append(String.format("\\u%04x", (int) c));
                        } else {
                            out.append(c);
                        }
                }
            }
            out.append("\"");
            return out.toString();
        }
    }

    public Resultado ejecutar(String codigoFuente) {
        long inicio = System.currentTimeMillis();
        Resultado resultado = new Resultado();

        if (codigoFuente == null || codigoFuente.trim().isEmpty()) {
            resultado.exito = false;
            resultado.errores.add("El código fuente está vacío. Escribe un programa en BOLA para ejecutar.");
            resultado.tiempoMs = System.currentTimeMillis() - inicio;
            return resultado;
        }

        if (codigoFuente.length() > MAX_CODIGO_CHARS) {
            resultado.exito = false;
            resultado.errores.add("El programa excede el tamaño máximo permitido (" + MAX_CODIGO_CHARS + " caracteres).");
            resultado.tiempoMs = System.currentTimeMillis() - inicio;
            return resultado;
        }

        ExecutorService executor = Executors.newSingleThreadExecutor();
        Future<Resultado> future = executor.submit(() -> ejecutarInterno(codigoFuente));
        try {
            resultado = future.get(TIMEOUT_SEGUNDOS, TimeUnit.SECONDS);
        } catch (TimeoutException te) {
            future.cancel(true);
            resultado.exito = false;
            resultado.errores.add("Tiempo límite de ejecución excedido (" + TIMEOUT_SEGUNDOS + "s). Verifica ciclos infinitos.");
        } catch (Exception e) {
            resultado.exito = false;
            resultado.errores.add("Error interno del intérprete: " + e.getMessage());
        } finally {
            executor.shutdownNow();
        }

        resultado.tiempoMs = System.currentTimeMillis() - inicio;
        return resultado;
    }

    private static synchronized Resultado ejecutarInterno(String codigoFuente) {
        Resultado resultado = new Resultado();

        PrintStream originalOut = System.out;
        PrintStream originalErr = System.err;
        System.setOut(new PrintStream(OutputStream.nullOutputStream()));
        System.setErr(new PrintStream(OutputStream.nullOutputStream()));

        try {
            CharStream input = CharStreams.fromString(codigoFuente);
            BolaLexer lexer = new BolaLexer(input);

            lexer.removeErrorListeners();
            lexer.addErrorListener(new BaseErrorListener() {
                @Override
                public void syntaxError(Recognizer<?, ?> r, Object o, int line, int col,
                                        String msg, RecognitionException e) {
                    resultado.errores.add("Línea " + line + ":" + col + " - [ERROR LÉXICO] " + msg);
                }
            });

            CommonTokenStream tokens = new CommonTokenStream(lexer);
            BolaParser parser = new BolaParser(tokens);

            parser.removeErrorListeners();
            parser.addErrorListener(new BaseErrorListener() {
                @Override
                public void syntaxError(Recognizer<?, ?> r, Object o, int line, int col,
                                        String msg, RecognitionException e) {
                    resultado.errores.add("Línea " + line + ":" + col + " - [ERROR SINTÁCTICO] " + msg);
                }
            });

            BolaParser.ProgramaContext tree = parser.programa();
            resultado.erroresSintacticos = parser.getNumberOfSyntaxErrors();

            if (resultado.errores.isEmpty() && resultado.erroresSintacticos == 0) {
                BolaCustomVisitor visitor = new BolaCustomVisitor();
                visitor.visit(tree);

                resultado.salida.addAll(visitor.salidaPrograma);
                resultado.errores.addAll(visitor.erroresSemanticos);
                for (BolaCustomVisitor.Simbolo s : visitor.tablaSimbolos.values()) {
                    resultado.simbolos.add(new SimboloDto(
                            s.nombre,
                            s.tipo,
                            s.valor != null ? s.valor.toString() : "null",
                            s.linea
                    ));
                }
            }

            resultado.exito = resultado.errores.isEmpty() && resultado.erroresSintacticos == 0;

        } catch (Exception e) {
            resultado.exito = false;
            resultado.errores.add("Error interno del intérprete: " + e.getMessage());
        } finally {
            System.setOut(originalOut);
            System.setErr(originalErr);
        }

        return resultado;
    }
}
