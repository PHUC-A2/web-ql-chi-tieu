package com.example.ql_chi_tieu.controller;

import com.example.ql_chi_tieu.dto.DoiMatKhauRequest;
import com.example.ql_chi_tieu.dto.QuenMatKhauRequest;
import com.example.ql_chi_tieu.entity.NguoiDung;
import com.example.ql_chi_tieu.entity.VaiTro;
import com.example.ql_chi_tieu.repository.NguoiDungRepository;
import com.example.ql_chi_tieu.service.DichVuXacThuc;
import com.example.ql_chi_tieu.utils.JwtTokenProvider;
import com.example.ql_chi_tieu.utils.LayNguoiDungHienTai;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
class BaoMatApiControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private DichVuXacThuc dichVuXacThuc;

    @MockitoBean
    private JwtTokenProvider jwtTokenProvider;

    @MockitoBean
    private NguoiDungRepository nguoiDungRepository;

    @MockitoBean
    private PasswordEncoder passwordEncoder;

    @Test
    void quenMatKhau_ShouldReturnOk_WhenEmailHopLe() throws Exception {
        QuenMatKhauRequest request = new QuenMatKhauRequest();
        request.setEmail("demo@example.com");

        mockMvc.perform(post("/auth/forgot-password")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("demo@example.com"));

        verify(dichVuXacThuc, times(1)).guiOTPDatLaiMatKhau("demo@example.com");
    }

    @Test
    void refreshToken_ShouldReturnOk_WhenNguoiDungHopLe() throws Exception {
        NguoiDung nguoiDung = new NguoiDung();
        nguoiDung.setEmail("user@example.com");
        nguoiDung.setVaiTro(VaiTro.NGUOI_DUNG);

        when(jwtTokenProvider.taoToken("user@example.com", VaiTro.NGUOI_DUNG)).thenReturn("token-moi");

        try (MockedStatic<LayNguoiDungHienTai> mockedLayNguoiDung = Mockito.mockStatic(LayNguoiDungHienTai.class)) {
            mockedLayNguoiDung.when(LayNguoiDungHienTai::lay).thenReturn(nguoiDung);

            mockMvc.perform(post("/auth/refresh-token"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.thanhCong").value(true));
        }

        verify(jwtTokenProvider, times(1)).taoToken("user@example.com", VaiTro.NGUOI_DUNG);
    }

    @Test
    void doiMatKhau_ShouldReturnOk_WhenThongTinHopLe() throws Exception {
        NguoiDung nguoiDung = new NguoiDung();
        nguoiDung.setEmail("user@example.com");
        nguoiDung.setMatKhau("hash-cu");

        DoiMatKhauRequest request = new DoiMatKhauRequest();
        request.setMatKhauHienTai("MatkhauCu123");
        request.setMatKhauMoi("MatkhauMoi123!");
        request.setXacNhanMatKhauMoi("MatkhauMoi123!");

        when(passwordEncoder.matches("MatkhauCu123", "hash-cu")).thenReturn(true);
        when(passwordEncoder.encode("MatkhauMoi123!")).thenReturn("hash-moi");
        when(nguoiDungRepository.save(any(NguoiDung.class))).thenReturn(nguoiDung);

        try (MockedStatic<LayNguoiDungHienTai> mockedLayNguoiDung = Mockito.mockStatic(LayNguoiDungHienTai.class)) {
            mockedLayNguoiDung.when(LayNguoiDungHienTai::lay).thenReturn(nguoiDung);

            mockMvc.perform(post("/api/profile/doi-mat-khau")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.thongBao").value("Đổi mật khẩu thành công"));
        }

        verify(passwordEncoder, times(1)).encode("MatkhauMoi123!");
        verify(nguoiDungRepository, times(1)).save(eq(nguoiDung));
    }

    @Test
    void doiMatKhau_ShouldReturnBadRequest_WhenMatKhauCuSai() throws Exception {
        NguoiDung nguoiDung = new NguoiDung();
        nguoiDung.setMatKhau("hash-cu");

        DoiMatKhauRequest request = new DoiMatKhauRequest();
        request.setMatKhauHienTai("SaiMatKhau");
        request.setMatKhauMoi("MatkhauMoi123!");
        request.setXacNhanMatKhauMoi("MatkhauMoi123!");

        when(passwordEncoder.matches("SaiMatKhau", "hash-cu")).thenReturn(false);

        try (MockedStatic<LayNguoiDungHienTai> mockedLayNguoiDung = Mockito.mockStatic(LayNguoiDungHienTai.class)) {
            mockedLayNguoiDung.when(LayNguoiDungHienTai::lay).thenReturn(nguoiDung);

            mockMvc.perform(post("/api/profile/doi-mat-khau")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.loi").value("Mật khẩu hiện tại không đúng"));
        }

        verify(nguoiDungRepository, never()).save(any(NguoiDung.class));
    }
}
