package com.NonSenseGenerator.personal;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.web.server.context.WebServerInitializedEvent;
import org.springframework.context.ApplicationContext;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.time.Duration;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Stops the application when its last page is closed. Every open browser keeps one connection. When
 * none is left the application waits a moment, because going to another page also closes it briefly.
 */
@Component
@ConditionalOnProperty("app.personal")
public class OpenPages extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(OpenPages.class);
    private static final Duration AFTER_LAST_PAGE = Duration.ofSeconds(5);
    private static final Duration WITHOUT_ANY_PAGE = Duration.ofMinutes(3);

    private final ApplicationContext context;
    private final boolean openBrowser;
    private final Set<SseEmitter> pages = ConcurrentHashMap.newKeySet();
    private final AtomicInteger runningRequests = new AtomicInteger();
    private final ScheduledExecutorService timer = Executors.newSingleThreadScheduledExecutor(
            Thread.ofPlatform().daemon().name("open-pages").factory());
    private volatile boolean hadPage;
    private volatile long lastActivity = System.nanoTime();

    public OpenPages(ApplicationContext context, @Value("${app.browser}") boolean openBrowser) {
        this.context = context;
        this.openBrowser = openBrowser;
    }

    @EventListener
    void started(WebServerInitializedEvent event) {
        String url = "http://localhost:" + event.getWebServer().getPort();
        lastActivity = System.nanoTime();
        timer.scheduleWithFixedDelay(this::check, 1, 1, TimeUnit.SECONDS);
        logger.info("Open {} in your browser. To stop, use Quit in the page, close the page, or press Ctrl+C here.", url);
        if (openBrowser) {
            Browser.open(url);
        }
    }

    SseEmitter connect() {
        SseEmitter page = new SseEmitter(0L); // no time limit
        pages.add(page);
        hadPage = true;
        page.onCompletion(() -> remove(page));
        page.onError(error -> remove(page));
        return page;
    }

    private void remove(SseEmitter page) {
        if (pages.remove(page)) {
            lastActivity = System.nanoTime();
        }
    }

    private void check() {
        for (SseEmitter page : pages) {
            try {
                page.send(SseEmitter.event().comment("")); // fails once the page is gone
            } catch (IOException | IllegalStateException e) {
                remove(page);
            }
        }
        Duration idle = Duration.ofNanos(System.nanoTime() - lastActivity);
        if (pages.isEmpty() && runningRequests.get() == 0
                && idle.compareTo(hadPage ? AFTER_LAST_PAGE : WITHOUT_ANY_PAGE) > 0) {
            logger.info("No page is open any more, stopping");
            stop();
        }
    }

    void stop() {
        timer.shutdown();
        // not a daemon, or Java could exit before the clean-up is done
        Thread.ofPlatform().daemon(false).name("stop").start(() -> {
            try {
                Thread.sleep(300); // lets the answer to Quit reach the page
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            System.exit(SpringApplication.exit(context));
        });
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        runningRequests.incrementAndGet();
        try {
            chain.doFilter(request, response);
        } finally {
            lastActivity = System.nanoTime();
            runningRequests.decrementAndGet();
        }
    }
}
