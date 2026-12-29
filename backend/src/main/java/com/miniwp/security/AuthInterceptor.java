package com.miniwp.security;

import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws IOException {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String authorization = request.getHeader("Authorization");
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            writeExpired(response);
            return false;
        }
        try {
            Claims claims = jwtUtil.parse(authorization.substring(7));
            if (!JwtUtil.TYPE_ACCESS.equals(claims.get("type"))) {
                writeExpired(response);
                return false;
            }
            Long uid = Long.valueOf(claims.getSubject());
            UserContext.set(new LoginUser(uid, (String) claims.get("username"), (String) claims.get("role")));
            return true;
        } catch (Exception e) {
            writeExpired(response);
            return false;
        }
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        UserContext.clear();
    }

    private void writeExpired(HttpServletResponse response) throws IOException {
        response.setStatus(200);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"code\":\"8888\",\"msg\":\"登录已过期，请重新登录\",\"data\":null}");
    }
}
