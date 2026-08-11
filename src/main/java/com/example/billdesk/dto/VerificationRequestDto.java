package com.example.billdesk.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;

public class VerificationRequestDto {

    @NotBlank
    @JsonProperty("PRN")
    private String PRN;



    @JsonProperty("RU")
    private String RU;

    /*
     * Internal security values.
     * Do not deserialize/serialize through JSON.
     */
    

    @JsonProperty("iv")
    private String iv;



    public String getPRN() {
        return PRN;
    }

    public void setPRN(String PRN) {
        this.PRN = PRN;
    }

   


    public String getRU() {
        return RU;
    }

    public void setRU(String RU) {
        this.RU = RU;
    }


    @JsonIgnore
    public String getIv() {
        return iv;
    }

    public void setIv(String iv) {
        this.iv = iv;
    }

   
}