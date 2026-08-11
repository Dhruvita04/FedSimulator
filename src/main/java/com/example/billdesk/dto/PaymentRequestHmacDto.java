package com.example.billdesk.dto;

import jakarta.validation.constraints.NotBlank;

public class PaymentRequestHmacDto {

    @NotBlank
    private String PID;

    @NotBlank
    private String PRN;

    @NotBlank
    private String ITC;

    @NotBlank
    private String AMT;

    // optional
    private String ACC_NO;

    @NotBlank
    private String key;

    // getters and setters
    public String getPID() { return PID; }
    public void setPID(String PID) { this.PID = PID; }

    public String getPRN() { return PRN; }
    public void setPRN(String PRN) { this.PRN = PRN; }

    public String getITC() { return ITC; }
    public void setITC(String ITC) { this.ITC = ITC; }

    public String getAMT() { return AMT; }
    public void setAMT(String AMT) { this.AMT = AMT; }

    public String getACC_NO() { return ACC_NO; }
    public void setACC_NO(String ACC_NO) { this.ACC_NO = ACC_NO; }

    public String getKey() { return key; }
    public void setKey(String key) { this.key = key; }
	@Override
	public String toString() {
		return "PaymentRequestHmacDto [PID=" + PID + ", PRN=" + PRN + ", ITC=" + ITC + ", AMT=" + AMT + ", ACC_NO="
				+ ACC_NO + ", key=" + key + "]";
	}
    
}