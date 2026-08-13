package com.example.billdesk.dto;

import jakarta.validation.constraints.NotBlank;

public class PaymentResponseDto {

    @NotBlank private String encresp; 
    @NotBlank private String iv;     
	public String getEncresp() {
		return encresp;
	}
	public void setEncresp(String encresp) {
		this.encresp = encresp;
	}
	public String getIv() {
		return iv;
	}
	public void setIv(String iv) {
		this.iv = iv;
	}
 


}