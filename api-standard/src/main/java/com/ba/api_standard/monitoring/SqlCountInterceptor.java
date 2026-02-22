package com.ba.api_standard.monitoring;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

@Component
public class SqlCountInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        SqlCountInspector.reset();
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
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        int sql = SqlCountInspector.get();
        System.out.printf("SQL_COUNT path=%s status=%d sql=%d%n",
                request.getRequestURI(), response.getStatus(), sql);
        SqlCountInspector.clear();
    }
}