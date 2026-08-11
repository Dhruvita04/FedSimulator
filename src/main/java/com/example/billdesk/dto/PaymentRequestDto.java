package com.example.billdesk.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;

public class PaymentRequestDto {

    @NotBlank
    @JsonProperty("PID")
    private String PID;

    @NotBlank
    @JsonProperty("PRN")
    private String PRN;

    @NotBlank
    @JsonProperty("ITC")
    private String ITC;

    @NotBlank
    @JsonProperty("AMT")
    private String AMT;

    @JsonProperty("ACC_NO")
    private String ACC_NO;

    @NotBlank
    @JsonProperty("RU")
    private String RU;


    @JsonProperty("iv")
    private String iv;

    private String crn = "INR";
    private String userLangId = "001";
    private String statflg = "H";
    private String userType = "1";
    private String appType = "corporate";
    private String cg = "Y";


    public String getPID() {
        return PID;
    }

    public void setPID(String PID) {
        this.PID = PID;
    }

    public String getPRN() {
        return PRN;
    }

    public void setPRN(String PRN) {
        this.PRN = PRN;
    }

    public String getITC() {
        return ITC;
    }

    public void setITC(String ITC) {
        this.ITC = ITC;
    }

    public String getAMT() {
        return AMT;
    }

    public void setAMT(String AMT) {
        this.AMT = AMT;
    }

    public String getACC_NO() {
        return ACC_NO;
    }

    public void setACC_NO(String ACC_NO) {
        this.ACC_NO = ACC_NO;
    }


    public String getRU() {
        return RU;
    }

    public void setRU(String RU) {
        this.RU = RU;
    }



    public String getIv() {
        return iv;
    }

    public void setIv(String iv) {
        this.iv = iv;
    }

    public String getCrn() {
        return crn;
    }

    public void setCrn(String crn) {
        this.crn = crn;
    }

    public String getUserLangId() {
        return userLangId;
    }

    public void setUserLangId(String userLangId) {
        this.userLangId = userLangId;
    }

    public String getStatflg() {
        return statflg;
    }

    public void setStatflg(String statflg) {
        this.statflg = statflg;
    }

    public String getUserType() {
        return userType;
    }

    public void setUserType(String userType) {
        this.userType = userType;
    }

    public String getAppType() {
        return appType;
    }

    public void setAppType(String appType) {
        this.appType = appType;
    }

    public String getCg() {
        return cg;
    }

    public void setCg(String cg) {
        this.cg = cg;
    }
}