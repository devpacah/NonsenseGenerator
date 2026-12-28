package com.NonSenseGenerator.desktop;

import com.NonSenseGenerator.NonSenseGeneratorApplication;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.util.Map;

/**
 * Starts the application for people who double-click it: with a small window to stop it, and with the
 * page opened in the browser. Only this computer can reach it.
 */
public final class DesktopLauncher {

    private static final Logger logger = LoggerFactory.getLogger(DesktopLauncher.class);
    private static final int PREFERRED_PORT = 8080;

    private DesktopLauncher() {
    }

    public static void launch(String[] args) {
        StatusWindow window = StatusWindow.open();
        try {
            int port = freePort(PREFERRED_PORT);
            SpringApplication application = new SpringApplication(NonSenseGeneratorApplication.class);
            application.setHeadless(false);
            application.setDefaultProperties(Map.of("server.address", "127.0.0.1", "server.port", port));
            application.run(args);

            String url = "http://localhost:" + port;
            window.showRunning(url);
            Browser.open(url);
        } catch (IOException | RuntimeException e) {
            logger.error("Could not start", e);
            window.showFailure();
        }
    }

    /** The preferred port, or any other free one if something else is using it. */
    static int freePort(int preferred) throws IOException {
        InetAddress local = InetAddress.getByName("127.0.0.1");
        try (ServerSocket socket = new ServerSocket(preferred, 1, local)) {
            return socket.getLocalPort();
        } catch (IOException e) {
            try (ServerSocket socket = new ServerSocket(0, 1, local)) {
                return socket.getLocalPort();
            }
        }
    }
}
