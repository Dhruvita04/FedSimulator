<<<<<<< HEAD
package com.example.billdesk.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "transactions")
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String prn;

    private String pid;
    private String itc;
    private String amt;
    private String accNo;
    private String bid; // set once bank responds
    private String returnUrl;

    // --- Payment Request ---
    @Column(length = 2000) private String paymentRequestHmacInput;
    private String paymentRequestHash;
    @Column(length = 4000) private String paymentRequestPlainQs;
    private String paymentRequestIv;
    @Column(length = 4000) private String paymentRequestEnc;
    @Column(length = 4000) private String paymentRequestFinalUrl;
    private LocalDateTime paymentRequestAt;

    // --- Payment Response ---
    @Column(length = 4000) private String paymentResponseDecrypted;
    private String paymentResponseRespHash;
    private Boolean paymentResponseHashValid;
    private String paid; // Y/N
    private LocalDateTime paymentResponseAt;

    // --- Verification Request ---
    @Column(length = 2000) private String verificationRequestHmacInput;
    private String verificationRequestHash;
    @Column(length = 4000) private String verificationRequestPlainQs;
    private String verificationRequestIv;
    @Column(length = 4000) private String verificationRequestEnc;
    @Column(length = 4000) private String verificationRequestFinalUrl;
    private LocalDateTime verificationRequestAt;

    // --- Verification Response ---
    @Column(length = 4000) private String verificationResponseDecrypted;
    private String verificationResponseRespHash;
    private Boolean verificationResponseHashValid;
    private String verStatus; // S/F
    private LocalDateTime verificationResponseAt;

    // getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getPrn() { return prn; }
    public void setPrn(String prn) { this.prn = prn; }
    public String getPid() { return pid; }
    public void setPid(String pid) { this.pid = pid; }
    public String getItc() { return itc; }
    public void setItc(String itc) { this.itc = itc; }
    public String getAmt() { return amt; }
    public void setAmt(String amt) { this.amt = amt; }
    public String getAccNo() { return accNo; }
    public void setAccNo(String accNo) { this.accNo = accNo; }
    public String getBid() { return bid; }
    public void setBid(String bid) { this.bid = bid; }
    public String getReturnUrl() { return returnUrl; }
    public void setReturnUrl(String returnUrl) { this.returnUrl = returnUrl; }

    public String getPaymentRequestHmacInput() { return paymentRequestHmacInput; }
    public void setPaymentRequestHmacInput(String v) { this.paymentRequestHmacInput = v; }
    public String getPaymentRequestHash() { return paymentRequestHash; }
    public void setPaymentRequestHash(String v) { this.paymentRequestHash = v; }
    public String getPaymentRequestPlainQs() { return paymentRequestPlainQs; }
    public void setPaymentRequestPlainQs(String v) { this.paymentRequestPlainQs = v; }
    public String getPaymentRequestIv() { return paymentRequestIv; }
    public void setPaymentRequestIv(String v) { this.paymentRequestIv = v; }
    public String getPaymentRequestEnc() { return paymentRequestEnc; }
    public void setPaymentRequestEnc(String v) { this.paymentRequestEnc = v; }
    public String getPaymentRequestFinalUrl() { return paymentRequestFinalUrl; }
    public void setPaymentRequestFinalUrl(String v) { this.paymentRequestFinalUrl = v; }
    public LocalDateTime getPaymentRequestAt() { return paymentRequestAt; }
    public void setPaymentRequestAt(LocalDateTime v) { this.paymentRequestAt = v; }

    public String getPaymentResponseDecrypted() { return paymentResponseDecrypted; }
    public void setPaymentResponseDecrypted(String v) { this.paymentResponseDecrypted = v; }
    public String getPaymentResponseRespHash() { return paymentResponseRespHash; }
    public void setPaymentResponseRespHash(String v) { this.paymentResponseRespHash = v; }
    public Boolean getPaymentResponseHashValid() { return paymentResponseHashValid; }
    public void setPaymentResponseHashValid(Boolean v) { this.paymentResponseHashValid = v; }
    public String getPaid() { return paid; }
    public void setPaid(String paid) { this.paid = paid; }
    public LocalDateTime getPaymentResponseAt() { return paymentResponseAt; }
    public void setPaymentResponseAt(LocalDateTime v) { this.paymentResponseAt = v; }

    public String getVerificationRequestHmacInput() { return verificationRequestHmacInput; }
    public void setVerificationRequestHmacInput(String v) { this.verificationRequestHmacInput = v; }
    public String getVerificationRequestHash() { return verificationRequestHash; }
    public void setVerificationRequestHash(String v) { this.verificationRequestHash = v; }
    public String getVerificationRequestPlainQs() { return verificationRequestPlainQs; }
    public void setVerificationRequestPlainQs(String v) { this.verificationRequestPlainQs = v; }
    public String getVerificationRequestIv() { return verificationRequestIv; }
    public void setVerificationRequestIv(String v) { this.verificationRequestIv = v; }
    public String getVerificationRequestEnc() { return verificationRequestEnc; }
    public void setVerificationRequestEnc(String v) { this.verificationRequestEnc = v; }
    public String getVerificationRequestFinalUrl() { return verificationRequestFinalUrl; }
    public void setVerificationRequestFinalUrl(String v) { this.verificationRequestFinalUrl = v; }
    public LocalDateTime getVerificationRequestAt() { return verificationRequestAt; }
    public void setVerificationRequestAt(LocalDateTime v) { this.verificationRequestAt = v; }

    public String getVerificationResponseDecrypted() { return verificationResponseDecrypted; }
    public void setVerificationResponseDecrypted(String v) { this.verificationResponseDecrypted = v; }
    public String getVerificationResponseRespHash() { return verificationResponseRespHash; }
    public void setVerificationResponseRespHash(String v) { this.verificationResponseRespHash = v; }
    public Boolean getVerificationResponseHashValid() { return verificationResponseHashValid; }
    public void setVerificationResponseHashValid(Boolean v) { this.verificationResponseHashValid = v; }
    public String getVerStatus() { return verStatus; }
    public void setVerStatus(String verStatus) { this.verStatus = verStatus; }
    public LocalDateTime getVerificationResponseAt() { return verificationResponseAt; }
    public void setVerificationResponseAt(LocalDateTime v) { this.verificationResponseAt = v; }
}
=======
package com.example.billdesk.entity;

import com.example.billdesk.enums.PaymentStatus;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "transactions", indexes = @Index(name = "idx_txn_id", columnList = "transactionId", unique = true))
public class Transaction {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true)
    private String transactionId;
    private String merchantTransactionId;
    private String customerId;
    private BigDecimal amount;
    private String currency;
    @Enumerated(EnumType.STRING)
    private PaymentStatus status;
    private String responseCode;
    private String responseMessage;
    private String callbackUrl;
    private Instant createdAt;
    private Instant updatedAt;

    @PrePersist void onCreate() { 
    	createdAt = Instant.now(); updatedAt = createdAt; 
    }
    
    @PreUpdate void onUpdate() { 
    	updatedAt = Instant.now(); 
    }

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getTransactionId() {
		return transactionId;
	}

	public void setTransactionId(String transactionId) {
		this.transactionId = transactionId;
	}

	public String getMerchantTransactionId() {
		return merchantTransactionId;
	}

	public void setMerchantTransactionId(String merchantTransactionId) {
		this.merchantTransactionId = merchantTransactionId;
	}

	public String getCustomerId() {
		return customerId;
	}

	public void setCustomerId(String customerId) {
		this.customerId = customerId;
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}

	public String getCurrency() {
		return currency;
	}

	public void setCurrency(String currency) {
		this.currency = currency;
	}

	public PaymentStatus getStatus() {
		return status;
	}

	public void setStatus(PaymentStatus status) {
		this.status = status;
	}

	public String getResponseCode() {
		return responseCode;
	}

	public void setResponseCode(String responseCode) {
		this.responseCode = responseCode;
	}

	public String getResponseMessage() {
		return responseMessage;
	}

	public void setResponseMessage(String responseMessage) {
		this.responseMessage = responseMessage;
	}

	public String getCallbackUrl() {
		return callbackUrl;
	}

	public void setCallbackUrl(String callbackUrl) {
		this.callbackUrl = callbackUrl;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(Instant createdAt) {
		this.createdAt = createdAt;
	}

	public Instant getUpdatedAt() {
		return updatedAt;
	}

	public void setUpdatedAt(Instant updatedAt) {
		this.updatedAt = updatedAt;
	}
    
    
    

}

  

>>>>>>> c3eaa7342b3770b8449f0466b5f2012e203713c4
