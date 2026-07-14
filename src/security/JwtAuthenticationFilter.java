package com.rikkei.security;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.security.SignatureException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final String SECRET_KEY = "rikkei_secret_key_super_secure_do_not_share";
    private final AuthenticationEntryPoint authenticationEntryPoint;

    // Inject EntryPoint thông qua Constructor
    public JwtAuthenticationFilter(AuthenticationEntryPoint authenticationEntryPoint) {
        this.authenticationEntryPoint = authenticationEntryPoint;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);

            try {
                // Parse JWT và kiểm tra chữ ký cùng hạn sử dụng
                String username = Jwts.parser()
                        .setSigningKey(SECRET_KEY)
                        .parseClaimsJws(token)
                        .getBody()
                        .getSubject();

                if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                    // Logic set Authentication vào SecurityContext (đã rút gọn)
                }
            } catch (SignatureException ex) {
                handleJwtException(request, response, ex, "Invalid JWT Signature (Chữ ký token không hợp lệ)");
                return; // Ngắt Filter Chain
            } catch (ExpiredJwtException ex) {
                handleJwtException(request, response, ex, "JWT Token has expired (Token đã hết hạn)");
                return;
            } catch (MalformedJwtException ex) {
                handleJwtException(request, response, ex, "Malformed JWT Token (Cấu trúc token bị lỗi)");
                return;
            } catch (UnsupportedJwtException ex) {
                handleJwtException(request, response, ex, "Unsupported JWT Token (Token không được hỗ trợ)");
                return;
            } catch (IllegalArgumentException ex) {
                handleJwtException(request, response, ex, "JWT claims string is empty (Chuỗi claims trống)");
                return;
            }
        }

        filterChain.doFilter(request, response);
    }

    /**
     * Phương thức phụ trợ đóng gói lỗi JWT và ủy quyền xử lý cho EntryPoint
     */
    private void handleJwtException(HttpServletRequest request,
                                    HttpServletResponse response,
                                    Exception exception,
                                    String friendlyMessage) throws IOException, ServletException {
        // Gắn thông báo lỗi thân thiện vào Request attribute
        request.setAttribute("jwt_error_message", friendlyMessage);

        // Wrap ngoại lệ gốc thành BadCredentialsException (thuộc lớp AuthenticationException)
        BadCredentialsException authException = new BadCredentialsException(friendlyMessage, exception);

        // Gọi EntryPoint để render JSON lỗi thống nhất
        authenticationEntryPoint.commence(request, response, authException);
    }
}