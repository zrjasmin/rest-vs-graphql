package com.ba.core.monitoring;

import jakarta.persistence.EntityManagerFactory;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

@Component
public class SqlCountInterceptor implements HandlerInterceptor {

    private final EntityManagerFactory emf;

    public SqlCountInterceptor(EntityManagerFactory emf) {
        this.emf = emf;
    }
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        SessionFactory sf = emf.unwrap(SessionFactory.class);
        long before = sf.getStatistics().getPrepareStatementCount();
        request.setAttribute("sql_before", before);
        return true;
    }
    @Override
    public void postHandle(HttpServletRequest request,
                           HttpServletResponse response,
                           Object handler,
                           ModelAndView modelAndView) {

        // Header so früh wie möglich setzen (bevor response committed ist)
        response.setHeader("X-SQL-Statements", String.valueOf(SqlCountInspector.get()));
    }

    @Override
    public void afterCompletion(HttpServletRequest request,
                                HttpServletResponse response,
                                Object handler,
                                Exception ex) {

        SessionFactory sf = emf.unwrap(SessionFactory.class);
        long before = (long) request.getAttribute("sql_before");
        long after = sf.getStatistics().getPrepareStatementCount();
        long diff = after - before;

        response.setHeader("X-Sql-Statements", String.valueOf(diff));

        System.out.printf("SQL_COUNT path=%s status=%d sql=%d%n",
                request.getRequestURI(), response.getStatus(), diff);
    }
}