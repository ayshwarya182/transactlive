
package com.transactive.controller;

import com.transactive.service.QrCodeService;
import com.google.zxing.WriterException;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api/qr")
@CrossOrigin(origins = "*")
public class QrCodeController {

    private final QrCodeService qrCodeService;

    public QrCodeController(QrCodeService qrCodeService) {
        this.qrCodeService = qrCodeService;
    }

    @GetMapping("/generate")
    public ResponseEntity<?> generateQrCode(
            @RequestParam String upiId,
            @RequestParam double amount) {

        try {
            String qrCode = qrCodeService.generateQrCode(upiId, amount);

            return ResponseEntity.ok(
                    Map.of("qrCode", "data:image/png;base64," + qrCode)
            );

        } catch (WriterException | IOException e) {
            return ResponseEntity.internalServerError()
                    .body("QR code generation failed");
        }
    }
}
