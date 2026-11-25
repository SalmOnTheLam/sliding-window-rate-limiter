package io.github.salmonthelam.ratelimiter;

import java.io.IOException;

import io.github.salmonthelam.ratelimiter.ratelimiting.RateLimiter;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

public class ResourceHttpHandler implements HttpHandler {
    
    private final QueryMapper queryMapper;
    private final RateLimiter rateLimiter;

    public ResourceHttpHandler(QueryMapper queryMapper, RateLimiter rateLimiter) {
        this.queryMapper = queryMapper;
        this.rateLimiter = rateLimiter;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if (!exchange.getRequestMethod().equals("GET")) {
            respond(exchange, 405, "Method Not Allowed");
            return;
        }
        
        var query = exchange.getRequestURI().getQuery();
        var fieldValueMap = queryMapper.getFieldValue(query);
        var userId = fieldValueMap.get("userId");
        if (userId == null) {
            respond(exchange, 400, "Bad Request");
            return;
        } 

        var isOk = rateLimiter.recordCall(userId);
        if (!isOk) {
            respond(exchange, 429, "Too Many Requests");
            return;
        }

        //main logic goes here
        respond(exchange, 200, "OK");
    }

    private void respond(HttpExchange exchange, int status, String response) throws IOException {
        exchange.sendResponseHeaders(status, response.getBytes().length);
        try (var outputStream = exchange.getResponseBody()) {
            outputStream.write(response.getBytes());
            outputStream.close();
        }
    }
}
