package com.gamecommunity.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

/**
 * 把 /api/ai/** 原样转发给 WSL 里的 FastAPI（默认 http://127.0.0.1:8001）。
 * 关键点：用 StreamingResponseBody 边读边写，SSE 流式响应不会被攒成一整块。
 */
@RestController
public class AiProxyController {

    private final HttpClient httpClient = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_1_1)
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    @Value("${app.ai.base-url:http://127.0.0.1:8001}")
    private String aiBaseUrl;

    @RequestMapping("/api/ai/**")
    public ResponseEntity<StreamingResponseBody> proxy(HttpServletRequest request) {
        // /api/ai/chat/stream -> /chat/stream
        String path = request.getRequestURI().substring("/api/ai".length());
        String query = request.getQueryString();
        String target = aiBaseUrl + path + (query == null ? "" : "?" + query);

        try {
            byte[] body = request.getInputStream().readAllBytes();
            String contentType = request.getContentType();

            HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(target))
                    .timeout(Duration.ofSeconds(120))
                    .header("Content-Type", contentType == null ? "application/json" : contentType);

            if (body.length > 0) {
                builder.method(request.getMethod(), HttpRequest.BodyPublishers.ofByteArray(body));
            } else {
                builder.method(request.getMethod(), HttpRequest.BodyPublishers.noBody());
            }

            HttpResponse<InputStream> upstream =
                    httpClient.send(builder.build(), HttpResponse.BodyHandlers.ofInputStream());

            StreamingResponseBody stream = outputStream -> {
                try (InputStream inputStream = upstream.body()) {
                    inputStream.transferTo(outputStream);
                    outputStream.flush();
                }
            };

            ResponseEntity.BodyBuilder response = ResponseEntity.status(upstream.statusCode());
            upstream.headers().firstValue("content-type")
                    .ifPresent(value -> response.header(HttpHeaders.CONTENT_TYPE, value));
            response.header(HttpHeaders.CACHE_CONTROL, "no-cache");
            response.header("X-Accel-Buffering", "no");
            return response.body(stream);
        } catch (Exception e) {
            // 不把内部异常细节返回给前端
            byte[] fallback = "{\"detail\":\"AI 服务暂时不可用，请稍后再试\"}".getBytes(StandardCharsets.UTF_8);
            StreamingResponseBody stream = outputStream -> outputStream.write(fallback);
            return ResponseEntity.status(502)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(stream);
        }
    }
}
