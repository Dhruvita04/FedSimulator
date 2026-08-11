<<<<<<< HEAD
package com.example.billdesk.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "payment_requests")
public class PaymentRequest {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String transactionId;
    @Lob private String encryptedRequest;
    private String requestHmac;
    @Lob private String decryptedPayload;
    private Instant createdAt = Instant.now();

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
	public String getEncryptedRequest() {
		return encryptedRequest;
	}
	public void setEncryptedRequest(String encryptedRequest) {
		this.encryptedRequest = encryptedRequest;
	}
	public String getRequestHmac() {
		return requestHmac;
	}
	public void setRequestHmac(String requestHmac) {
		this.requestHmac = requestHmac;
	}
	public String getDecryptedPayload() {
		return decryptedPayload;
	}
	public void setDecryptedPayload(String decryptedPayload) {
		this.decryptedPayload = decryptedPayload;
	}
	public Instant getCreatedAt() {
		return createdAt;
	}
	public void setCreatedAt(Instant createdAt) {
		this.createdAt = createdAt;
	}
    
}
=======
package com.example.billdesk.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "payment_requests")
public class PaymentRequest {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String transactionId;
    @Lob private String encryptedRequest;
    private String requestHmac;
    @Lob private String decryptedPayload;
    private Instant createdAt = Instant.now();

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
	public String getEncryptedRequest() {
		return encryptedRequest;
	}
	public void setEncryptedRequest(String encryptedRequest) {
		this.encryptedRequest = encryptedRequest;
	}
	public String getRequestHmac() {
		return requestHmac;
	}
	public void setRequestHmac(String requestHmac) {
		this.requestHmac = requestHmac;
	}
	public String getDecryptedPayload() {
		return decryptedPayload;
	}
	public void setDecryptedPayload(String decryptedPayload) {
		this.decryptedPayload = decryptedPayload;
	}
	public Instant getCreatedAt() {
		return createdAt;
	}
	public void setCreatedAt(Instant createdAt) {
		this.createdAt = createdAt;
	}
    
}
>>>>>>> c3eaa7342b3770b8449f0466b5f2012e203713c4
