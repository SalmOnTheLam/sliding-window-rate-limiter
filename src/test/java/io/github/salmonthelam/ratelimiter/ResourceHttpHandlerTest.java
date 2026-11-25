package io.github.salmonthelam.ratelimiter;

import static java.util.Map.entry; 
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URI;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import io.github.salmonthelam.ratelimiter.ratelimiting.RateLimiter;
import com.sun.net.httpserver.HttpExchange;

public class ResourceHttpHandlerTest {
    
    private static final String userId = "alice";

    private QueryMapper queryMapper;
    private RateLimiter rateLimiter;
    private ResourceHttpHandler resourceHttpHandler;

    @BeforeEach
    public void setUp() {
        queryMapper = mock(QueryMapper.class);
        rateLimiter = mock(RateLimiter.class);
        resourceHttpHandler = new ResourceHttpHandler(queryMapper, rateLimiter);
    }

    @Test
    public void handle_requestMethodIsNotGet_MethodNotAllowedIsReturned() throws IOException {
        //arrange
        var exchange = mock(HttpExchange.class);
        when(exchange.getRequestMethod()).thenReturn("POST");

        var responseBody = new ByteArrayOutputStream();
        when(exchange.getResponseBody()).thenReturn(responseBody);

        //act
        resourceHttpHandler.handle(exchange);

        //assert
        var expectedResponse = "Method Not Allowed";
        verify(exchange).sendResponseHeaders(405, expectedResponse.getBytes().length);
        assertEquals(expectedResponse, responseBody.toString());
    }

    @Test
    public void handle_userIdFieldIsMissing_BadRequestIsReturned() throws IOException {
        //arrange
        var exchange = mock(HttpExchange.class);
        when(exchange.getRequestMethod()).thenReturn("GET");
        when(exchange.getRequestURI()).thenReturn(URI.create("/api/resource"));

        var responseBody = new ByteArrayOutputStream();
        when(exchange.getResponseBody()).thenReturn(responseBody);

        //act
        resourceHttpHandler.handle(exchange);

        //assert
        var expectedResponse = "Bad Request";
        verify(exchange).sendResponseHeaders(400, expectedResponse.getBytes().length);
        assertEquals(expectedResponse, responseBody.toString());
    }

    @Test
    public void handle_userHasPassedTheCallLimit_TooManyRequestsIsReturned() throws IOException {
        //arrange
        var exchange = mock(HttpExchange.class);
        when(exchange.getRequestMethod()).thenReturn("GET");
        when(exchange.getRequestURI()).thenReturn(URI.create("/api/resource?userId=".concat(userId)));
        when(queryMapper.getFieldValue(anyString())).thenReturn(Map.ofEntries(entry("userId", userId)));
        when(rateLimiter.recordCall(userId)).thenReturn(false);

        var responseBody = new ByteArrayOutputStream();
        when(exchange.getResponseBody()).thenReturn(responseBody);

        //act
        resourceHttpHandler.handle(exchange);

        //assert
        var expectedResponse = "Too Many Requests";
        verify(exchange).sendResponseHeaders(429, expectedResponse.getBytes().length);
        assertEquals(expectedResponse, responseBody.toString());
    }

    @Test
    public void handle_userHasNotPassedTheCallLimit_SuccessIsReturned() throws IOException {
        //arrange
        var exchange = mock(HttpExchange.class);
        when(exchange.getRequestMethod()).thenReturn("GET");
        when(exchange.getRequestURI()).thenReturn(URI.create("/api/resource?userId=".concat(userId)));
        when(queryMapper.getFieldValue(anyString())).thenReturn(Map.ofEntries(entry("userId", userId)));
        when(rateLimiter.recordCall(userId)).thenReturn(true);

        var responseBody = new ByteArrayOutputStream();
        when(exchange.getResponseBody()).thenReturn(responseBody);

        //act
        resourceHttpHandler.handle(exchange);

        //assert
        var expectedResponse = "OK";
        verify(exchange).sendResponseHeaders(200, expectedResponse.getBytes().length);
        assertEquals(expectedResponse, responseBody.toString());
    }
}
