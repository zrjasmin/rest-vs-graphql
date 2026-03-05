//package com.ba.core.monitoring;
//
//import jakarta.persistence.EntityManagerFactory;
//import jakarta.servlet.http.HttpServletRequest;
//import jakarta.servlet.http.HttpServletResponse;
//import org.hibernate.SessionFactory;
//import org.springframework.stereotype.Component;
//import org.springframework.web.servlet.HandlerInterceptor;
//import org.springframework.web.servlet.ModelAndView;
//
//@Component
//public class SqlCountInterceptor implements HandlerInterceptor {
//
//    private final EntityManagerFactory emf;
//
//    public SqlCountInterceptor(EntityManagerFactory emf) {
//        this.emf = emf;
//    }
//    @Override
//    public boolean preHandle(HttpServletRequest request,
//                             HttpServletResponse response,
//                             Object handler) {
//
//        SqlCountInspector.reset();   // Start bei 0
//        return true;
//    }
//
////    @Override
////    public void postHandle(HttpServletRequest request,
////                           HttpServletResponse response,
////                           Object handler,
////                           ModelAndView modelAndView) {
////
////        // Header so früh wie möglich setzen (bevor response committed ist)
////        response.setHeader("X-SQL-Statements", String.valueOf(SqlCountInspector.get()));
////    }
//
//
//    @Override
//    public void afterCompletion(HttpServletRequest request,
//                                HttpServletResponse response,
//                                Object handler,
//                                Exception ex) {
//
//        try {
//            int count = SqlCountInspector.get();
//
//            if (!response.isCommitted()) {
//                response.setHeader("X-SQL-Statements", String.valueOf(count));
//            }
//
//            System.out.printf("SQL_COUNT path=%s status=%d sql=%d%n",
//                    request.getRequestURI(), response.getStatus(), count);
//
//        } finally {
//            SqlCountInspector.clear(); // ThreadLocal entfernen
//        }
//    }
//}