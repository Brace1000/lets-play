package com.letsplay.config;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
@Component
@Order(1)
public class RateLimitFilter implements Filter {
    private final ConcurrentHashMap<String, AtomicInteger> requestCounts = new ConcurrentHashMap<>();
    private static final int MAX_REQUESTS = 100; 
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        String ip = request.getRemoteAddr();
        requestCounts.putIfAbsent(ip, new AtomicInteger(0));
        if (requestCounts.get(ip).incrementAndGet() > MAX_REQUESTS) {
            ((HttpServletResponse) res).setStatus(429);
            res.getWriter().write("Too many requests");
            return;
        }
        chain.doFilter(req, res);
    }
}
