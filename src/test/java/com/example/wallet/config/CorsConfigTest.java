package com.example.wallet.config;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Collections;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.wallet.controller.WalletController;
import com.example.wallet.dto.WalletResponse;
import com.example.wallet.service.WalletService;
import com.example.wallet.usecase.CreateWalletUsecase;

@WebMvcTest(controllers = WalletController.class)
@TestPropertySource(properties = {
    "app.cors.allowed-origins=http://localhost:3002"
})
class CorsConfigTest {

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private WalletService walletService;

  @MockitoBean
  private CreateWalletUsecase createWalletUsecase;

  @Test
  void shouldAllowPreflightRequestFromConfiguredOrigin() throws Exception {
    this.mockMvc.perform(options("/api/v1/wallets")
        .header(HttpHeaders.ORIGIN, "http://localhost:3002")
        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST")
        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS, "Content-Type,Authorization"))
        .andExpect(status().isOk())
        .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "http://localhost:3002"))
        .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_CREDENTIALS, "true"));
  }

  @Test
  void shouldIncludeCorsHeaderOnActualGetRequestFromConfiguredOrigin() throws Exception {
    when(this.walletService.findAll()).thenReturn(Collections.<WalletResponse>emptyList());

    this.mockMvc.perform(get("/api/v1/wallets")
        .header(HttpHeaders.ORIGIN, "http://localhost:3002"))
        .andExpect(status().isOk())
        .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "http://localhost:3002"))
        .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_CREDENTIALS, "true"));
  }

  @Test
  void shouldRejectPreflightRequestFromUnauthorizedOrigin() throws Exception {
    this.mockMvc.perform(options("/api/v1/wallets")
        .header(HttpHeaders.ORIGIN, "http://unauthorized.example.com")
        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST"))
        .andExpect(status().isForbidden())
        .andExpect(header().doesNotExist(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN));
  }
}
