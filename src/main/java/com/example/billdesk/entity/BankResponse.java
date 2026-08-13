package com.example.billdesk.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Bank side: everything the bank sends back TO the merchant.
 * Multiple rows per transaction — one for the payment response, one for the verification response.
 */
@Entity
@Table(name = "bank_responses")
public class BankResponse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pg_transaction_id", nullable = false)
    private PgTransaction pgTransaction;

    @Enumerated(EnumType.STRING)
    private ResponseType responseType;

    @Column(columnDefinition = "TEXT") private String encryptedPayload;
    private String iv;
    @Column(columnDefinition = "TEXT") private String decryptedPayload;
    private String respHash;
    private String computedHash;
    private Boolean hashValid;

    private String bid;
    private String paid;       // for PAYMENT_RESPONSE: Y/N
    private String verStatus;  // for VERIFICATION_RESPONSE: S/F

    private LocalDateTime receivedAt;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public PgTransaction getPgTransaction() {
		return pgTransaction;
	}

	public void setPgTransaction(PgTransaction pgTransaction) {
		this.pgTransaction = pgTransaction;
	}

	public ResponseType getResponseType() {
		return responseType;
	}

	public void setResponseType(ResponseType responseType) {
		this.responseType = responseType;
	}

	public String getEncryptedPayload() {
		return encryptedPayload;
	}

	public void setEncryptedPayload(String encryptedPayload) {
		this.encryptedPayload = encryptedPayload;
	}

	public String getIv() {
		return iv;
	}

	public void setIv(String iv) {
		this.iv = iv;
	}

	public String getDecryptedPayload() {
		return decryptedPayload;
	}

	public void setDecryptedPayload(String decryptedPayload) {
		this.decryptedPayload = decryptedPayload;
	}

	public String getRespHash() {
		return respHash;
	}

	public void setRespHash(String respHash) {
		this.respHash = respHash;
	}

	public String getComputedHash() {
		return computedHash;
	}

	public void setComputedHash(String computedHash) {
		this.computedHash = computedHash;
	}

	public Boolean getHashValid() {
		return hashValid;
	}

	public void setHashValid(Boolean hashValid) {
		this.hashValid = hashValid;
	}

	public String getBid() {
		return bid;
	}

	public void setBid(String bid) {
		this.bid = bid;
	}

	public String getPaid() {
		return paid;
	}

	public void setPaid(String paid) {
		this.paid = paid;
	}

	public String getVerStatus() {
		return verStatus;
	}

	public void setVerStatus(String verStatus) {
		this.verStatus = verStatus;
	}

	public LocalDateTime getReceivedAt() {
		return receivedAt;
	}

	public void setReceivedAt(LocalDateTime receivedAt) {
		this.receivedAt = receivedAt;
	}

    
}