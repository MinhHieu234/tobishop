package dh12c2.hieu806.baitaplon.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class JwtFilter extends OncePerRequestFilter {

    @Autowired
    private JwtService jwtService;

    @Autowired
    private UserDetailsServiceImpl userDetailsService;

    private static final Logger logger = LoggerFactory.getLogger(JwtFilter.class);

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain)
            throws ServletException, IOException {

        String path = request.getRequestURI();

        // ⚠️ Bỏ qua các route public không cần JWT (chatbot, auth, public API)
        if (path.startsWith("/api/auth") ||
                path.startsWith("/api/public") ||
                path.startsWith("/api/chat") ||
                path.startsWith("/uploads") ||
                path.startsWith("/error")) {

            chain.doFilter(request, response);
            return;
        }

        // 🧩 Lấy JWT từ Header Authorization
        String authHeader = request.getHeader("Authorization");
        String token = null;
        String username = null;

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            token = authHeader.substring(7);
            try {
                username = jwtService.extractUsername(token);
            } catch (Exception e) {
                logger.warn("⚠️ Token không hợp lệ: {}", e.getMessage());
            }
        }

        // 🧠 Nếu có username và chưa xác thực trong context
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);

            if (jwtService.validateToken(token, userDetails)) {
                // ✅ Lấy danh sách roles từ token
                List<String> roles = jwtService.extractRoles(token);
                if (roles == null) roles = Collections.emptyList();

                // ✅ Đảm bảo mỗi role có prefix ROLE_
                List<SimpleGrantedAuthority> authorities = roles.stream()
                        .map(role -> role.startsWith("ROLE_") ? role : "ROLE_" + role)
                        .map(SimpleGrantedAuthority::new)
                        .collect(Collectors.toList());

                // ✅ Tạo Authentication token
                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(userDetails, null, authorities);

                // ⚙️ Thêm chi tiết request
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                // ✅ Gán Authentication vào context
                SecurityContextHolder.getContext().setAuthentication(authToken);

                logger.info("✅ Xác thực thành công: user={} | roles={}", username, authorities);
            } else {
                logger.warn("❌ Token không hợp lệ cho user={}", username);
            }
        }

        // ✅ Tiếp tục filter chain
        chain.doFilter(request, response);
    }
}
