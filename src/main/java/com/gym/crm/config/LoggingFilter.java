package com.gym.crm.config;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.UUID;

@Component
public class LoggingFilter implements Filter {
    private static final Logger log = LoggerFactory.getLogger(LoggingFilter.class);

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        // 1. Transaction level logging (MDC transactionId propagation)
        String txId = req.getHeader("X-Transaction-ID");
        if (txId == null || txId.isEmpty()) {
            txId = UUID.randomUUID().toString();
        }
        MDC.put("transactionId", txId);

        // 2. Specific Rest call details
        log.info("REST Request - Method: {}, URI: {}, Query: {}", req.getMethod(), req.getRequestURI(), req.getQueryString());

        try {
            chain.doFilter(request, response);
        } finally {
            log.info("REST Response - Method: {}, URI: {}, Status: {}", req.getMethod(), req.getRequestURI(), res.getStatus());
            MDC.clear();
        }
    }
}