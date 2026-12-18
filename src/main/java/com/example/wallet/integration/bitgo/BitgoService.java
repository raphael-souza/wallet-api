package com.example.wallet.integration.bitgo;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.example.wallet.integration.bitgo.dto.BitgoMpcWalletRequest;

@Service
public class BitgoService {

  @Value("${bitgo.express.url}")
  private String baseUrl;
  @Value("${bitgo.express.access-token}")
  private String accessToken;
  @Value("${bitgo.express.enterprise-id}")
  private String enterpriseId;
  @Value("${bitgo.express.passphrase}")
  private String passphrase;
  @Value("${app.webhook.url}")
  private String webhookUrl;

  private final RestTemplate restTemplate;

  public BitgoService() {
    this.restTemplate = new RestTemplate();
  }

  public Map<String, Object> createMpcWallet(String label, String coin) {
    String selectedCoin = resolveCoin(coin);
    String path = "/api/v2/" + selectedCoin + "/wallet/generate?includeKeychains=false";

    BitgoMpcWalletRequest body = new BitgoMpcWalletRequest();
    body.setLabel(label);
    body.setCoin(selectedCoin);
    body.setEnterprise(this.enterpriseId);
    body.setPassphrase(this.passphrase);
    body.setMultisigType("tss");
    body.setType("hot");
    body.setWalletVersion(5);

    Map<String, Object> responseBody = expressHttpSend(HttpMethod.POST, path, body);

    // Mantem o mesmo formato de retorno { wallet: response } caso a resposta venha
    // na raiz
    if (responseBody != null && responseBody.containsKey("wallet")) {
      return responseBody;
    }

    Map<String, Object> result = new HashMap<String, Object>();
    result.put("wallet", responseBody);
    return result;
  }

  public Map<String, Object> createWebhookToWallet(String bitgoWalletId, String coin, String type) {
    String selectedCoin = resolveCoin(coin);
    String path = "/api/v2/" + selectedCoin + "/wallet/" + bitgoWalletId + "/webhooks";

    Map<String, Object> body = new HashMap<String, Object>();
    body.put("type", type);
    body.put("url", this.webhookUrl);

    return expressHttpSend(HttpMethod.POST, path, body);
  }

  public Map<String, Object> initializeWalletWithEnergyFee(String bitgoWalletId, String coin) {
    // TODO Auto-generated method stub
    throw new UnsupportedOperationException("Unimplemented method 'initializeWalletWithEnergyFee'");
  }

  public Map<String, Object> syncWalletBalance(String bitgoWalletId, String coin) {
    // TODO Auto-generated method stub
    throw new UnsupportedOperationException("Unimplemented method 'syncWalletBalance'");
  }

  private String resolveCoin(String coin) {
    return (coin != null && !coin.trim().isEmpty()) ? coin : "ttrx"; // PROD: "trx"
  }

  private Map<String, Object> expressHttpSend(HttpMethod method, String path, Object body) {
    String url = this.baseUrl + path;

    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.APPLICATION_JSON);
    headers.set("Authorization", "Bearer " + this.accessToken);

    HttpEntity<Object> requestEntity = new HttpEntity<Object>(body, headers);

    ResponseEntity<Map<String, Object>> response = this.restTemplate.exchange(
        url,
        method,
        requestEntity,
        new ParameterizedTypeReference<Map<String, Object>>() {
        });

    return response.getBody();
  }
}
