package com.openbanking.testapp.logging;


import lombok.extern.slf4j.Slf4j;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
@Slf4j
public class AccessLogFilter extends OncePerRequestFilter {
    private static String headerOrDefault(HttpServletRequest request,
                                          String header,
                                          String def) {
        String requestHeader = request.getHeader(header);
        return (requestHeader == null || requestHeader.isBlank()) ? def : requestHeader;
    }

    private static String firstNonEmpty(String a,
                                        String b) {
        return (a != null && !a.isBlank()) ? a : b;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain)
            throws ServletException, IOException {

        String reqId = headerOrDefault(request, "X-Request-ID", UUID.randomUUID().toString());
        String idempotencyKey = request.getHeader("Idempotency-Key");
        String ip = firstNonEmpty(request.getHeader("X-Forwarded-For"), request.getRemoteAddr());

        MDC.put(MdcKeys.REQ_ID, reqId);
        MDC.put(MdcKeys.PSU_IP, ip);
        if (idempotencyKey != null && !idempotencyKey.isBlank()) MDC.put(MdcKeys.IDEM_KEY, idempotencyKey);

        long t0 = System.currentTimeMillis();
        try {
            chain.doFilter(request, response);
        } finally {
            long duration = System.currentTimeMillis() - t0;
            log.info("method={} path={} status={} durMs={}", request.getMethod(), request.getRequestURI(),
                    response.getStatus(), duration);
            MDC.clear();
        }
    }
}