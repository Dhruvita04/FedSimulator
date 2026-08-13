package com.example.billdesk.controller;

import com.example.billdesk.config.FedNetProperties;
import com.example.billdesk.dto.SimulatorScenarioDto;
import com.example.billdesk.service.SimulatorScenarioService;
import com.example.billdesk.utils.AesGcmUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MockBankControllerTest {

    @Mock
    private FedNetProperties fedNet;

    @Mock
    private SimulatorScenarioService scenarioService;

    @InjectMocks
    private MockBankController controller;

    private static final String AES_KEY_B64 = "ABCDEFGHIJKLMNOPQRSTUVWXYZABCDEF";
    private static final String HMAC_RESP_KEY = "40CB713F63EFDFEC2639DDF86D9473D64B12D741B50BCE6FDEFB780805D3228A";

    private String encryptedTestRequest;
    private String testIv;

    @BeforeEach
    void setUp() {
        when(fedNet.getAesKey()).thenReturn(AES_KEY_B64);
        lenient().when(fedNet.getHmacRespKey()).thenReturn(HMAC_RESP_KEY);

        testIv = AesGcmUtil.generateIv();
        String plainRequest = "PID=000381847&PRN=TXN-UNITTEST-001&ITC=ORDER-TEST&AMT=75.16";
        encryptedTestRequest = AesGcmUtil.encrypt(plainRequest, AES_KEY_B64, testIv);
    }

    private MockBankController.PayRequest payRequest() {
        MockBankController.PayRequest req = new MockBankController.PayRequest();
        req.enc = encryptedTestRequest;
        req.iv = testIv;
        return req;
    }

    private SimulatorScenarioDto scenarioWithOutcome(String outcome) {
        SimulatorScenarioDto s = new SimulatorScenarioDto();
        s.setOutcome(outcome);
        s.setDelayMs(0);
        return s;
    }

    @Test
    void pay_successScenario_returnsResponded_withPaidY() {
        when(scenarioService.getScenario()).thenReturn(scenarioWithOutcome("SUCCESS"));

        ResponseEntity<Map<String, Object>> response = controller.pay(payRequest());

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("RESPONDED", response.getBody().get("status"));
        assertEquals("Y", response.getBody().get("paid"));
        assertNotNull(response.getBody().get("encresp"));
        assertNotNull(response.getBody().get("bid"));
    }

    @Test
    void pay_failureScenario_returnsResponded_withPaidN_andFailureReason() {
        SimulatorScenarioDto scenario = scenarioWithOutcome("FAILURE");
        scenario.setFailureCode("INSUFFICIENT_FUNDS");
        scenario.setFailureReason("Insufficient funds");
        when(scenarioService.getScenario()).thenReturn(scenario);

        ResponseEntity<Map<String, Object>> response = controller.pay(payRequest());

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("N", response.getBody().get("paid"));
        assertEquals("INSUFFICIENT_FUNDS", response.getBody().get("failureCode"));
    }

    @Test
    void pay_pendingScenario_returns202_withNoEncryptedPayload() {
        when(scenarioService.getScenario()).thenReturn(scenarioWithOutcome("PENDING"));

        ResponseEntity<Map<String, Object>> response = controller.pay(payRequest());

        assertEquals(HttpStatus.ACCEPTED, response.getStatusCode());
        assertEquals("PENDING", response.getBody().get("status"));
        assertNull(response.getBody().get("encresp"),
                "Doc defines 'pending' as no response from bank — there must be no encrypted payload");
    }

    @Test
    void pay_responseIsDecryptableAndHmacValid_forSuccessScenario() {
        when(scenarioService.getScenario()).thenReturn(scenarioWithOutcome("SUCCESS"));

        ResponseEntity<Map<String, Object>> response = controller.pay(payRequest());
        String encresp = (String) response.getBody().get("encresp");
        String iv = (String) response.getBody().get("iv");

        String decrypted = AesGcmUtil.decrypt(encresp, AES_KEY_B64, iv);
        Map<String, String> params = com.example.billdesk.utils.QueryStringUtil.parse(decrypted);

        String bid = params.get("BID");
        String paid = params.get("PAID");
        String hmacInput = String.join("|", "000381847", "TXN-UNITTEST-001", "ORDER-TEST", "75.16", bid, paid);
        String expectedHash = com.example.billdesk.utils.HmacUtil.calculateHmac(hmacInput, HMAC_RESP_KEY);

        assertEquals(expectedHash, params.get("RESP_HASH"),
                "Mock bank's own response must satisfy its own HMAC formula, or every downstream test is invalid");
    }

    @Test
    void verify_returnsEncryptedResponse_withVerStatusS() {
        when(fedNet.getAesKey()).thenReturn(AES_KEY_B64);
        when(fedNet.getHmacRespKey()).thenReturn(HMAC_RESP_KEY);

        MockBankController.VerifyRequest req = new MockBankController.VerifyRequest();
        String plainVerRequest = "PID=000381847&BID=468735&PRN=TXN-UNITTEST-001&ITC=ORDER-TEST&AMT=75.16";
        String verIv = AesGcmUtil.generateIv();
        req.enc = AesGcmUtil.encrypt(plainVerRequest, AES_KEY_B64, verIv);
        req.iv = verIv;

        Map<String, String> response = controller.verify(req);

        assertNotNull(response.get("enc"));
        assertNotNull(response.get("iv"));

        String decrypted = AesGcmUtil.decrypt(response.get("enc"), AES_KEY_B64, response.get("iv"));
        assertTrue(decrypted.contains("VER_STATUS=S"));
    }
}