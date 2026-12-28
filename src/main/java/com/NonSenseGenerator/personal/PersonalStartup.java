package com.NonSenseGenerator.personal;

import org.springframework.boot.context.event.ApplicationEnvironmentPreparedEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/**
 * Prepares personal mode (app.personal), in which the application belongs to one person at this computer:
 * nobody else can reach it, and starting it twice opens the one that is already running.
 */
public class PersonalStartup implements ApplicationListener<ApplicationEnvironmentPreparedEvent> {

    static final String NAME = "nonsense-generator";
    private static final int USUAL_PORT = 8080;

    @Override
    public void onApplicationEvent(ApplicationEnvironmentPreparedEvent event) {
        ConfigurableEnvironment environment = event.getEnvironment();
        if (!environment.getProperty("app.personal", Boolean.class, false)) {
            return;
        }
        // These come last, so everything can still be set from outside
        Map<String, Object> defaults = new HashMap<>();
        defaults.put("server.address", "127.0.0.1");
        defaults.put("server.shutdown", "immediate"); // open pages keep a connection, do not wait for them
        if (!environment.containsProperty("server.port") && isBusy(USUAL_PORT)) {
            if (isRunningAt(USUAL_PORT)) {
                String url = "http://localhost:" + USUAL_PORT;
                System.out.println("Nonsense Generator is already running at " + url);
                if (environment.getProperty("app.browser", Boolean.class, false)) {
                    Browser.open(url);
                }
                System.exit(0);
            }
            defaults.put("server.port", 0); // another program uses the port, take any free one
        }
        environment.getPropertySources().addLast(new MapPropertySource("personalMode", defaults));
    }

    static boolean isBusy(int port) {
        try (ServerSocket ignored = new ServerSocket(port, 1, InetAddress.getByName("127.0.0.1"))) {
            return false;
        } catch (IOException e) {
            return true;
        }
    }

    static boolean isRunningAt(int port) {
        try (HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).build()) {
            HttpRequest request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + "/app/name"))
                    .timeout(Duration.ofSeconds(2)).build();
            return NAME.equals(client.send(request, HttpResponse.BodyHandlers.ofString()).body());
        } catch (IOException e) {
            return false;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }
}
