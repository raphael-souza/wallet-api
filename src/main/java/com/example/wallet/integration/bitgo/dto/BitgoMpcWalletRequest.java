package com.example.wallet.integration.bitgo.dto;

public class BitgoMpcWalletRequest {

  private String label;
  private String passphrase;
  private String enterprise;
  private String coin;
  private String type;
  private String multisigType;
  private int walletVersion;

  public BitgoMpcWalletRequest() {
  }

  public String getLabel() {
    return label;
  }

  public void setLabel(String label) {
    this.label = label;
  }

  public String getPassphrase() {
    return passphrase;
  }

  public void setPassphrase(String passphrase) {
    this.passphrase = passphrase;
  }

  public String getEnterprise() {
    return enterprise;
  }

  public void setEnterprise(String enterprise) {
    this.enterprise = enterprise;
  }

  public String getCoin() {
    return coin;
  }

  public void setCoin(String coin) {
    this.coin = coin;
  }

  public String getType() {
    return type;
  }

  public void setType(String type) {
    this.type = type;
  }

  public void setMultisigType(String string) {
    this.multisigType = string;
  }

  public void setWalletVersion(int i) {
    this.walletVersion = i;
  }

  public String getMultisigType() {
    return multisigType;
  }

  public int getWalletVersion() {
    return walletVersion;
  }
}
