package ca.ulaval.glo4002.consulate.interfaces.rest;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Path;

import org.eclipse.jetty.ee10.servlet.ServletContextHandler;
import org.eclipse.jetty.ee10.servlet.ServletHolder;
import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.server.ServerConnector;
import org.glassfish.jersey.servlet.ServletContainer;

import ca.ulaval.glo4002.consulate.ApplicationServer;

/**
 * Starts the real consulate application on a free port with the requested
 * persistence mode, as -Dpersistence would in production.
 */
final class ConsulateTestServer implements AutoCloseable {

    private static final String PERSISTENCE_PROPERTY = "persistence";
    private static final String SQLITE_PATH_PROPERTY = "consulate.sqlite.path";

    private final HttpClient client = HttpClient.newHttpClient();
    private final Server server;
    private final String baseUrl;

    private ConsulateTestServer(String persistence, Path sqlitePath) throws Exception {
        String previousPersistence = System.getProperty(PERSISTENCE_PROPERTY);
        String previousSqlitePath = System.getProperty(SQLITE_PATH_PROPERTY);
        System.setProperty(PERSISTENCE_PROPERTY, persistence);
        if (sqlitePath != null) {
            System.setProperty(SQLITE_PATH_PROPERTY, sqlitePath.toString());
        }
        try {
            server = new Server(0);
            ServletContextHandler contextHandler = new ServletContextHandler("/");
            ServletHolder servletHolder = new ServletHolder(
                    new ServletContainer(ApplicationServer.createResourceConfig()));
            servletHolder.setInitOrder(0);
            contextHandler.addServlet(servletHolder, "/*");
            server.setHandler(contextHandler);
            server.start();
            baseUrl = "http://localhost:" + ((ServerConnector) server.getConnectors()[0]).getLocalPort();
        } finally {
            restoreProperty(PERSISTENCE_PROPERTY, previousPersistence);
            restoreProperty(SQLITE_PATH_PROPERTY, previousSqlitePath);
        }
    }

    private static void restoreProperty(String name, String previousValue) {
        if (previousValue == null) {
            System.clearProperty(name);
        } else {
            System.setProperty(name, previousValue);
        }
    }

    static ConsulateTestServer inMemory() throws Exception {
        return new ConsulateTestServer("memory", null);
    }

    static ConsulateTestServer withSqlite(Path databasePath) throws Exception {
        return new ConsulateTestServer("sqlite", databasePath);
    }

    HttpResponse<String> get(String path) throws IOException, InterruptedException {
        return send("GET", path, null);
    }

    HttpResponse<String> post(String path, String jsonBody) throws IOException, InterruptedException {
        return send("POST", path, jsonBody);
    }

    HttpResponse<String> put(String path, String jsonBody) throws IOException, InterruptedException {
        return send("PUT", path, jsonBody);
    }

    @Override
    public void close() throws Exception {
        server.stop();
    }

    private HttpResponse<String> send(String method, String path, String jsonBody)
            throws IOException, InterruptedException {
        HttpRequest.BodyPublisher body = jsonBody == null
                ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofString(jsonBody);
        HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + path))
                .header("Content-Type", "application/json")
                .method(method, body)
                .build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }
}
