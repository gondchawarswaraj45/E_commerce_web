package ecommerce.main;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.file.Files;

/**
 * A lightweight web server using pure Java JDK features.
 * Serves the frontend portal and bridges the system to the web.
 */
public class WebLauncher {

    private static final int PORT = 8080;
    private static final String FRONTEND_DIR = "frontend";

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);
        
        // Context for static files
        server.createContext("/", new StaticFileHandler());
        
        System.out.println("\n╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║                                                              ║");
        System.out.println("║        🌐   NEXBUY WEB PORTAL LAUNCHED                      ║");
        System.out.println("║              Server running at: http://localhost:8080        ║");
        System.out.println("║                                                              ║");
        System.out.println("╚══════════════════════════════════════════════════════════════╝\n");
        
        server.setExecutor(null); // creates a default executor
        server.start();
        
        System.out.println("  [SERVER] Status: ACTIVE");
        System.out.println("  [SERVER] Root Directory: " + new File(FRONTEND_DIR).getAbsolutePath());
        System.out.println("  [INFO] Press Ctrl+C to stop the server.\n");
    }

    static class StaticFileHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String path = exchange.getRequestURI().getPath();
            if (path.equals("/")) {
                path = "/index.html";
            }

            File file = new File(FRONTEND_DIR + path);
            if (!file.exists() || file.isDirectory()) {
                String response = "404 (Not Found)";
                exchange.sendResponseHeaders(404, response.length());
                OutputStream os = exchange.getResponseBody();
                os.write(response.getBytes());
                os.close();
                return;
            }

            // Determine MIME type
            String contentType = Files.probeContentType(file.toPath());
            if (path.endsWith(".css")) contentType = "text/css";
            if (path.endsWith(".js")) contentType = "application/javascript";
            
            exchange.getResponseHeaders().set("Content-Type", contentType);
            exchange.sendResponseHeaders(200, file.length());

            OutputStream os = exchange.getResponseBody();
            try (FileInputStream fs = new FileInputStream(file)) {
                byte[] buffer = new byte[1024];
                int count;
                while ((count = fs.read(buffer)) >= 0) {
                    os.write(buffer, 0, count);
                }
            }
            os.close();
        }
    }
}
