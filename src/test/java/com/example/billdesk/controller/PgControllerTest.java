package com.example.billdesk.controller;

import com.example.billdesk.config.FedNetProperties;
import com.example.billdesk.entity.PgTransaction;
import com.example.billdesk.repository.BankResponseRepository;
import com.example.billdesk.repository.PgTransactionRepository;
import com.example.billdesk.utils.AesGcmUtil;
import com.example.billdesk.utils.HmacUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestTemplate;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PgControllerTest {

    @Mock private PgTransactionRepository pgTransactionRepository;
    @Mock private BankResponseRepository bankResponseRepository;
    @Mock private FedNetProperties fedNet;
    @Mock private RestTemplate restTemplate;
    @InjectMocks private PgController controller;

    private static final String AES_KEY_B64 = "ABCDEFGHIJKLMNOPQRSTUVWXYZABCDEF";
    private static final String HMAC_KEY = "38A827FB1C35DF1E4DFBCF9753510B2447C1E30CACB70CBDB05E48DD95C29F8";
    private static final String HMAC_RESP_KEY = "40CB713F63EFDFEC2639DDF86D9473D64B12D741B50BCE6FDEFB780805D3228A";
    private static final String VERIFY_HMAC_KEY = "0CB713F63EFDFEC2639DDF86D9473D64B12D741B50BCE6FDEFB780805D3228A";

    @BeforeEach
    void setUp() {
        lenient().when(fedNet.getAesKey()).thenReturn(AES_KEY_B64);
        lenient().when(fedNet.getHmacKey()).thenReturn(HMAC_KEY);
        lenient().when(fedNet.getHmacRespKey()).thenReturn(HMAC_RESP_KEY);
        lenient().when(fedNet.getVerifyHmacKey()).thenReturn(VERIFY_HMAC_KEY);
        lenient().when(fedNet.getBankId()).thenReturn("049");
        lenient().when(fedNet.getBaseUrl()).thenReturn("https://fednetuat.federal.bank.in:8025/corp/BANKAWAYENC");
    }

    @Test
    void initiate_buildsCorrectHmacInput_andSavesTransaction() {
        PgController.InitiateRequest req = new PgController.InitiateRequest();
        req.PID = "000381847";
        req.PRN = "TXN-INIT-001";
        req.ITC = "ORDER-1";
        req.AMT = "75.16";
        req.merchantNotifyUrl = "http://localhost:2030/api/merchant/notify";

        when(pgTransactionRepository.findByPrn("TXN-INIT-001")).thenReturn(Optional.empty());

        Map<String, Object> response = controller.initiate(req);

        assertNotNull(response.get("finalUrl"));
        assertTrue(((String) response.get("finalUrl")).contains("PID=000381847"));

        verify(pgTransactionRepository).save(argThat(txn ->
                txn.getPrn().equals("TXN-INIT-001") &&
                txn.getPid().equals("000381847") &&
                txn.getFinalStatus().equals("INITIATED") &&
                txn.getPaymentRequestHash() != null
        ));
    }

    @Test
    void bankCallback_hashMismatch_setsFailedStatus_andSkipsVerification() {
        // Build a payment response with a deliberately WRONG hash
        String badPlain = "AMT=75.16&BID=468735&ITC=ORDER-1&PRN=TXN-CB-BAD&STATFLG=H&PID=000381847&PAID=Y&RESP_HASH=0000000000000000000000000000000000000000000000000000000000000000";
        String iv = AesGcmUtil.generateIv();
        String enc = AesGcmUtil.encrypt(badPlain, AES_KEY_B64, iv);

        PgTransaction txn = new PgTransaction();
        txn.setPrn("TXN-CB-BAD");
        when(pgTransactionRepository.findByPrn("TXN-CB-BAD")).thenReturn(Optional.of(txn));

        PgController.BankCallbackRequest req = new PgController.BankCallbackRequest();
        req.encresp = enc;
        req.iv = iv;

        Map<String, Object> response = controller.bankCallback(req);

        assertEquals("FAILED", txn.getFinalStatus());
        assertEquals("HASH_MISMATCH", txn.getFailureReason());

        // Verification must NOT have been attempted — no call to the bank's verify endpoint
        verify(restTemplate, never()).postForObject(contains("verify"), any(), eq(Map.class));
    }

    @Test
    void bankCallback_paidN_setsFailedStatus_bankDeclined_skipsVerification() {
        String pid = "000381847", prn = "TXN-CB-DECLINE", itc = "ORDER-1", amt = "75.16", bid = "468735", paid = "N";
        String hmacInput = String.join("|", pid, prn, itc, amt, bid, paid);
        String hash = HmacUtil.calculateHmac(hmacInput, HMAC_RESP_KEY);
        String plain = "AMT=" + amt + "&BID=" + bid + "&ITC=" + itc + "&PRN=" + prn + "&STATFLG=H&PID=" + pid + "&PAID=" + paid + "&RESP_HASH=" + hash;
        String iv = AesGcmUtil.generateIv();
        String enc = AesGcmUtil.encrypt(plain, AES_KEY_B64, iv);

        PgTransaction txn = new PgTransaction();
        txn.setPrn(prn);
        when(pgTransactionRepository.findByPrn(prn)).thenReturn(Optional.of(txn));

        PgController.BankCallbackRequest req = new PgController.BankCallbackRequest();
        req.encresp = enc;
        req.iv = iv;

        controller.bankCallback(req);

        assertEquals("FAILED", txn.getFinalStatus());
        assertEquals("BANK_DECLINED", txn.getFailureReason());
        verify(restTemplate, never()).postForObject(contains("verify"), any(), eq(Map.class));
    }

    @Test
    void bankCallback_validPaymentAndVerification_setsSuccessStatus_andNotifiesMerchant() {
        String pid = "000381847", prn = "TXN-CB-SUCCESS", itc = "ORDER-1", amt = "75.16", bid = "468735", paid = "Y";
        String payHmacInput = String.join("|", pid, prn, itc, amt, bid, paid);
        String payHash = HmacUtil.calculateHmac(payHmacInput, HMAC_RESP_KEY);
        String payPlain = "AMT=" + amt + "&BID=" + bid + "&ITC=" + itc + "&PRN=" + prn + "&STATFLG=H&PID=" + pid + "&PAID=" + paid + "&RESP_HASH=" + payHash;
        String payIv = AesGcmUtil.generateIv();
        String payEnc = AesGcmUtil.encrypt(payPlain, AES_KEY_B64, payIv);

        // Mock bank's verify response — S status, correctly hashed
        String verHmacInput = String.join("|", pid, prn, itc, amt, bid, "S");
        String verHash = HmacUtil.calculateHmac(verHmacInput, HMAC_RESP_KEY);
        String verPlain = "PID=" + pid + "&BID=" + bid + "&PRN=" + prn + "&ITC=" + itc + "&AMT=" + amt + "&VER_STATUS=S&RESP_HASH=" + verHash;
        String verIv = AesGcmUtil.generateIv();
        String verEnc = AesGcmUtil.encrypt(verPlain, AES_KEY_B64, verIv);

        when(restTemplate.postForObject(anyString(), any(), eq(Map.class)))
                .thenReturn(Map.of("enc", verEnc, "iv", verIv));

        PgTransaction txn = new PgTransaction();
        txn.setPrn(prn);
        txn.setMerchantNotifyUrl("http://localhost:2030/api/merchant/notify");
        when(pgTransactionRepository.findByPrn(prn)).thenReturn(Optional.of(txn));

        PgController.BankCallbackRequest req = new PgController.BankCallbackRequest();
        req.encresp = payEnc;
        req.iv = payIv;

        Map<String, Object> response = controller.bankCallback(req);

        assertEquals("SUCCESS", txn.getFinalStatus());
        assertNotNull(txn.getMerchantNotifiedAt());

        // merchant notify call happened (second postForObject call, after the verify call)
        verify(restTemplate, times(2)).postForObject(anyString(), any(), eq(Map.class));
    }

    @Test
    void bankCallback_verificationHashMismatch_setsFailedStatus() {
        String pid = "000381847", prn = "TXN-CB-VERBAD", itc = "ORDER-1", amt = "75.16", bid = "468735", paid = "Y";
        String payHmacInput = String.join("|", pid, prn, itc, amt, bid, paid);
        String payHash = HmacUtil.calculateHmac(payHmacInput, HMAC_RESP_KEY);
        String payPlain = "AMT=" + amt + "&BID=" + bid + "&ITC=" + itc + "&PRN=" + prn + "&STATFLG=H&PID=" + pid + "&PAID=" + paid + "&RESP_HASH=" + payHash;
        String payIv = AesGcmUtil.generateIv();
        String payEnc = AesGcmUtil.encrypt(payPlain, AES_KEY_B64, payIv);

        // Verification response with a BAD hash
        String verPlain = "PID=" + pid + "&BID=" + bid + "&PRN=" + prn + "&ITC=" + itc + "&AMT=" + amt + "&VER_STATUS=S&RESP_HASH=badhash0000000000000000000000000000000000000000000000000000000";
        String verIv = AesGcmUtil.generateIv();
        String verEnc = AesGcmUtil.encrypt(verPlain, AES_KEY_B64, verIv);

        when(restTemplate.postForObject(anyString(), any(), eq(Map.class)))
                .thenReturn(Map.of("enc", verEnc, "iv", verIv));

        PgTransaction txn = new PgTransaction();
        txn.setPrn(prn);
        when(pgTransactionRepository.findByPrn(prn)).thenReturn(Optional.of(txn));

        PgController.BankCallbackRequest req = new PgController.BankCallbackRequest();
        req.encresp = payEnc;
        req.iv = payIv;

        controller.bankCallback(req);

        assertEquals("FAILED", txn.getFinalStatus());
        assertEquals("VERIFICATION_HASH_MISMATCH", txn.getFailureReason());
    }

    @Test
    void bankCallback_unknownPrn_throwsNotFound() {
        String plain = "PID=000381847&PRN=UNKNOWN-PRN&ITC=X&AMT=1.00&BID=1&PAID=Y&RESP_HASH=abc";
        String iv = AesGcmUtil.generateIv();
        String enc = AesGcmUtil.encrypt(plain, AES_KEY_B64, iv);

        when(pgTransactionRepository.findByPrn("UNKNOWN-PRN")).thenReturn(Optional.empty());

        PgController.BankCallbackRequest req = new PgController.BankCallbackRequest();
        req.encresp = enc;
        req.iv = iv;

        assertThrows(org.springframework.web.server.ResponseStatusException.class,
                () -> controller.bankCallback(req));
    }
}