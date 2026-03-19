package com.example.ql_chi_tieu.cau_hinh;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Cấu hình Spring Security - JWT stateless
 */
@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class CauHinhBaoMat {

    private final JwtAuthFilter jwtAuthFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .cors(cors -> {
                })
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // Cho phép truy cập các trang công khai
                        .requestMatchers(
                                "/", "/auth/**",
                                "/css/**", "/js/**", "/images/**", "/fonts/**", "/uploads/**",
                                "/favicon.ico", "/error")
                        .permitAll()
                        // Chỉ admin mới vào được /admin
                        .requestMatchers("/admin/**").hasRole("QUAN_TRI")
                        // Các trang khác cần đăng nhập
                        .anyRequest().authenticated())
                // Chuyển hướng về trang login khi chưa xác thực
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((request, response, authException) -> {
                            // Nếu là AJAX request, trả về 401
                            if ("XMLHttpRequest".equals(request.getHeader("X-Requested-With"))
                                    || request.getHeader("Accept") != null
                                            && request.getHeader("Accept").contains("application/json")) {
                                response.setStatus(401);
                                response.setContentType("application/json;charset=UTF-8");
                                response.getWriter()
                                        .write("{\"loi\":\"Vui lòng đăng nhập\",\"chuyenHuong\":\"/auth/login\"}");
                            } else {
                                response.sendRedirect("/auth/login");
                            }
                        }))
                // Thêm JWT filter trước UsernamePasswordAuthenticationFilter
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }
}
