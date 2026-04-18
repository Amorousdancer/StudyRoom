package com.example.studyroom.config;

import com.example.studyroom.security.JwtAuthenticationEntryPoint;
import com.example.studyroom.security.JwtAuthenticationFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Autowired
    private JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;

    @Value("${cors.allowed-origins}")
    private String allowedOrigins;

    @Value("${cors.allowed-methods}")
    private String allowedMethods;

    @Value("${cors.allowed-headers}")
    private String allowedHeaders;

    @Value("${cors.allow-credentials}")
    private boolean allowCredentials;

    @Value("${cors.max-age}")
    private long maxAge;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .csrf(csrf -> csrf.disable())
            .exceptionHandling(exception -> exception
                .authenticationEntryPoint(jwtAuthenticationEntryPoint)
            )
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            .authorizeHttpRequests(authz -> authz
                // 公开接口（无需认证）
                .requestMatchers(
                    "/api/users/register",
                    "/api/users/login",
                    "/api/users/username/**",
                    "/api/admin/login",
                    "/error"
                ).permitAll()
                // 座位 GET 请求公开（用户浏览选座）
                .requestMatchers(HttpMethod.GET,
                    "/api/seats",
                    "/api/seats/*",
                    "/api/seats/page",
                    "/api/seats/area/*",
                    "/api/seats/status/*",
                    "/api/seats/type/*"
                ).permitAll()
                // 套餐 GET 请求公开（用户浏览套餐）
                .requestMatchers(HttpMethod.GET,
                    "/api/packages",
                    "/api/packages/*",
                    "/api/packages/page",
                    "/api/packages/enabled"
                ).permitAll()
                // 健康检查公开
                .requestMatchers("/api/monitoring/system/health").permitAll()
                // 座位/套餐的写操作需 ADMIN
                .requestMatchers("/api/seats/**").hasRole("ADMIN")
                .requestMatchers("/api/packages/**").hasRole("ADMIN")
                // 用户通知需登录
                .requestMatchers("/api/notifications/user/**").authenticated()
                // 通知管理操作需 ADMIN
                .requestMatchers("/api/notifications/admin/**", "/api/notifications/broadcast/**", "/api/notifications/cleanup/**").hasRole("ADMIN")
                .requestMatchers("/api/notifications/**").authenticated()
                // 订单和预约需登录
                .requestMatchers("/api/orders/**").authenticated()
                .requestMatchers("/api/seat-reservation/**").authenticated()
                // 管理员接口需 ADMIN
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                // 监控接口需 ADMIN（健康检查已单独放开）
                .requestMatchers("/api/monitoring/**").hasRole("ADMIN")
                // 模拟支付宝支付（用户端）
                .requestMatchers("/api/alipay/**").authenticated()
                // 用户余额操作需 ADMIN（充值/扣费是管理功能）
                .requestMatchers("/api/users/me/recharge").authenticated()
                .requestMatchers("/api/users/*/recharge", "/api/users/*/deduct", "/api/users/*/reset-password").hasRole("ADMIN")
                // 操作日志需 ADMIN
                .requestMatchers("/api/operation-logs/**").hasRole("ADMIN")
                // 自动释放管理端点需 ADMIN
                .requestMatchers("/api/auto-release/**").hasRole("ADMIN")
                // 抱表接口需 ADMIN
                .requestMatchers("/api/reports/**").hasRole("ADMIN")
                // 其他所有请求需认证
                .anyRequest().authenticated()
            )
            .httpBasic(httpBasic -> httpBasic.disable())
            .formLogin(formLogin -> formLogin.disable())
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        
        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Arrays.asList(allowedOrigins.split(",")));
        configuration.setAllowedMethods(Arrays.asList(allowedMethods.split(",")));
        if ("*".equals(allowedHeaders)) {
            configuration.setAllowedHeaders(Arrays.asList("*"));
        } else {
            configuration.setAllowedHeaders(Arrays.asList(allowedHeaders.split(",")));
        }
        configuration.setAllowCredentials(allowCredentials);
        configuration.setMaxAge(maxAge);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
