package com.example.billdesk.dto;

import jakarta.validation.constraints.NotBlank;

public class DecryptRequestDto {

    @NotBlank
    private String ciphertext; // Base64 encrypted string received from bank

    @NotBlank
    private String key;

    @NotBlank
    private String iv;

    public String getCiphertext() { return ciphertext; }
    public void setCiphertext(String ciphertext) { this.ciphertext = ciphertext; }

    public String getKey() { return key; }
    public void setKey(String key) { this.key = key; }

    public String getIv() { return iv; }
    public void setIv(String iv) { this.iv = iv; }
}