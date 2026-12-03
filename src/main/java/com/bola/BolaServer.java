package com.bola;

import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.Executors;

public class BolaServer {

    private static final int DEFAULT_PORT = 8080;
    private static final BolaInterpreter interpreter = new BolaInterpreter();

    public static void main(String[] args) throws IOException {
        int port = DEFAULT_PORT;
        if (args.length > 0) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException ignored) {
            }
        } else if (System.getenv("PORT") != null) {
            try {
                port = Integer.parseInt(System.getenv("PORT"));
            } catch (NumberFormatException ignored) {
            }
        }

        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/api/ejecutar", BolaServer::handleEjecutar);
        server.createContext("/api/salud", BolaServer::handleSalud);
        server.createContext("/", BolaServer::handleStatic);
        server.setExecutor(Executors.newFixedThreadPool(8));
        server.start();

        System.out.println("=======================================================");
        System.out.println("  Plataforma Web BOLA iniciada correctamente");
        System.out.println("  URL Local: http://localhost:" + port);
        System.out.println("  API REST:  POST http://localhost:" + port + "/api/ejecutar");
        System.out.println("  Presiona Ctrl+C para detener el servidor.");
        System.out.println("=======================================================");
    }

    private static void addCorsHeaders(Headers headers) {
        headers.set("Access-Control-Allow-Origin", "*");
        headers.set("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        headers.set("Access-Control-Allow-Headers", "Content-Type");
    }

    private static void handleSalud(HttpExchange exchange) throws IOException {
        addCorsHeaders(exchange.getResponseHeaders());
        if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(204, -1);
            return;
        }
        sendJson(exchange, 200, "{\"status\":\"ok\",\"lenguaje\":\"BOLA\",\"motor\":\"ANTLR4 + BolaCustomVisitor\"}");
    }

    private static void handleEjecutar(HttpExchange exchange) throws IOException {
        addCorsHeaders(exchange.getResponseHeaders());
        String method = exchange.getRequestMethod();

        if ("OPTIONS".equalsIgnoreCase(method)) {
            exchange.sendResponseHeaders(204, -1);
            return;
        }

        if (!"POST".equalsIgnoreCase(method)) {
            sendJson(exchange, 405, "{\"exito\":false,\"errores\":[\"Método no permitido. Usa POST.\"],\"salida\":[],\"simbolos\":[]}");
            return;
        }

        String body = readBody(exchange.getRequestBody());
        String codigo = extractCodigoFromJson(body);
        if (codigo == null) {
            sendJson(exchange, 400, "{\"exito\":false,\"errores\":[\"Solicitud JSON inválida. Se esperaba el campo 'codigo'.\"],\"salida\":[],\"simbolos\":[]}");
            return;
        }

        BolaInterpreter.Resultado resultado = interpreter.ejecutar(codigo);
        sendJson(exchange, 200, resultado.toJson());
    }

    private static void handleStatic(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod()) && !"HEAD".equalsIgnoreCase(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(405, -1);
            return;
        }

        String path = exchange.getRequestURI().getPath();
        if (path == null || path.equals("/") || path.isEmpty()) {
            path = "/index.html";
        }
        if (path.contains("..")) {
            exchange.sendResponseHeaders(403, -1);
            return;
        }

        String relativePath = path.startsWith("/") ? path.substring(1) : path;
        byte[] content = loadStaticResource(relativePath);
        if (content == null && !relativePath.contains(".")) {
            relativePath = "index.html";
            content = loadStaticResource(relativePath);
        }

        if (content == null) {
            byte[] notFound = "404 - Recurso no encontrado".getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=UTF-8");
            exchange.sendResponseHeaders(404, notFound.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(notFound);
            }
            return;
        }

        exchange.getResponseHeaders().set("Content-Type", getMimeType(relativePath));
        exchange.getResponseHeaders().set("Cache-Control", "no-cache");
        exchange.sendResponseHeaders(200, content.length);
        if (!"HEAD".equalsIgnoreCase(exchange.getRequestMethod())) {
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(content);
            }
        } else {
            exchange.getResponseBody().close();
        }
    }

    private static byte[] loadStaticResource(String relativePath) {
        // Primero intenta desde disco (permite recargar sin recompilar durante desarrollo)
        Path devPath = Paths.get("src", "main", "resources", "web", relativePath);
        if (Files.exists(devPath) && Files.isRegularFile(devPath)) {
            try {
                return Files.readAllBytes(devPath);
            } catch (IOException ignored) {
            }
        }
        // Fallback al classpath compilado (/web/...)
        try (InputStream is = BolaServer.class.getResourceAsStream("/web/" + relativePath)) {
            if (is != null) {
                return is.readAllBytes();
            }
        } catch (IOException ignored) {
        }
        return null;
    }

    private static String getMimeType(String filename) {
        String lower = filename.toLowerCase();
        if (lower.endsWith(".html")) return "text/html; charset=UTF-8";
        if (lower.endsWith(".css")) return "text/css; charset=UTF-8";
        if (lower.endsWith(".js")) return "application/javascript; charset=UTF-8";
        if (lower.endsWith(".json")) return "application/json; charset=UTF-8";
        if (lower.endsWith(".svg")) return "image/svg+xml";
        if (lower.endsWith(".png")) return "image/png";
        if (lower.endsWith(".ico")) return "image/x-icon";
        return "application/octet-stream";
    }

    private static void sendJson(HttpExchange exchange, int statusCode, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static String readBody(InputStream is) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        byte[] chunk = new byte[4096];
        int n;
        int total = 0;
        while ((n = is.read(chunk)) != -1) {
            total += n;
            if (total > 131072) break; // Límite de seguridad 128KB
            buffer.write(chunk, 0, n);
        }
        return buffer.toString(StandardCharsets.UTF_8);
    }

    /**
     * Extrae el valor del campo JSON "codigo" soportando escapes estándar (\n, \r, \t, \", \\, secuencias unicode).
     */
    static String extractCodigoFromJson(String json) {
        if (json == null) return null;
        int idx = 0;
        int len = json.length();
        while (idx < len) {
            int keyPos = json.indexOf("\"codigo\"", idx);
            if (keyPos == -1) return null;

            int afterKey = keyPos + "\"codigo\"".length();
            while (afterKey < len && Character.isWhitespace(json.charAt(afterKey))) afterKey++;
            if (afterKey >= len || json.charAt(afterKey) != ':') {
                idx = keyPos + 1;
                continue;
            }
            afterKey++;
            while (afterKey < len && Character.isWhitespace(json.charAt(afterKey))) afterKey++;
            if (afterKey >= len || json.charAt(afterKey) != '"') {
                return null;
            }

            StringBuilder sb = new StringBuilder();
            int i = afterKey + 1;
            while (i < len) {
                char c = json.charAt(i);
                if (c == '"') {
                    return sb.toString();
                } else if (c == '\\') {
                    i++;
                    if (i >= len) return null;
                    char esc = json.charAt(i);
                    switch (esc) {
                        case '"': sb.append('"'); break;
                        case '\\': sb.append('\\'); break;
                        case '/': sb.append('/'); break;
                        case 'n': sb.append('\n'); break;
                        case 'r': sb.append('\r'); break;
                        case 't': sb.append('\t'); break;
                        case 'b': sb.append('\b'); break;
                        case 'f': sb.append('\f'); break;
                        case 'u':
                            if (i + 4 < len) {
                                String hex = json.substring(i + 1, i + 5);
                                sb.append((char) Integer.parseInt(hex, 16));
                                i += 4;
                            }
                            break;
                        default:
                            sb.append(esc);
                    }
                } else {
                    sb.append(c);
                }
                i++;
            }
            return null;
        }
        return null;
    }
}
