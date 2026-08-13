package com.example.billdesk.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Owned by the Payment Gateway — not the merchant. One row per transaction, keyed by PRN. */
@Entity
@Table(name = "pg_transactions")
public class PgTransaction {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false) private String prn;
    private String pid;
    private String itc;
    private String amt;
    private String bid;
    private String merchantNotifyUrl; // where the PG calls back once it has a final result

    @Column(columnDefinition = "TEXT") private String paymentRequestHmacInput;
    private String paymentRequestHash;
    @Column(columnDefinition = "TEXT") private String paymentRequestPlainQs;
    private String paymentRequestIv;
    @Column(columnDefinition = "TEXT") private String paymentRequestEnc;
    @Column(columnDefinition = "TEXT") private String paymentRequestFinalUrl;
    private LocalDateTime paymentRequestAt;

    @Column(columnDefinition = "TEXT") private String verificationRequestHmacInput;
    private String verificationRequestHash;
    @Column(columnDefinition = "TEXT") private String verificationRequestPlainQs;
    private String verificationRequestIv;
    @Column(columnDefinition = "TEXT") private String verificationRequestEnc;
    private LocalDateTime verificationRequestAt;

    private String finalStatus;  // SUCCESS | FAILED | PENDING
    private String failureReason;
    private LocalDateTime merchantNotifiedAt;

    @OneToMany(mappedBy = "pgTransaction", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BankResponse> bankResponses = new ArrayList<>();

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getPrn() {
		return prn;
	}

	public void setPrn(String prn) {
		this.prn = prn;
	}

	public String getPid() {
		return pid;
	}

	public void setPid(String pid) {
		this.pid = pid;
	}

	public String getItc() {
		return itc;
	}

	public void setItc(String itc) {
		this.itc = itc;
	}

	public String getAmt() {
		return amt;
	}

	public void setAmt(String amt) {
		this.amt = amt;
	}

	public String getBid() {
		return bid;
	}

	public void setBid(String bid) {
		this.bid = bid;
	}

	public String getMerchantNotifyUrl() {
		return merchantNotifyUrl;
	}

	public void setMerchantNotifyUrl(String merchantNotifyUrl) {
		this.merchantNotifyUrl = merchantNotifyUrl;
	}

	public String getPaymentRequestHmacInput() {
		return paymentRequestHmacInput;
	}

	public void setPaymentRequestHmacInput(String paymentRequestHmacInput) {
		this.paymentRequestHmacInput = paymentRequestHmacInput;
	}

	public String getPaymentRequestHash() {
		return paymentRequestHash;
	}

	public void setPaymentRequestHash(String paymentRequestHash) {
		this.paymentRequestHash = paymentRequestHash;
	}

	public String getPaymentRequestPlainQs() {
		return paymentRequestPlainQs;
	}

	public void setPaymentRequestPlainQs(String paymentRequestPlainQs) {
		this.paymentRequestPlainQs = paymentRequestPlainQs;
	}

	public String getPaymentRequestIv() {
		return paymentRequestIv;
	}

	public void setPaymentRequestIv(String paymentRequestIv) {
		this.paymentRequestIv = paymentRequestIv;
	}

	public String getPaymentRequestEnc() {
		return paymentRequestEnc;
	}

	public void setPaymentRequestEnc(String paymentRequestEnc) {
		this.paymentRequestEnc = paymentRequestEnc;
	}

	public String getPaymentRequestFinalUrl() {
		return paymentRequestFinalUrl;
	}

	public void setPaymentRequestFinalUrl(String paymentRequestFinalUrl) {
		this.paymentRequestFinalUrl = paymentRequestFinalUrl;
	}

	public LocalDateTime getPaymentRequestAt() {
		return paymentRequestAt;
	}

	public void setPaymentRequestAt(LocalDateTime paymentRequestAt) {
		this.paymentRequestAt = paymentRequestAt;
	}

	public String getVerificationRequestHmacInput() {
		return verificationRequestHmacInput;
	}

	public void setVerificationRequestHmacInput(String verificationRequestHmacInput) {
		this.verificationRequestHmacInput = verificationRequestHmacInput;
	}

	public String getVerificationRequestHash() {
		return verificationRequestHash;
	}

	public void setVerificationRequestHash(String verificationRequestHash) {
		this.verificationRequestHash = verificationRequestHash;
	}

	public String getVerificationRequestPlainQs() {
		return verificationRequestPlainQs;
	}

	public void setVerificationRequestPlainQs(String verificationRequestPlainQs) {
		this.verificationRequestPlainQs = verificationRequestPlainQs;
	}

	public String getVerificationRequestIv() {
		return verificationRequestIv;
	}

	public void setVerificationRequestIv(String verificationRequestIv) {
		this.verificationRequestIv = verificationRequestIv;
	}

	public String getVerificationRequestEnc() {
		return verificationRequestEnc;
	}

	public void setVerificationRequestEnc(String verificationRequestEnc) {
		this.verificationRequestEnc = verificationRequestEnc;
	}

	public LocalDateTime getVerificationRequestAt() {
		return verificationRequestAt;
	}

	public void setVerificationRequestAt(LocalDateTime verificationRequestAt) {
		this.verificationRequestAt = verificationRequestAt;
	}

	public String getFinalStatus() {
		return finalStatus;
	}

	public void setFinalStatus(String finalStatus) {
		this.finalStatus = finalStatus;
	}

	public String getFailureReason() {
		return failureReason;
	}

	public void setFailureReason(String failureReason) {
		this.failureReason = failureReason;
	}

	public LocalDateTime getMerchantNotifiedAt() {
		return merchantNotifiedAt;
	}

	public void setMerchantNotifiedAt(LocalDateTime merchantNotifiedAt) {
		this.merchantNotifiedAt = merchantNotifiedAt;
	}

	public List<BankResponse> getBankResponses() {
		return bankResponses;
	}

	public void setBankResponses(List<BankResponse> bankResponses) {
		this.bankResponses = bankResponses;
	}

   
}