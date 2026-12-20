package ca.ulaval.glo4002.consulate;

import org.eclipse.jetty.ee10.servlet.ServletContextHandler;
import org.eclipse.jetty.ee10.servlet.ServletHolder;
import org.eclipse.jetty.server.Server;
import org.glassfish.jersey.jackson.JacksonFeature;
import org.glassfish.jersey.server.ResourceConfig;
import org.glassfish.jersey.servlet.ServletContainer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ca.ulaval.glo4002.consulate.application.ApplicationBinder;
import ca.ulaval.glo4002.consulate.infrastructure.InfrastructureBinder;
import ca.ulaval.glo4002.consulate.interfaces.InterfacesBinder;

public class ApplicationServer implements Runnable {

    private static final int DEFAULT_PORT = 9092;
    // Hosting platforms (Render, ...) assign the port through this variable.
    private static final String PORT_VARIABLE = "PORT";

    private final Logger logger = LoggerFactory.getLogger(ApplicationServer.class);

    public static void main(String[] args) {
        new ApplicationServer().run();
    }

    static int resolvePort(String configuredPort) {
        if (configuredPort == null || configuredPort.isBlank()) {
            return DEFAULT_PORT;
        }
        return Integer.parseInt(configuredPort.trim());
    }

    public void run() {
        int port = resolvePort(System.getenv(PORT_VARIABLE));
        Server server = new Server(port);
        ServletContextHandler contextHandler = new ServletContextHandler("/");
        server.setHandler(contextHandler);
        ServletContainer container = new ServletContainer(createResourceConfig());
        ServletHolder servletHolder = new ServletHolder(container);

        contextHandler.addServlet(servletHolder, "/*");

        try {
            server.start();
            String persistenceMode = System.getProperty("persistence");
            logger.info("Consulate server started on port {} with persistence mode = {}", port, persistenceMode);
            server.join();
        } catch (Exception e) {
            logger.error("Error starting server", e);
        } finally {
            if (server.isRunning()) {
                server.destroy();
            }
        }
    }

    public static ResourceConfig createResourceConfig() {
        return new ResourceConfig().packages("ca.ulaval.glo4002.consulate")
                .register(ApplicationBinder.class)
                .register(InfrastructureBinder.class)
                .register(InterfacesBinder.class)
                .register(JacksonFeature.withoutExceptionMappers());
    }
}
