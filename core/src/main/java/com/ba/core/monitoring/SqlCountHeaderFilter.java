package com.ba.core.monitoring;

import jakarta.persistence.EntityManagerFactory;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
@Component
public class SqlCountHeaderFilter extends OncePerRequestFilter {

    public SqlCountHeaderFilter() {
        System.out.println("SqlCountHeaderFilter CREATED");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        System.out.println("SqlCountHeaderFilter HIT " + request.getRequestURI());
        // Nur die Endpunkte zählen, die du wirklich misst
        String uri = request.getRequestURI();
        boolean track = uri.startsWith("/api/") || uri.equals("/graphql");

        if (!track) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            SqlCountInspector.reset();                 // ✅ ganz am Anfang
            filterChain.doFilter(request, response);   // Request läuft
        } finally {
            // Header erst nach dem Request setzen
            if (uri.equals("/graphql") && !response.isCommitted()) {
                response.setHeader("X-SQL-Statements", String.valueOf(SqlCountInspector.get()));
            }



            SqlCountInspector.clear();                 // ✅ ThreadLocal cleanup
        }
    }
}