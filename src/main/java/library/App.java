package library;

import com.sun.net.httpserver.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.*;

public class App {
    public static void main(String[] args) throws IOException {
        Library library = new Library();
        library.load(Path.of("data/books.csv"));
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 8080), 0);
        server.createContext("/", x -> handle(x, library));
        server.start();
        System.out.println("Open http://localhost:8080");
    }

    private static void handle(HttpExchange x, Library library) throws IOException {
        String path = x.getRequestURI().getPath();
        String query = x.getRequestURI().getRawQuery();
        String value = query == null || !query.contains("=") ? ""
                : URLDecoder.decode(query.substring(query.indexOf('=') + 1), StandardCharsets.UTF_8);
        boolean post = x.getRequestMethod().equals("POST");
        try {
            if (path.equals("/")) {
                try (InputStream in = App.class.getResourceAsStream("/web/index.html")) {
                    send(x, 200, "text/html", in.readAllBytes());
                }
            } else if (path.equals("/books")) {
                sendBooks(x, value.isBlank() ? library.all() : library.search(value));
            } else if (post && path.equals("/borrow")) {
                sendBooks(x, List.of(library.borrow(value)));
            } else if (post && path.equals("/return")) {
                sendBooks(x, List.of(library.giveBack(value)));
            } else {
                sendText(x, 404, "Not found");
            }
        } catch (IllegalArgumentException e) {
            sendText(x, 400, e.getMessage());
        } catch (NoSuchElementException e) {
            sendText(x, 404, e.getMessage());
        } catch (IllegalStateException e) {
            sendText(x, 409, e.getMessage());
        }
    }

    // One book per line, tab separated, so no JSON library is needed.
    private static void sendBooks(HttpExchange x, List<Book> books) throws IOException {
        StringBuilder out = new StringBuilder();
        for (Book b : books)
            out.append(String.join("\t", b.id(), b.title(), b.author(), "" + b.borrowed())).append('\n');
        sendText(x, 200, out.toString());
    }

    private static void sendText(HttpExchange x, int status, String text) throws IOException {
        send(x, status, "text/plain", text.getBytes(StandardCharsets.UTF_8));
    }

    private static void send(HttpExchange x, int status, String type, byte[] body) throws IOException {
        x.getResponseHeaders().set("Content-Type", type + "; charset=utf-8");
        x.sendResponseHeaders(status, body.length == 0 ? -1 : body.length);
        try (OutputStream out = x.getResponseBody()) { out.write(body); }
    }
}
