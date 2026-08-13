package com.example.billdesk.dto;

import jakarta.validation.constraints.NotBlank;

public class EncryptRequestDto {

    @NotBlank
    private String plaintext; 

    @NotBlank
    private String key; 

    private String iv; 

	public String getPlaintext() {
		return plaintext;
	}

	public void setPlaintext(String plaintext) {
		this.plaintext = plaintext;
	}

	public String getKey() {
		return key;
	}

	public void setKey(String key) {
		this.key = key;
	}

	public String getIv() {
		return iv;
	}

	public void setIv(String iv) {
		this.iv = iv;
	}


}