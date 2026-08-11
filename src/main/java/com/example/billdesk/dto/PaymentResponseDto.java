package com.example.billdesk.dto;

import jakarta.validation.constraints.NotBlank;

public class PaymentResponseDto {

    @NotBlank private String encresp; // the encrypted response string received from bank
    @NotBlank private String iv;      // Base64 IV received alongside encresp
 
    public String getEncresp() { return encresp; }
    public void setEncresp(String encresp) { this.encresp = encresp; }
    public String getIv() { return iv; }
    public void setIv(String iv) { this.iv = iv; }

}