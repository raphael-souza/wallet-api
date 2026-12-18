package com.example.wallet.integration.bitgo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withBadRequest;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.client.response.MockRestResponseCreators;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

class BitgoServiceTest {

  private BitgoService bitgoService;
  private MockRestServiceServer mockServer;

  @BeforeEach
  void setUp() {
    this.bitgoService = new BitgoService();
    ReflectionTestUtils.setField(this.bitgoService, "baseUrl", "http://localhost:3080");
    ReflectionTestUtils.setField(this.bitgoService, "accessToken", "test-access-token");
    ReflectionTestUtils.setField(this.bitgoService, "enterpriseId", "ent-123");
    ReflectionTestUtils.setField(this.bitgoService, "passphrase", "super-secret");
    ReflectionTestUtils.setField(this.bitgoService, "webhookUrl", "http://localhost:8080/api/v1/webhooks/bitgo");

    RestTemplate restTemplate = (RestTemplate) ReflectionTestUtils.getField(this.bitgoService, "restTemplate");
    this.mockServer = MockRestServiceServer.bindTo(restTemplate).build();
  }

  @Test
  void shouldCreateMpcWalletWithProvidedCoinAndReturnWalletResponseDirectly() {
    String responseJson = "{\"wallet\":{\"id\":\"bitgo-wallet-1\",\"label\":\"Main Wallet\",\"coin\":\"trx\"}}";

    this.mockServer.expect(requestTo("http://localhost:3080/api/v2/trx/wallet/generate?includeKeychains=false"))
        .andExpect(method(HttpMethod.POST))
        .andExpect(header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE))
        .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer test-access-token"))
        .andExpect(jsonPath("$.label").value("Main Wallet"))
        .andExpect(jsonPath("$.coin").value("trx"))
        .andExpect(jsonPath("$.enterprise").value("ent-123"))
        .andExpect(jsonPath("$.passphrase").value("super-secret"))
        .andExpect(jsonPath("$.multisigType").value("tss"))
        .andExpect(jsonPath("$.type").value("hot"))
        .andExpect(jsonPath("$.walletVersion").value(5))
        .andRespond(withSuccess(responseJson, MediaType.APPLICATION_JSON));

    Map<String, Object> result = this.bitgoService.createMpcWallet("Main Wallet", "trx");

    this.mockServer.verify();
    assertThat(result).containsKey("wallet");
    @SuppressWarnings("unchecked")
    Map<String, Object> wallet = (Map<String, Object>) result.get("wallet");
    assertThat(wallet.get("id")).isEqualTo("bitgo-wallet-1");
    assertThat(wallet.get("coin")).isEqualTo("trx");
  }

  @Test
  void shouldUseDefaultCoinTtrxWhenCoinIsNull() {
    String responseJson = "{\"wallet\":{\"id\":\"bitgo-wallet-2\"}}";

    this.mockServer.expect(requestTo("http://localhost:3080/api/v2/ttrx/wallet/generate?includeKeychains=false"))
        .andExpect(method(HttpMethod.POST))
        .andExpect(jsonPath("$.coin").value("ttrx"))
        .andRespond(withSuccess(responseJson, MediaType.APPLICATION_JSON));

    Map<String, Object> result = this.bitgoService.createMpcWallet("Null Coin Wallet", null);

    this.mockServer.verify();
    assertThat(result).containsKey("wallet");
  }

  @Test
  void shouldUseDefaultCoinTtrxWhenCoinIsBlank() {
    String responseJson = "{\"wallet\":{\"id\":\"bitgo-wallet-3\"}}";

    this.mockServer.expect(requestTo("http://localhost:3080/api/v2/ttrx/wallet/generate?includeKeychains=false"))
        .andExpect(method(HttpMethod.POST))
        .andExpect(jsonPath("$.coin").value("ttrx"))
        .andRespond(withSuccess(responseJson, MediaType.APPLICATION_JSON));

    Map<String, Object> result = this.bitgoService.createMpcWallet("Blank Coin Wallet", "   ");

    this.mockServer.verify();
    assertThat(result).containsKey("wallet");
  }

  @Test
  void shouldWrapResponseUnderWalletKeyWhenWalletKeyIsAbsent() {
    String responseJson = "{\"id\":\"root-wallet-1\",\"type\":\"hot\"}";

    this.mockServer.expect(requestTo("http://localhost:3080/api/v2/teth/wallet/generate?includeKeychains=false"))
        .andExpect(method(HttpMethod.POST))
        .andRespond(withSuccess(responseJson, MediaType.APPLICATION_JSON));

    Map<String, Object> result = this.bitgoService.createMpcWallet("Root Wallet", "teth");

    this.mockServer.verify();
    assertThat(result).containsKey("wallet");
    @SuppressWarnings("unchecked")
    Map<String, Object> wallet = (Map<String, Object>) result.get("wallet");
    assertThat(wallet.get("id")).isEqualTo("root-wallet-1");
    assertThat(wallet.get("type")).isEqualTo("hot");
  }

  @Test
  void shouldWrapNullBodyUnderWalletKeyWhenResponseBodyIsNull() {
    this.mockServer.expect(requestTo("http://localhost:3080/api/v2/ttrx/wallet/generate?includeKeychains=false"))
        .andExpect(method(HttpMethod.POST))
        .andRespond(MockRestResponseCreators.withStatus(HttpStatus.OK));

    Map<String, Object> result = this.bitgoService.createMpcWallet("Empty Body Wallet", "ttrx");

    this.mockServer.verify();
    assertThat(result).containsKey("wallet");
    assertThat(result.get("wallet")).isNull();
  }

  @Test
  void shouldPropagateExceptionWhenBitgoReturnsError() {
    this.mockServer.expect(requestTo("http://localhost:3080/api/v2/ttrx/wallet/generate?includeKeychains=false"))
        .andExpect(method(HttpMethod.POST))
        .andRespond(withBadRequest().body("{\"error\":\"invalid request\"}").contentType(MediaType.APPLICATION_JSON));

    assertThatThrownBy(() -> this.bitgoService.createMpcWallet("Invalid Wallet", "ttrx"))
        .isInstanceOf(HttpClientErrorException.class);

    this.mockServer.verify();
  }

  @Test
  void shouldCreateWebhookToWalletWithProvidedCoinAndType() {
    String responseJson = "{\"id\":\"wh-1\",\"type\":\"transfer\",\"url\":\"http://localhost:8080/api/v1/webhooks/bitgo\",\"state\":\"active\"}";

    this.mockServer.expect(requestTo("http://localhost:3080/api/v2/trx/wallet/bitgo-wallet-1/webhooks"))
        .andExpect(method(HttpMethod.POST))
        .andExpect(header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE))
        .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer test-access-token"))
        .andExpect(jsonPath("$.type").value("transfer"))
        .andExpect(jsonPath("$.url").value("http://localhost:8080/api/v1/webhooks/bitgo"))
        .andRespond(withSuccess(responseJson, MediaType.APPLICATION_JSON));

    Map<String, Object> result = this.bitgoService.createWebhookToWallet("bitgo-wallet-1", "trx", "transfer");

    this.mockServer.verify();
    assertThat(result).containsEntry("id", "wh-1");
    assertThat(result).containsEntry("type", "transfer");
    assertThat(result).containsEntry("url", "http://localhost:8080/api/v1/webhooks/bitgo");
  }

  @Test
  void shouldUseDefaultCoinTtrxWhenCreatingWebhookWithBlankCoin() {
    String responseJson = "{\"id\":\"wh-2\",\"type\":\"pendingapproval\"}";

    this.mockServer.expect(requestTo("http://localhost:3080/api/v2/ttrx/wallet/bitgo-wallet-2/webhooks"))
        .andExpect(method(HttpMethod.POST))
        .andExpect(jsonPath("$.type").value("pendingapproval"))
        .andExpect(jsonPath("$.url").value("http://localhost:8080/api/v1/webhooks/bitgo"))
        .andRespond(withSuccess(responseJson, MediaType.APPLICATION_JSON));

    Map<String, Object> result = this.bitgoService.createWebhookToWallet("bitgo-wallet-2", "  ", "pendingapproval");

    this.mockServer.verify();
    assertThat(result).containsEntry("id", "wh-2");
    assertThat(result).containsEntry("type", "pendingapproval");
  }

  @Test
  void shouldPropagateExceptionWhenBitgoReturnsErrorOnCreateWebhook() {
    this.mockServer.expect(requestTo("http://localhost:3080/api/v2/ttrx/wallet/bitgo-wallet-3/webhooks"))
        .andExpect(method(HttpMethod.POST))
        .andRespond(withBadRequest().body("{\"error\":\"invalid webhook\"}").contentType(MediaType.APPLICATION_JSON));

    assertThatThrownBy(() -> this.bitgoService.createWebhookToWallet("bitgo-wallet-3", "ttrx", "transfer"))
        .isInstanceOf(HttpClientErrorException.class);

    this.mockServer.verify();
  }
}
