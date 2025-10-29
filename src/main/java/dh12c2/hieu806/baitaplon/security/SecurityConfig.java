package dh12c2.hieu806.baitaplon.security;

import jakarta.servlet.Filter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtFilter jwtFilter;
    private static final Logger logger = LoggerFactory.getLogger(SecurityConfig.class);

    public SecurityConfig(JwtFilter jwtFilter) {
        this.jwtFilter = jwtFilter;
    }

    // ✅ Mã hóa mật khẩu
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // ✅ Authentication Manager
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    // ✅ Cấu hình chính của Spring Security
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // CORS + CSRF
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(csrf -> csrf.disable())

                // Stateless session
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // Cấu hình quyền truy cập
                .authorizeHttpRequests(auth -> auth

                        // 🟢 API Public (cho phép truy cập tự do)
                        .requestMatchers(
                                "/api/public/**",
                                "/api/auth/**",
                                "/api/payment/momo/ipn",
                                "/api/chat/**",          // ✅ Đảm bảo match đúng /api/chat
                                "/uploads/**",
                                "/error"
                        ).permitAll()

                        // ✅ Danh mục sản phẩm (ai cũng xem được)
                        .requestMatchers(HttpMethod.GET, "/api/categories/**").permitAll()

                        // 🔒 Quản lý danh mục (ADMIN)
                        .requestMatchers(HttpMethod.POST, "/api/categories/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/categories/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/categories/**").hasRole("ADMIN")

                        // ✅ Đánh giá: GET public, POST cần login
                        .requestMatchers(HttpMethod.GET, "/api/reviews/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/reviews/**").hasAnyRole("USER", "ADMIN")

                        // 👥 Quản lý khách hàng
                        .requestMatchers("/api/customers/**").hasRole("ADMIN")

                        // 🛍️ Đơn hàng
                        .requestMatchers("/api/orders/**").permitAll()

                        // 👤 Người dùng & Giỏ hàng
                        .requestMatchers("/api/users/**").hasAnyRole("USER", "ADMIN")
                        .requestMatchers("/api/cart/**").hasAnyRole("USER", "ADMIN")

                        // ⚙️ Admin + thống kê
                        .requestMatchers("/api/admin/stats/**").permitAll()
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")

                        // 🚫 Các request còn lại cần đăng nhập
                        .anyRequest().authenticated()
                );

        // 🧾 Ghi log request
        http.addFilterBefore(loggingFilter(), UsernamePasswordAuthenticationFilter.class);

        // 🔐 JWT Filter
        http.addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    // 🧩 Bộ lọc log request/response
    private Filter loggingFilter() {
        return (request, response, chain) -> {
            HttpServletRequest req = (HttpServletRequest) request;
            HttpServletResponse res = (HttpServletResponse) response;
            String authHeader = req.getHeader("Authorization");

            logger.info("👉 [{}] {} | Token: {}",
                    req.getMethod(),
                    req.getRequestURI(),
                    (authHeader != null ? authHeader.substring(0, Math.min(25, authHeader.length())) + "..." : "null")
            );

            chain.doFilter(request, response);
            logger.info("⬅️ [{}] Response status: {}", req.getRequestURI(), res.getStatus());
        };
    }

    // 🌐 CORS cho frontend React
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("http://localhost:3000"));
        config.addAllowedOriginPattern("*");
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
