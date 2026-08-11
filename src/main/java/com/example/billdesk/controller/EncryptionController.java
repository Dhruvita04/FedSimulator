package com.example.billdesk.controller;

import com.example.billdesk.dto.DecryptRequestDto;
import com.example.billdesk.dto.EncryptRequestDto;
import com.example.billdesk.utils.AesGcmUtil;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/aes")
public class EncryptionController {

    @PostMapping("/encrypt")
    public Map<String, String> encrypt(@Valid @RequestBody EncryptRequestDto req) {
        String iv = (req.getIv() != null && !req.getIv().isBlank())
                ? req.getIv()
                : AesGcmUtil.generateIv();

        String enc = AesGcmUtil.encrypt(req.getPlaintext(), req.getKey(), iv);

        Map<String, String> response = new LinkedHashMap<>();
        response.put("iv", iv);
        response.put("enc", enc);
        return response;
    }

    @PostMapping("/decrypt")
    public Map<String, String> decrypt(@Valid @RequestBody DecryptRequestDto req) {
        String plaintext = AesGcmUtil.decrypt(req.getCiphertext(), req.getKey(), req.getIv());

        Map<String, String> response = new LinkedHashMap<>();
        response.put("plaintext", plaintext);
        return response;
    }
}