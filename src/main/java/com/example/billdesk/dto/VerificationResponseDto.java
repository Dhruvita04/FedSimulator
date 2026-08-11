package com.example.billdesk.dto;

import jakarta.validation.constraints.NotBlank;

public class VerificationResponseDto {

    @NotBlank private String enc; // encrypted response received from verification call
    @NotBlank private String iv;
    

    public String getEnc() { return enc; }
    public void setEnc(String enc) { this.enc = enc; }
    public String getIv() { return iv; }
    public void setIv(String iv) { this.iv = iv; }
    
}