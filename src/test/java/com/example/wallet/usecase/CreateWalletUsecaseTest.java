package com.example.wallet.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.wallet.config.WalletProperties;
import com.example.wallet.dto.WalletRequest;
import com.example.wallet.dto.WalletResponse;
import com.example.wallet.entity.Wallet;
import com.example.wallet.entity.WalletAsset;
import com.example.wallet.integration.BitgoService;
import com.example.wallet.repository.WalletRepository;

@ExtendWith(MockitoExtension.class)
class CreateWalletUsecaseTest {

  @Mock
  private WalletRepository walletRepository;

  @Mock
  private BitgoService bitgoService;

  private WalletProperties walletProperties;
  private CreateWalletUsecase createWalletUsecase;

  @BeforeEach
  void setUp() {
    this.walletProperties = new WalletProperties();
    this.walletProperties.setDefaultAssets(Arrays.asList("ttrx", "tusdt", "tbtc"));
    this.createWalletUsecase = new CreateWalletUsecase(
        this.walletRepository,
        this.bitgoService,
        this.walletProperties);
  }

  @Test
  void shouldInitializeDefaultWalletAssetsWhenCreatingWallet() {
    Map<String, Object> walletMap = new HashMap<String, Object>();
    walletMap.put("id", "bitgo-123");
    walletMap.put("receiveAddress", "TAddress123");
    walletMap.put("type", "hot");
    walletMap.put("role", "admin");

    Map<String, Object> bitgoResponse = new HashMap<String, Object>();
    bitgoResponse.put("wallet", walletMap);

    when(this.bitgoService.createMpcWallet("Main Wallet", "ttrx")).thenReturn(bitgoResponse);
    when(this.walletRepository.save(any(Wallet.class))).thenAnswer(invocation -> invocation.getArgument(0));

    WalletRequest request = new WalletRequest("Main Wallet", "ttrx", "testnet");
    WalletResponse response = this.createWalletUsecase.execute(request);

    ArgumentCaptor<Wallet> walletCaptor = ArgumentCaptor.forClass(Wallet.class);
    verify(this.walletRepository).save(walletCaptor.capture());

    Wallet savedWallet = walletCaptor.getValue();
    assertThat(response.label()).isEqualTo("Main Wallet");
    assertThat(savedWallet.getWalletAssets()).hasSize(3);
    assertThat(savedWallet.getWalletAssets())
        .extracting(WalletAsset::getToken)
        .containsExactly("ttrx", "tusdt", "tbtc");
    for (WalletAsset asset : savedWallet.getWalletAssets()) {
      assertThat(asset.getBalance()).isEqualByComparingTo(BigDecimal.ZERO);
      assertThat(asset.getWallet()).isSameAs(savedWallet);
    }
  }
}
