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

  private final RestTemplate restTemplate;

  public BitgoService() {
    this.restTemplate = new RestTemplate();
  }

  public Map<String, Object> createMpcWallet(String label, String coin) {
    String selectedCoin = (coin != null && !coin.trim().isEmpty()) ? coin : "ttrx"; // PROD: "trx"
    String url = this.baseUrl + "/api/v2/" + selectedCoin + "/wallet/generate?includeKeychains=false";

    BitgoMpcWalletRequest body = new BitgoMpcWalletRequest();
    // 1. monta o body da requisicao
    body.setLabel(label);
    body.setCoin(selectedCoin);
    body.setEnterprise(this.enterpriseId);
    body.setPassphrase(this.passphrase);
    body.setMultisigType("tss");
    body.setType("hot");
    body.setWalletVersion(5);

    // 2. monta o header da requisicao
    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.APPLICATION_JSON);
    headers.set("Authorization", "Bearer " + this.accessToken);

    // 3. Empacota body + headers
    HttpEntity<BitgoMpcWalletRequest> requestEntity = new HttpEntity<BitgoMpcWalletRequest>(body, headers);

    // 4. Executa o POST contra o container bitgo-express
    ResponseEntity<Map<String, Object>> response = this.restTemplate.exchange(
        url,
        HttpMethod.POST,
        requestEntity,
        new ParameterizedTypeReference<Map<String, Object>>() {
        });

    Map<String, Object> responseBody = response.getBody();

    // Mantem o mesmo formato de retorno { wallet: response } caso a resposta venha
    // na raiz
    Map<String, Object> result = new HashMap<String, Object>();
    if (responseBody != null && responseBody.containsKey("wallet")) {
      return responseBody;
    }

    result.put("wallet", responseBody);
    return result;
  }

  public Map<String, Object> createInitialWebhooksToWallet(String bitgoWalletId, String coin) {
    // TODO Auto-generated method stub
    throw new UnsupportedOperationException("Unimplemented method 'createInitialWebhooksToWallet'");
  }

  public Map<String, Object> initializeWalletWithEnergyFee(String bitgoWalletId, String coin) {
    // TODO Auto-generated method stub
    throw new UnsupportedOperationException("Unimplemented method 'initializeWalletWithEnergyFee'");
  }

  public Map<String, Object> syncWalletBalance(String bitgoWalletId, String coin) {
    // TODO Auto-generated method stub
    throw new UnsupportedOperationException("Unimplemented method 'syncWalletBalance'");
  }
}
