package com.example.billdesk.dto;

public class SimulatorScenarioDto {

    private String outcome = "SUCCESS";

    private String failureReason;

    private String failureCode;

    private String pendingReason;

    private Integer delayMs = 0;

    private boolean dropResponse = false;

    private boolean duplicateResponse = false;

    private boolean invalidHmac = false;

    private boolean invalidEncryption = false;

    
    private String verificationOutcome = "SUCCESS"; // SUCCESS | FAILURE
    private String verificationFailureReason;
	public String getOutcome() {
		return outcome;
	}
	public void setOutcome(String outcome) {
		this.outcome = outcome;
	}
	public String getFailureReason() {
		return failureReason;
	}
	public void setFailureReason(String failureReason) {
		this.failureReason = failureReason;
	}
	public String getFailureCode() {
		return failureCode;
	}
	public void setFailureCode(String failureCode) {
		this.failureCode = failureCode;
	}
	public String getPendingReason() {
		return pendingReason;
	}
	public void setPendingReason(String pendingReason) {
		this.pendingReason = pendingReason;
	}
	public Integer getDelayMs() {
		return delayMs;
	}
	public void setDelayMs(Integer delayMs) {
		this.delayMs = delayMs;
	}
	public boolean isDropResponse() {
		return dropResponse;
	}
	public void setDropResponse(boolean dropResponse) {
		this.dropResponse = dropResponse;
	}
	public boolean isDuplicateResponse() {
		return duplicateResponse;
	}
	public void setDuplicateResponse(boolean duplicateResponse) {
		this.duplicateResponse = duplicateResponse;
	}
	public boolean isInvalidHmac() {
		return invalidHmac;
	}
	public void setInvalidHmac(boolean invalidHmac) {
		this.invalidHmac = invalidHmac;
	}
	public boolean isInvalidEncryption() {
		return invalidEncryption;
	}
	public void setInvalidEncryption(boolean invalidEncryption) {
		this.invalidEncryption = invalidEncryption;
	}
	public String getVerificationOutcome() {
		return verificationOutcome;
	}
	public void setVerificationOutcome(String verificationOutcome) {
		this.verificationOutcome = verificationOutcome;
	}
	public String getVerificationFailureReason() {
		return verificationFailureReason;
	}
	public void setVerificationFailureReason(String verificationFailureReason) {
		this.verificationFailureReason = verificationFailureReason;
	}


}