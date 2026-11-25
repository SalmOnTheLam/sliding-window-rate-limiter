package io.github.salmonthelam.ratelimiter;

import java.net.InetSocketAddress;
import java.time.Clock;
import java.util.concurrent.Executors;

import io.github.salmonthelam.ratelimiter.metrics.PrometheusMetricsPublisher;
import io.github.salmonthelam.ratelimiter.ratelimiting.SlidingWindowRateLimiter;
import com.sun.net.httpserver.HttpServer;

import io.prometheus.metrics.model.registry.PrometheusRegistry;

public class Main {
    
    public static void main(String[] args) {
        try {
            var appConfig = new AppConfig("application.properties");
            var rateLimiterMaxCalls = appConfig.getInt("ratelimiter.max.calls", 10);
            var rateLimiterWindowMs = appConfig.getLong("ratelimiter.window.ms", 10000);
            var serverPort = appConfig.getInt("server.port", 8080);
            var serverResourceUrl = appConfig.getString("server.resource.url", "/api/fallback");
            var metricsPort = appConfig.getInt("metrics.port", 9400);

            var queryMapper = new QueryMapper();
            var clock = Clock.systemUTC();
            var metricsPublisher = new PrometheusMetricsPublisher(PrometheusRegistry.defaultRegistry, metricsPort);
            metricsPublisher.startHttpServer();
            var rateLimiter = new SlidingWindowRateLimiter(rateLimiterMaxCalls, rateLimiterWindowMs, clock, metricsPublisher);

            var httpServer = HttpServer.create(new InetSocketAddress(serverPort), 0);
            httpServer.createContext(serverResourceUrl, new ResourceHttpHandler(queryMapper, rateLimiter));
            System.out.println("Starting server...");
            httpServer.setExecutor(Executors.newVirtualThreadPerTaskExecutor());
            Runtime.getRuntime().addShutdownHook(new Thread(() -> httpServer.stop(0))); //sutdown at the end
            httpServer.start();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}