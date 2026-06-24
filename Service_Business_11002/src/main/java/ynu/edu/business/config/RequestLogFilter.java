package ynu.edu.business.config;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Slf4j
@Component
public class RequestLogFilter implements Filter {

    @Value("${server.port}")
    private int port;

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        log.info(">>> [端口:{}] {} {} <<<", port, req.getMethod(), req.getRequestURI());
        chain.doFilter(request, response);
    }
}
