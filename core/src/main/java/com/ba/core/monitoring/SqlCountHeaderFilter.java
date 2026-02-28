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

    private final EntityManagerFactory emf;

    public SqlCountHeaderFilter(EntityManagerFactory emf) {
        this.emf = emf;
        System.out.println("SqlCountHeaderFilter CREATED");

    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        System.out.println("SqlCountHeaderFilter HIT " + request.getRequestURI());
        if (!request.getRequestURI().equals("/graphql")) {
            filterChain.doFilter(request, response);
            return;
        }

        SessionFactory sf = emf.unwrap(SessionFactory.class);
        var stats = sf.getStatistics();

        // ✅ HIER: direkt am Anfang (vor dem Request)
        System.out.printf("STATS enabled=%s totalBefore=%d%n",
                stats.isStatisticsEnabled(),
                stats.getPrepareStatementCount());

        long before = stats.getPrepareStatementCount();

        filterChain.doFilter(request, response);

        long after = stats.getPrepareStatementCount();
        long diff = after - before;

        // ✅ HIER: direkt danach (nach dem Request)
        System.out.printf("STATS totalAfter=%d diff=%d%n", after, diff);

        if (!response.isCommitted()) {
            response.setHeader("X-Sql-Statements", String.valueOf(diff));
        }
    }
}