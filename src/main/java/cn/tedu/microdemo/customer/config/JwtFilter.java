package cn.tedu.microdemo.customer.config;

import cn.tedu.microdemo.customer.util.JwtUtil;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * JWT 认证过滤器（用户端）
 * <p>
 * 仅对用户端需要认证的路径（/api/address、/api/order、/api/user/ 非注册登录）校验用户 token。
 * 公开路径和商家端路径直接放行，由 JwtAuthenticationFilter 处理商家端认证。
 */
public class JwtFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String path = request.getRequestURI();

        // 只对用户端需要认证的路径做 token 校验
        boolean isUserPath = path.startsWith("/api/address") || path.startsWith("/api/order/")
                || (path.startsWith("/api/user/") && !path.startsWith("/api/user/register")
                    && !path.startsWith("/api/user/login"));

        if (!isUserPath) {
            chain.doFilter(request, response);
            return;
        }

        String auth = request.getHeader("Authorization");
        if (auth != null && auth.startsWith("Bearer ")) {
            try {
                Claims claims = JwtUtil.parseToken(auth.substring(7));
                request.setAttribute("userId", Long.valueOf(claims.getSubject()));
            } catch (Exception ignored) {
                response.setStatus(401);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":401,\"message\":\"token无效\"}");
                return;
            }
        } else {
            response.setStatus(401);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"message\":\"未提供token\"}");
            return;
        }
        chain.doFilter(request, response);
    }
}
