package com.bola;

import java.awt.GraphicsEnvironment;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.antlr.v4.gui.Trees;
import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;

public class Main {

    private static final String EXTENSION = "bol";

    private static String getDirBase() {
        try {
            Path classpath = Paths.get(
                    Main.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            Path resolved = classpath.getParent().getParent().resolve("src/test/resources/");
            if (Files.isDirectory(resolved)) {
                return resolved.toString() + File.separator;
            }
        } catch (Exception ignored) {
        }
        return "src/test/resources/";
    }

    private static Path resolveInputFile(String dirBase, String file) {
        Path directPath = Paths.get(file);
        if (Files.exists(directPath)) {
            return directPath;
        }
        return Paths.get(dirBase, file);
    }

    public static void main(String[] args) throws IOException {
        String DIRBASE = getDirBase();
        String[] files = args.length == 0 ? new String[] { "bosque_valido." + EXTENSION } : args;

        BolaInterpreter interpreter = new BolaInterpreter();

        for (String file : files) {
            System.out.println("=== EJECUCIÓN BOLA: " + file + " ===");

            Path inputPath = resolveInputFile(DIRBASE, file);
            if (!Files.exists(inputPath)) {
                System.err.println("[ERROR] No se encontró el archivo: " + inputPath.toAbsolutePath());
                continue;
            }

            String source = Files.readString(inputPath, StandardCharsets.UTF_8);

            // Generar árbol visual si hay entorno gráfico y dependencia disponible
            if (!GraphicsEnvironment.isHeadless()) {
                try {
                    CharStream in = CharStreams.fromString(source);
                    BolaLexer lexer = new BolaLexer(in);
                    lexer.removeErrorListeners();
                    CommonTokenStream tokens = new CommonTokenStream(lexer);
                    BolaParser parser = new BolaParser(tokens);
                    parser.removeErrorListeners();
                    BolaParser.ProgramaContext tree = parser.programa();
                    Trees.inspect(tree, parser);
                } catch (Throwable ignored) {
                    // Ignorar si no hay GUI o falta librería visual en el classpath
                }
            }

            // Ejecutar programa mostrando solo la salida real y errores (sin recorrido verbose)
            BolaInterpreter.Resultado resultado = interpreter.ejecutar(source);

            for (String linea : resultado.salida) {
                System.out.println(linea);
            }

            if (!resultado.errores.isEmpty()) {
                for (String err : resultado.errores) {
                    System.err.println(err);
                }
            }

            if (resultado.salida.isEmpty() && resultado.errores.isEmpty()) {
                System.out.println("(Programa ejecutado sin salida)");
            }

            System.out.println();
        }
    }
}
