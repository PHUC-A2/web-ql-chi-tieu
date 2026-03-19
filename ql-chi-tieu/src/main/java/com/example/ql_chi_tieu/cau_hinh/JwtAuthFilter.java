package com.example.ql_chi_tieu.cau_hinh;

import com.example.ql_chi_tieu.entity.NguoiDung;
import com.example.ql_chi_tieu.repository.NguoiDungRepository;
import com.example.ql_chi_tieu.service.DichVuTokenThuHoi;
import com.example.ql_chi_tieu.utils.HangSo;
import com.example.ql_chi_tieu.utils.JwtTokenProvider;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * Filter xác thực JWT - chạy mỗi request
 */
@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtTokenProvider jwtTokenProvider;
    private final NguoiDungRepository nguoiDungRepository;
    private final DichVuTokenThuHoi dichVuTokenThuHoi;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        // Lấy token từ cookie hoặc header
        String token = layTokenTuRequest(request);

        if (token != null && jwtTokenProvider.kiemTraToken(token) && !dichVuTokenThuHoi.daThuHoi(token)) {
            String email = jwtTokenProvider.layEmail(token);

            Optional<NguoiDung> nguoiDungOpt = nguoiDungRepository.findByEmail(email);
            if (nguoiDungOpt.isPresent()) {
                NguoiDung nguoiDung = nguoiDungOpt.get();
                String vaiTro = "ROLE_" + nguoiDung.getVaiTro().name();

                UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                        nguoiDung,
                        null,
                        List.of(new SimpleGrantedAuthority(vaiTro)));
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        }

        filterChain.doFilter(request, response);
    }

    private String layTokenTuRequest(HttpServletRequest request) {
        // Ưu tiên lấy từ cookie
        if (request.getCookies() != null) {
            Optional<Cookie> cookieOpt = Arrays.stream(request.getCookies())
                    .filter(c -> HangSo.JWT_COOKIE_NAME.equals(c.getName()))
                    .findFirst();
            if (cookieOpt.isPresent()) {
                return cookieOpt.get().getValue();
            }
        }

        // Fallback: lấy từ Authorization header
        String authHeader = request.getHeader(HangSo.AUTH_HEADER);
        if (authHeader != null && authHeader.startsWith(HangSo.BEARER_PREFIX)) {
            return authHeader.substring(HangSo.BEARER_PREFIX.length());
        }

        return null;
    }
}
