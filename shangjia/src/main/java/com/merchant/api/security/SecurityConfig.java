package com.merchant.api.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Spring Security 配置
 * <p>
 * - 注册/登录接口放行
 * - 其余接口必须携带有效 JWT（ROLE_MERCHANT）
 * - 无状态会话（不使用 HttpSession）
 * - 关闭 CSRF（RESTful API 不需要）
 */
@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf().disable()
            .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            .and()
            .authorizeRequests()
                // 认证相关接口放行
                .antMatchers("/api/auth/**").permitAll()
                // Swagger / OpenAPI 放行
                .antMatchers("/swagger-ui/**", "/api-docs/**", "/v3/api-docs/**").permitAll()
                // 静态资源（模拟上传的图片）放行
                .antMatchers("/static/uploads/**").permitAll()
                // 图片上传接口：需要认证
                .antMatchers(HttpMethod.POST, "/api/upload/**").hasAuthority("ROLE_MERCHANT")
                // 其余所有接口需要 ROLE_MERCHANT 角色
                .antMatchers("/api/**").hasAuthority("ROLE_MERCHANT")
                .anyRequest().authenticated()
            .and()
            // 将 JWT 过滤器插入 UsernamePasswordAuthenticationFilter 之前
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
