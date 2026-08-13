package com.example.billdesk.controller;

import com.example.billdesk.entity.MerchantOrder;
import com.example.billdesk.repository.MerchantOrderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MerchantControllerTest {

    @Mock private MerchantOrderRepository merchantOrderRepository;
    @Mock private RestTemplate restTemplate;
    @InjectMocks private MerchantController controller;

    @Test
    void checkout_generatesPidAndPrn_sinceCheckoutRequestHasNoOverrideFields() {
        MerchantController.CheckoutRequest req = new MerchantController.CheckoutRequest();
        req.ITC = "ORDER-1";
        req.AMT = "99.00";

        when(restTemplate.postForObject(anyString(), any(), eq(Map.class)))
                .thenReturn(Map.of("finalUrl", "https://fednet.example.com/pay?enc=x&IV=y"));

        Map<String, Object> response = controller.checkout(req);

        assertNotNull(response.get("prn"));
        assertTrue(((String) response.get("prn")).startsWith("TXN"),
                "checkout() always generates its own PRN — CheckoutRequest currently has no PRN field to override it");
    }

    @Test
    void checkout_savesOrderWithInitiatedStatus_andCorrectItcAmt() {
        MerchantController.CheckoutRequest req = new MerchantController.CheckoutRequest();
        req.ITC = "ORDER-2";
        req.AMT = "50.00";

        when(restTemplate.postForObject(anyString(), any(), eq(Map.class)))
                .thenReturn(Map.of("finalUrl", "https://fednet.example.com/pay?enc=x&IV=y"));

        controller.checkout(req);

        ArgumentCaptor<MerchantOrder> captor = ArgumentCaptor.forClass(MerchantOrder.class);
        verify(merchantOrderRepository).save(captor.capture());

        MerchantOrder saved = captor.getValue();
        assertEquals("ORDER-2", saved.getItc());
        assertEquals("50.00", saved.getAmt());
        assertEquals("INITIATED", saved.getStatus());
        assertNotNull(saved.getPrn());
        assertNotNull(saved.getPid());
        assertNotNull(saved.getCreatedAt());
    }

    @Test
    void checkout_generatedPid_matchesExpectedFormat() {
        MerchantController.CheckoutRequest req = new MerchantController.CheckoutRequest();
        req.ITC = "ORDER-3";
        req.AMT = "10.00";

        when(restTemplate.postForObject(anyString(), any(), eq(Map.class)))
                .thenReturn(Map.of("finalUrl", "https://fednet.example.com/pay"));

        controller.checkout(req);

        ArgumentCaptor<MerchantOrder> captor = ArgumentCaptor.forClass(MerchantOrder.class);
        verify(merchantOrderRepository).save(captor.capture());

        String pid = captor.getValue().getPid();
        assertTrue(pid.matches("^000\\d{6}$"),
                "PID should be '000' followed by 6 digits, per ThreadLocalRandom.nextInt(100000, 999999). Was: " + pid);
    }

    @Test
    void checkout_forwardsGeneratedPidPrnAndRequestItcAmt_toPgInitiateCall() {
        MerchantController.CheckoutRequest req = new MerchantController.CheckoutRequest();
        req.ITC = "ORDER-4";
        req.AMT = "25.00";

        when(restTemplate.postForObject(anyString(), any(), eq(Map.class)))
                .thenReturn(Map.of("finalUrl", "https://fednet.example.com/pay"));

        Map<String, Object> response = controller.checkout(req);
        String expectedPrn = (String) response.get("prn");

        ArgumentCaptor<Map> bodyCaptor = ArgumentCaptor.forClass(Map.class);
        verify(restTemplate).postForObject(anyString(), bodyCaptor.capture(), eq(Map.class));

        Map<String, String> forwardedBody = bodyCaptor.getValue();
        assertEquals(expectedPrn, forwardedBody.get("PRN"));
        assertEquals("ORDER-4", forwardedBody.get("ITC"));
        assertEquals("25.00", forwardedBody.get("AMT"));
        assertNotNull(forwardedBody.get("PID"));
        assertEquals("http://localhost:2030/api/merchant/notify", forwardedBody.get("merchantNotifyUrl"));
    }

    @Test
    void checkout_returnsRedirectUrl_fromPgResponse() {
        MerchantController.CheckoutRequest req = new MerchantController.CheckoutRequest();
        req.ITC = "ORDER-5";
        req.AMT = "15.00";

        when(restTemplate.postForObject(anyString(), any(), eq(Map.class)))
                .thenReturn(Map.of("finalUrl", "https://fednet.example.com/pay?enc=ABC&IV=XYZ"));

        Map<String, Object> response = controller.checkout(req);

        assertEquals("https://fednet.example.com/pay?enc=ABC&IV=XYZ", response.get("redirectUrl"));
    }

    @Test
    void notify_updatesExistingOrder_withStatusAndFailureReason() {
        MerchantOrder existing = new MerchantOrder();
        existing.setPrn("PRN-NOTIFY-TEST");
        existing.setStatus("INITIATED");

        when(merchantOrderRepository.findByPrn("PRN-NOTIFY-TEST"))
                .thenReturn(Optional.of(existing));

        controller.notify(Map.of(
                "prn", "PRN-NOTIFY-TEST",
                "status", "FAILED",
                "failureReason", "HASH_MISMATCH"
        ));

        assertEquals("FAILED", existing.getStatus());
        assertEquals("HASH_MISMATCH", existing.getFailureReason());
        assertNotNull(existing.getNotifiedAt());
        verify(merchantOrderRepository).save(existing);
    }

    @Test
    void notify_successStatus_updatesOrderAccordingly() {
        MerchantOrder existing = new MerchantOrder();
        existing.setPrn("PRN-SUCCESS-TEST");
        existing.setStatus("INITIATED");

        when(merchantOrderRepository.findByPrn("PRN-SUCCESS-TEST"))
                .thenReturn(Optional.of(existing));

        controller.notify(Map.of(
                "prn", "PRN-SUCCESS-TEST",
                "status", "SUCCESS",
                "failureReason", ""
        ));

        assertEquals("SUCCESS", existing.getStatus());
        verify(merchantOrderRepository).save(existing);
    }

    @Test
    void notify_unknownPrn_doesNotThrow_justNoOps() {
        when(merchantOrderRepository.findByPrn("UNKNOWN-PRN")).thenReturn(Optional.empty());

        assertDoesNotThrow(() -> controller.notify(Map.of(
                "prn", "UNKNOWN-PRN", "status", "SUCCESS", "failureReason", ""
        )));

        verify(merchantOrderRepository, never()).save(any());
    }

    @Test
    void notify_returnsAckTrue() {
        when(merchantOrderRepository.findByPrn(anyString())).thenReturn(Optional.empty());

        Map<String, String> response = controller.notify(Map.of(
                "prn", "ANY-PRN", "status", "SUCCESS", "failureReason", ""
        ));

        assertEquals("true", response.get("ack"));
    }

    @Test
    void getOrder_returnsOrder_whenPrnExists() {
        MerchantOrder order = new MerchantOrder();
        order.setPrn("PRN-EXISTS");
        order.setStatus("SUCCESS");

        when(merchantOrderRepository.findByPrn("PRN-EXISTS")).thenReturn(Optional.of(order));

        MerchantOrder result = controller.getOrder("PRN-EXISTS");

        assertEquals("PRN-EXISTS", result.getPrn());
        assertEquals("SUCCESS", result.getStatus());
    }

    @Test
    void getOrder_throws404_whenPrnDoesNotExist() {
        when(merchantOrderRepository.findByPrn("MISSING-PRN")).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> controller.getOrder("MISSING-PRN"));

        assertEquals(404, ex.getStatusCode().value());
    }
}