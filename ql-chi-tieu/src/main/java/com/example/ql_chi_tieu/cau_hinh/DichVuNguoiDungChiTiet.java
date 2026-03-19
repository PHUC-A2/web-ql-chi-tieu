package com.example.ql_chi_tieu.cau_hinh;

import com.example.ql_chi_tieu.entity.NguoiDung;
import com.example.ql_chi_tieu.repository.NguoiDungRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * UserDetailsService để Spring Security không tự tạo inMemoryUserDetailsManager
 */
@Service
@RequiredArgsConstructor
public class DichVuNguoiDungChiTiet implements UserDetailsService {

    private final NguoiDungRepository nguoiDungRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        NguoiDung nguoiDung = nguoiDungRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy người dùng: " + email));

        return User.builder()
                .username(nguoiDung.getEmail())
                .password(nguoiDung.getMatKhau())
                .authorities(List.of(new SimpleGrantedAuthority("ROLE_" + nguoiDung.getVaiTro().name())))
                .build();
    }
}
