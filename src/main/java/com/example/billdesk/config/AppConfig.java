package com.example.billdesk.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

@Configuration
public class AppConfig {

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

    @Bean
    public ApiLoggingFilter apiLoggingFilter() {
        return new ApiLoggingFilter();
    }

    public static class ApiLoggingFilter extends OncePerRequestFilter {

        private static final Logger log = LoggerFactory.getLogger("API-TRAFFIC");

        @Override
        protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
                throws ServletException, IOException {

            if (!request.getRequestURI().startsWith("/api/")) {
                filterChain.doFilter(request, response);
                return;
            }

            String requestId = UUID.randomUUID().toString().substring(0, 8);
            MDC.put("requestId", requestId);

            ContentCachingRequestWrapper wrappedRequest = new ContentCachingRequestWrapper(request);
            ContentCachingResponseWrapper wrappedResponse = new ContentCachingResponseWrapper(response);

            long start = System.currentTimeMillis();

            log.info("[{}] >>> {} {} {}",
                    requestId,
                    request.getMethod(),
                    request.getRequestURI(),
                    request.getQueryString() != null ? "?" + request.getQueryString() : "");

            try {
                filterChain.doFilter(wrappedRequest, wrappedResponse);
            } finally {
                long durationMs = System.currentTimeMillis() - start;

                String requestBody = contentAsString(wrappedRequest.getContentAsByteArray());
                String responseBody = contentAsString(wrappedResponse.getContentAsByteArray());

                log.info("[{}] --- REQUEST BODY ---\n{}", requestId, requestBody);
                log.info("[{}] <<< {} {} | status={} | {}ms\n[{}] --- RESPONSE BODY ---\n{}",
                        requestId, request.getMethod(), request.getRequestURI(),
                        wrappedResponse.getStatus(), durationMs, requestId, responseBody);

                // MUST copy back — ContentCachingResponseWrapper buffers the body,
                // and without this the actual client response would come back empty.
                wrappedResponse.copyBodyToResponse();

                MDC.remove("requestId");
            }
        }

        private String contentAsString(byte[] buf) {
            if (buf == null || buf.length == 0) return "(empty)";
            return new String(buf, StandardCharsets.UTF_8);
        }
    }
}