package com.example.wallet.config;

import java.util.ArrayList;
import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app.wallet")
public class WalletProperties {

  private List<String> defaultAssets = new ArrayList<String>();

  public List<String> getDefaultAssets() {
    return defaultAssets;
  }

  public void setDefaultAssets(List<String> defaultAssets) {
    this.defaultAssets = defaultAssets != null ? defaultAssets : new ArrayList<String>();
  }
}
